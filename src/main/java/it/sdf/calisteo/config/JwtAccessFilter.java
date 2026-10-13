package it.sdf.calisteo.config;

import it.sdf.calisteo.entity.AuthRefreshSession;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.StatoCliente;
import it.sdf.calisteo.repository.AuthRefreshSessionRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAccessFilter extends OncePerRequestFilter {

    private final JwtDecoder decoder;
    private final AuthRefreshSessionRepository sessions;
    private final UtenteRepository users;

    public JwtAccessFilter(JwtDecoder decoder, AuthRefreshSessionRepository sessions, UtenteRepository users) {
        this.decoder = decoder;
        this.sessions = sessions;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            Jwt jwt;
            try {
                jwt = decoder.decode(authorization.substring(7));
            } catch (JwtException | IllegalArgumentException exception) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            if (!validSession(jwt)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            Utente user = users.findById(Long.valueOf(jwt.getSubject())).orElse(null);
            if (user == null || user.getStato() == StatoCliente.SOSPESO) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            var authentication = SecurityConfiguration.authenticationFor(jwt, user);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        chain.doFilter(request, response);
    }

    private boolean validSession(Jwt jwt) {
        String sessionId = jwt.getClaimAsString("sid");
        if (sessionId == null || jwt.getSubject() == null) {
            return false;
        }
        AuthRefreshSession session = sessions.findById(sessionId).orElse(null);
        if (session == null || session.isRevoked() || !session.getExpiresAt().isAfter(Instant.now())) {
            return false;
        }
        try {
            return session.getUtenteId().equals(Long.valueOf(jwt.getSubject()));
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
