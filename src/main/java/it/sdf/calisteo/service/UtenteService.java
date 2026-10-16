package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.UtenteRequestDto;
import it.sdf.calisteo.dto.UtenteResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.AllenamentoEsercizio;
import it.sdf.calisteo.entity.BaseEntity;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Esercizio;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.Pagamento;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.dto.ProfiloUpdateRequestDto;
import it.sdf.calisteo.repository.AuthRefreshSessionRepository;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.PagamentoRepository;
import it.sdf.calisteo.repository.AllenamentoEsercizioRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UtenteService {

    private static final List<Class<? extends BaseEntity>> AUDITED_ENTITY_TYPES = List.of(
            Utente.class, Abbonamento.class, AllenamentoEsercizio.class, Corso.class, Esercizio.class,
            Lezione.class, Pagamento.class, PrenotazioneLezione.class, SchedaAllenamento.class,
            TariffaAbbonamento.class);

    private final UtenteRepository utenteRepository;
    private final AbbonamentoRepository abbonamentoRepository;
    private final PrenotazioneLezioneRepository prenotazioneRepository;
    private final CorsoRepository corsoRepository;
    private final LezioneRepository lezioneRepository;
    private final SchedaAllenamentoRepository schedaRepository;
    private final AuthRefreshSessionRepository refreshSessions;
    private final PagamentoRepository pagamentoRepository;
    private final AllenamentoEsercizioRepository allenamentoRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    public UtenteService(UtenteRepository utenteRepository, AbbonamentoRepository abbonamentoRepository,
            PrenotazioneLezioneRepository prenotazioneRepository, CorsoRepository corsoRepository,
            LezioneRepository lezioneRepository, SchedaAllenamentoRepository schedaRepository,
            AuthRefreshSessionRepository refreshSessions, PagamentoRepository pagamentoRepository,
            AllenamentoEsercizioRepository allenamentoRepository, PasswordEncoder passwordEncoder,
            EntityManager entityManager) {
        this.utenteRepository = utenteRepository;
        this.abbonamentoRepository = abbonamentoRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.corsoRepository = corsoRepository;
        this.lezioneRepository = lezioneRepository;
        this.schedaRepository = schedaRepository;
        this.refreshSessions = refreshSessions;
        this.pagamentoRepository = pagamentoRepository;
        this.allenamentoRepository = allenamentoRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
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
        DeletionPreviewDto preview = previewDelete(entity);
        if (!preview.allowed()) {
            throw new IllegalStateException(preview.reason());
        }
        if (entity.getRuolo() == Ruolo.CLIENTE) {
            List<it.sdf.calisteo.entity.Abbonamento> subscriptions = abbonamentoRepository.findByUtenteId(id);
            for (it.sdf.calisteo.entity.Abbonamento subscription : subscriptions) {
                pagamentoRepository.deleteByAbbonamentoId(subscription.getId());
            }
            prenotazioneRepository.deleteByUtenteId(id);
            List<it.sdf.calisteo.entity.SchedaAllenamento> allClientSheets = schedaRepository.findByUtenteId(id);
            List<Long> sheetIds = allClientSheets.stream()
                    .map(it.sdf.calisteo.entity.SchedaAllenamento::getId).toList();
            if (!sheetIds.isEmpty()) {
                allenamentoRepository.deleteBySchedaIds(sheetIds);
            }
            schedaRepository.deleteAll(allClientSheets);
            abbonamentoRepository.deleteByUtenteId(id);
        } else if (entity.getRuolo() == Ruolo.ISTRUTTORE) {
            List<it.sdf.calisteo.entity.Corso> courses = corsoRepository.findByIstruttoreId(id);
            courses.forEach(course -> course.setIstruttore(null));
            corsoRepository.saveAll(courses);
            List<it.sdf.calisteo.entity.Lezione> assignedLessons = lezioneRepository.findByIstruttoreId(id);
            assignedLessons.forEach(lesson -> lesson.setIstruttore(null));
            lezioneRepository.saveAll(assignedLessons);
            List<it.sdf.calisteo.entity.SchedaAllenamento> authoredSheets = schedaRepository.findByIstruttoreIdOrderByCreatedAtDesc(id);
            authoredSheets.forEach(sheet -> sheet.setIstruttore(null));
            schedaRepository.saveAllAndFlush(authoredSheets);
            lezioneRepository.flush();
            corsoRepository.flush();
        }
        refreshSessions.deleteAllByUtenteId(id);
        clearAuditActor(id);
        utenteRepository.deleteById(id);
    }

    private void clearAuditActor(Long userId) {
        entityManager.flush();
        for (Class<? extends BaseEntity> entityType : AUDITED_ENTITY_TYPES) {
            entityManager.createQuery("update " + entityType.getSimpleName()
                    + " e set e.createdBy = null where e.createdBy = :userId")
                    .setParameter("userId", userId)
                    .executeUpdate();
            entityManager.createQuery("update " + entityType.getSimpleName()
                    + " e set e.updatedBy = null where e.updatedBy = :userId")
                    .setParameter("userId", userId)
                    .executeUpdate();
        }
        entityManager.clear();
    }

    @Transactional(readOnly = true)
    public DeletionPreviewDto previewDelete(Long id) {
        return previewDelete(requireUtente(id));
    }

    private DeletionPreviewDto previewDelete(Utente user) {
        List<String> details = new java.util.ArrayList<>();
        String reason = null;
        if (user.getRuolo() == Ruolo.CLIENTE) {
            List<it.sdf.calisteo.entity.Abbonamento> subscriptions = abbonamentoRepository.findByUtenteId(user.getId());
            long payments = subscriptions.stream().mapToLong(subscription ->
                    pagamentoRepository.findByAbbonamentoId(subscription.getId()).size()).sum();
            List<it.sdf.calisteo.entity.SchedaAllenamento> sheets = schedaRepository.findByUtenteId(user.getId());
            List<Long> sheetIds = sheets.stream().map(it.sdf.calisteo.entity.SchedaAllenamento::getId).toList();
            long prescriptions = sheetIds.isEmpty() ? 0 : allenamentoRepository.findBySchedaAllenamentoIdIn(sheetIds).size();
            details.add("Abbonamenti eliminati: " + subscriptions.size());
            details.add("Pagamenti eliminati: " + payments);
            details.add("Prenotazioni eliminate: " + prenotazioneRepository.findByUtenteId(user.getId()).size());
            details.add("Schede eliminate: " + sheets.size());
            details.add("Allenamenti/esercizi eliminati: " + prescriptions);
        } else if (user.getRuolo() == Ruolo.ISTRUTTORE) {
            List<it.sdf.calisteo.entity.Corso> courses = corsoRepository.findByIstruttoreId(user.getId());
            List<Long> courseIds = courses.stream().map(it.sdf.calisteo.entity.Corso::getId).toList();
            long courseLessons = courseIds.isEmpty() ? 0 : lezioneRepository.findByCorsoIdIn(courseIds).size();
            long externalAssignedLessons = lezioneRepository.findByIstruttoreId(user.getId()).stream()
                    .filter(lesson -> !courseIds.contains(lesson.getCorso().getId())).count();
            long sheets = schedaRepository.findByIstruttoreIdOrderByCreatedAtDesc(user.getId()).size();
            details.add("Corsi conservati e resi orfani: " + courses.size());
            details.add("Lezioni dei corsi conservate: " + courseLessons);
            details.add("Altre lezioni assegnate conservate e rese orfane: " + externalAssignedLessons);
            details.add("Schede conservate e rese orfane: " + sheets);
            details.add("Le prenotazioni esistenti restano invariate.");
        } else if (user.getRuolo() == Ruolo.AMMINISTRATORE) {
            if (user.getId().equals(AuthenticatedActor.requireId())) {
                reason = "Non è possibile eliminare il proprio account amministratore.";
            } else if (utenteRepository.countByRuolo(Ruolo.AMMINISTRATORE) <= 1) {
                reason = "Non è possibile eliminare l'ultimo account amministratore.";
            }
            details.add("Sessioni di autenticazione eliminate: tutte.");
        } else {
            reason = "Ruolo utente non supportato per l'eliminazione.";
        }
        return new DeletionPreviewDto(
                "Eliminare definitivamente " + user.getNome() + " " + user.getCognome() + " (" + user.getRuolo() + ")?",
                List.copyOf(details), reason == null, reason);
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
    public List<it.sdf.calisteo.dto.UtenteSelettoreDto> getInstructorSelector() {
        return utenteRepository.findByRuoloOrderByCognomeAscNomeAsc(Ruolo.ISTRUTTORE).stream()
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
                utente.getCreatedAt(), utente.getCreatedBy(), utente.getUpdatedAt(), utente.getUpdatedBy());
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
