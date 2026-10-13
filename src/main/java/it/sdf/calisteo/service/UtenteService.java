package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.UtenteRequestDto;
import it.sdf.calisteo.dto.UtenteResponseDto;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoCliente;
import it.sdf.calisteo.dto.ProfiloUpdateRequestDto;
import it.sdf.calisteo.repository.AuthRefreshSessionRepository;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UtenteService {

    private final UtenteRepository utenteRepository;
    private final AbbonamentoRepository abbonamentoRepository;
    private final PrenotazioneLezioneRepository prenotazioneRepository;
    private final CorsoRepository corsoRepository;
    private final LezioneRepository lezioneRepository;
    private final SchedaAllenamentoRepository schedaRepository;
    private final AuthRefreshSessionRepository refreshSessions;
    private final PasswordEncoder passwordEncoder;

    public UtenteService(UtenteRepository utenteRepository, AbbonamentoRepository abbonamentoRepository,
            PrenotazioneLezioneRepository prenotazioneRepository, CorsoRepository corsoRepository,
            LezioneRepository lezioneRepository, SchedaAllenamentoRepository schedaRepository,
            AuthRefreshSessionRepository refreshSessions, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.abbonamentoRepository = abbonamentoRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.corsoRepository = corsoRepository;
        this.lezioneRepository = lezioneRepository;
        this.schedaRepository = schedaRepository;
        this.refreshSessions = refreshSessions;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UtenteResponseDto create(UtenteRequestDto request) {
        validateEmail(request, null);
        if (request.getRuolo() != Ruolo.CLIENTE && request.getRuolo() != Ruolo.ISTRUTTORE) {
            throw new IllegalArgumentException("È possibile creare solo account CLIENTE o ISTRUTTORE");
        }
        validatePassword(request.getPassword());
        Utente entity = toEntity(request);
        entity.setPassword(passwordEncoder.encode(request.getPassword()));
        return toResponseDto(utenteRepository.save(entity));
    }

    @Transactional
    public UtenteResponseDto update(Long id, UtenteRequestDto request) {
        Utente entity = requireUtente(id);
        if (entity.getRuolo() == Ruolo.AMMINISTRATORE || request.getRuolo() == Ruolo.AMMINISTRATORE) {
            throw new IllegalArgumentException("Gli account amministratore non sono modificabili tramite gestione utenti");
        }
        validateEmail(request, id);
        Utente updated = toEntity(request);
        if (updated.getRuolo() != entity.getRuolo()) {
            if (hasClienteReferences(id) || hasIstruttoreReferences(id)) {
                throw new IllegalStateException("Non è possibile cambiare ruolo a un utente con associazioni esistenti");
            }
        }
        entity.setNome(updated.getNome());
        entity.setCognome(updated.getCognome());
        entity.setEmail(updated.getEmail());
        boolean identityChanged = updated.getRuolo() != entity.getRuolo()
                || updated.getStato() != entity.getStato();
        entity.setRuolo(updated.getRuolo());
        entity.setStato(updated.getStato());
        entity.setDataRegistrazione(updated.getDataRegistrazione());
        if (identityChanged) {
            refreshSessions.revokeAllByUtenteId(id);
        }
        return toResponseDto(utenteRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        Utente entity = requireUtente(id);
        if (hasClienteReferences(id) || hasIstruttoreReferences(id)) {
            throw new IllegalStateException("Non è possibile eliminare un utente con associazioni esistenti");
        }
        refreshSessions.revokeAllByUtenteId(id);
        utenteRepository.delete(entity);
    }

    @Transactional
    public void resetPassword(Long id, String nuovaPassword) {
        validatePassword(nuovaPassword);
        Utente user = requireUtente(id);
        if (user.getRuolo() != Ruolo.CLIENTE && user.getRuolo() != Ruolo.ISTRUTTORE) {
            throw new IllegalArgumentException("Il reset è consentito solo per account CLIENTE o ISTRUTTORE");
        }
        user.setPassword(passwordEncoder.encode(nuovaPassword));
        refreshSessions.revokeAllByUtenteId(id);
    }

    @Transactional
    public UtenteResponseDto updateCurrentProfile(ProfiloUpdateRequestDto request) {
        Utente user = requireUtente(AuthenticatedActor.requireId());
        user.setNome(request.nome().trim());
        user.setCognome(request.cognome().trim());
        return toResponseDto(user);
    }

    @Transactional
    public void changeCurrentPassword(String currentPassword, String newPassword) {
        validatePassword(newPassword);
        Utente user = requireUtente(AuthenticatedActor.requireId());
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Password attuale non corretta");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("La nuova password deve essere diversa da quella attuale");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        refreshSessions.revokeAllByUtenteId(user.getId());
    }

    @Transactional(readOnly = true)
    public List<it.sdf.calisteo.dto.UtenteSelettoreDto> getClientSelector() {
        return utenteRepository.findByRuoloOrderByCognomeAscNomeAsc(Ruolo.CLIENTE).stream()
                .map(user -> new it.sdf.calisteo.dto.UtenteSelettoreDto(
                        user.getId(), user.getNome(), user.getCognome()))
                .toList();
    }

    @Transactional(readOnly = true)
    public UtenteResponseDto getById(Long id) {
        return toResponseDto(requireUtente(id));
    }

    @Transactional(readOnly = true)
    public List<UtenteResponseDto> getAll() {
        return utenteRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private Utente requireUtente(Long id) {
        return utenteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utente non trovato: " + id));
    }

    private boolean hasClienteReferences(Long id) {
        return !abbonamentoRepository.findByUtenteId(id).isEmpty()
                || !prenotazioneRepository.findByUtenteId(id).isEmpty()
                || schedaRepository.existsByUtenteId(id);
    }

    private boolean hasIstruttoreReferences(Long id) {
        return corsoRepository.existsByIstruttoreId(id)
                || lezioneRepository.existsByIstruttoreId(id)
                || schedaRepository.existsByIstruttoreId(id);
    }

    private Utente toEntity(UtenteRequestDto request) {
        return new Utente(request.getNome(), request.getCognome(), normalizeEmail(request.getEmail()), request.getPassword(),
                request.getRuolo(), request.getStato(), request.getDataRegistrazione());
    }

    private UtenteResponseDto toResponseDto(Utente utente) {
        return new UtenteResponseDto(utente.getId(), utente.getNome(), utente.getCognome(), utente.getEmail(),
                utente.getRuolo(), utente.getStato(), utente.getDataRegistrazione(),
                utente.getCreated(), utente.getUpdated());
    }

    private void validateEmail(UtenteRequestDto request, Long excludedId) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email è obbligatoria");
        }
        String email = normalizeEmail(request.getEmail());
        request.setEmail(email);
        utenteRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(excludedId)) {
                throw new IllegalArgumentException("Email già registrata");
            }
        });
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private void validatePassword(String password) {
        if (password == null || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 8
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La password deve contenere da 8 a 72 byte UTF-8");
        }
    }
}
