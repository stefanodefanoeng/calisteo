package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.AuthLoginRequestDto;
import it.sdf.calisteo.dto.AuthRegisterRequestDto;
import it.sdf.calisteo.dto.UtenteResponseDto;
import it.sdf.calisteo.entity.AuthRefreshSession;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoCliente;
import it.sdf.calisteo.exception.DuplicateResourceException;
import it.sdf.calisteo.exception.LoginFailedException;
import it.sdf.calisteo.exception.RateLimitExceededException;
import it.sdf.calisteo.exception.RefreshReplayException;
import it.sdf.calisteo.repository.AuthRefreshSessionRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Base64;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final long LOGIN_WINDOW_MILLIS = 10 * 60 * 1000L;

    private final UtenteRepository users;
    private final AuthRefreshSessionRepository sessions;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final int accessTokenMinutes;
    private final int refreshTokenDays;
    private final String dummyPasswordHash;
    private final int authAttemptLimit;
    private final int refreshAttemptLimit;
    private final Map<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

    public AuthService(UtenteRepository users, AuthRefreshSessionRepository sessions,
            PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
            @Value("${calisteo.auth.issuer}") String issuer,
            @Value("${calisteo.auth.access-token-minutes}") int accessTokenMinutes,
            @Value("${calisteo.auth.rate-limit.auth-attempts:20}") int authAttemptLimit,
            @Value("${calisteo.auth.rate-limit.refresh-attempts:300}") int refreshAttemptLimit,
            @Value("${calisteo.auth.refresh-token-days}") int refreshTokenDays) {
        if (accessTokenMinutes < 1 || accessTokenMinutes > 30 || refreshTokenDays < 1 || refreshTokenDays > 90) {
            throw new IllegalStateException("Durate JWT non valide");
        }
        this.users = users;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.accessTokenMinutes = accessTokenMinutes;
        this.refreshTokenDays = refreshTokenDays;
        if (authAttemptLimit < 1 || refreshAttemptLimit < 1) {
            throw new IllegalStateException("Limiti di frequenza autenticazione non validi");
        }
        this.authAttemptLimit = authAttemptLimit;
        this.refreshAttemptLimit = refreshAttemptLimit;
        this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional
    public AuthResult login(AuthLoginRequestDto request, String clientAddress) {
        checkRateLimit("login:" + clientAddress, authAttemptLimit);
        validatePasswordLength(request.password());
        Utente user = users.findByEmail(normalizeEmail(request.email())).orElse(null);
        String encoded = user == null ? dummyPasswordHash : user.getPassword();
        boolean matches = passwordEncoder.matches(request.password(), encoded);
        if (!matches || user == null || user.getStato() == StatoCliente.SOSPESO) {
            throw new LoginFailedException();
        }
        TokenPair tokens = createSession(user);
        return new AuthResult(tokens.accessToken(), response(user), tokens.refreshToken());
    }

    @Transactional
    public AuthResult register(AuthRegisterRequestDto request, String clientAddress) {
        checkRateLimit("register:" + clientAddress, authAttemptLimit);
        validatePasswordLength(request.password());
        String email = normalizeEmail(request.email());
        if (users.findByEmail(email).isPresent()) {
            throw new DuplicateResourceException("Email già registrata");
        }
        Utente user = new Utente(request.nome().trim(), request.cognome().trim(), email,
                passwordEncoder.encode(request.password()), Ruolo.CLIENTE, StatoCliente.SCADUTO, LocalDate.now());
        try {
            user = users.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateResourceException("Email già registrata");
        }
        TokenPair tokens = createSession(user);
        return new AuthResult(tokens.accessToken(), response(user), tokens.refreshToken());
    }

    @Transactional(noRollbackFor = { RefreshReplayException.class, LoginFailedException.class })
    public AuthResult refresh(String rawRefreshToken, String clientAddress) {
        checkRateLimit("refresh:" + clientAddress, refreshAttemptLimit);
        if (rawRefreshToken == null || rawRefreshToken.length() > 256) {
            throw new LoginFailedException();
        }
        int separator = rawRefreshToken.indexOf('.');
        if (separator <= 0 || separator == rawRefreshToken.length() - 1) {
            throw new LoginFailedException();
        }
        String sessionId = rawRefreshToken.substring(0, separator);
        AuthRefreshSession session = sessions.findByIdForUpdate(sessionId).orElseThrow(LoginFailedException::new);
        if (session.isRevoked() || !session.getExpiresAt().isAfter(Instant.now())) {
            session.setRevoked(true);
            sessions.saveAndFlush(session);
            throw new LoginFailedException();
        }
        String presentedHash = hash(rawRefreshToken);
        if (!MessageDigest.isEqual(session.getTokenHash().getBytes(StandardCharsets.US_ASCII),
                presentedHash.getBytes(StandardCharsets.US_ASCII))) {
            session.setRevoked(true);
            sessions.saveAndFlush(session);
            throw new RefreshReplayException();
        }
        Utente user = users.findById(session.getUtenteId()).orElseThrow(LoginFailedException::new);
        if (user.getStato() == StatoCliente.SOSPESO) {
            session.setRevoked(true);
            sessions.saveAndFlush(session);
            throw new LoginFailedException();
        }
        String nextToken = generateRefreshToken(session.getId());
        session.setTokenHash(hash(nextToken));
        session.setExpiresAt(Instant.now().plusSeconds(refreshTokenDays * 24L * 60L * 60L));
        sessions.save(session);
        return new AuthResult(createAccessToken(user, session.getId()), response(user), nextToken);
    }

    @Transactional
    public void logout(Long userId, String sessionId, String refreshCookie) {
        if (sessionId == null && refreshCookie != null) {
            int separator = refreshCookie.indexOf('.');
            if (separator > 0) {
                sessionId = refreshCookie.substring(0, separator);
            }
        }
        if (sessionId == null) {
            return;
        }
        AuthRefreshSession session = sessions.findByIdForUpdate(sessionId).orElse(null);
        if (session != null && (userId == null || session.getUtenteId().equals(userId))) {
            session.setRevoked(true);
            sessions.save(session);
        }
    }

    @Transactional
    public void revokeUserSessions(Long userId) {
        sessions.revokeAllByUtenteId(userId);
    }

    @Transactional
    public void bootstrapAdmin(String email, String password) {
        String normalizedEmail = normalizeEmail(email);
        Utente existing = users.findByEmail(normalizedEmail).orElse(null);
        if (existing != null) {
            if (existing.getRuolo() != Ruolo.AMMINISTRATORE) {
                throw new IllegalStateException("L'email di bootstrap è già utilizzata da un account non amministratore");
            }
            return;
        }
        if (users.existsByRuolo(Ruolo.AMMINISTRATORE)) {
            throw new IllegalStateException("Il bootstrap può creare solo il primo amministratore");
        }
        if (!normalizedEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalStateException("CALISTEO_ADMIN_EMAIL non contiene un indirizzo valido");
        }
        validatePasswordLength(password);
        Utente admin = new Utente("Amministratore", "Calisteo", normalizedEmail,
                passwordEncoder.encode(password), Ruolo.AMMINISTRATORE, StatoCliente.ATTIVO, LocalDate.now());
        users.save(admin);
    }

    private TokenPair createSession(Utente user) {
        String sessionId = UUID.randomUUID().toString();
        String refreshToken = generateRefreshToken(sessionId);
        Instant expiresAt = Instant.now().plusSeconds(refreshTokenDays * 24L * 60L * 60L);
        sessions.save(new AuthRefreshSession(sessionId, user.getId(), hash(refreshToken), expiresAt, sessionId));
        return new TokenPair(createAccessToken(user, sessionId), refreshToken);
    }

    private String createAccessToken(Utente user, String sessionId) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of("calisteo-api"))
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(accessTokenMinutes * 60L))
                .claim("sid", sessionId)
                .claim("role", user.getRuolo().name())
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    private String generateRefreshToken(String sessionId) {
        byte[] random = new byte[48];
        new java.security.SecureRandom().nextBytes(random);
        return sessionId + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(random);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 non disponibile", exception);
        }
    }

    private void checkRateLimit(String key, int limit) {
        long now = System.currentTimeMillis();
        Deque<Long> timestamps = attempts.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() >= LOGIN_WINDOW_MILLIS) {
                timestamps.removeFirst();
            }
            if (timestamps.size() >= limit) {
                throw new RateLimitExceededException();
            }
            timestamps.addLast(now);
        }
        if (attempts.size() > 10_000) {
            attempts.entrySet().removeIf(entry -> {
                synchronized (entry.getValue()) {
                    return entry.getValue().isEmpty()
                            || now - entry.getValue().peekLast() >= LOGIN_WINDOW_MILLIS;
                }
            });
        }
    }

    private void validatePasswordLength(String password) {
        if (password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La password deve contenere da 8 a 72 byte UTF-8");
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private UtenteResponseDto response(Utente user) {
        return new UtenteResponseDto(user.getId(), user.getNome(), user.getCognome(), user.getEmail(),
                user.getRuolo(), user.getStato(), user.getDataRegistrazione(), user.getCreatedAt(),
                user.getCreatedBy(), user.getUpdatedAt(), user.getUpdatedBy());
    }

    private record TokenPair(String accessToken, String refreshToken) {
    }
}
