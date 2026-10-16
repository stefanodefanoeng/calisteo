package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.IstruttoreLezioneRequestDto;
import it.sdf.calisteo.dto.LezioneRequestDto;
import it.sdf.calisteo.dto.LezioneResponseDto;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LezioneService {

    private final LezioneRepository lezioneRepository;
    private final CorsoRepository corsoRepository;
    private final PrenotazioneLezioneRepository prenotazioneRepository;
    private final UtenteRepository utenteRepository;
    private final IstruttoreService istruttoreService;

    public LezioneService(LezioneRepository lezioneRepository, CorsoRepository corsoRepository,
            PrenotazioneLezioneRepository prenotazioneRepository, UtenteRepository utenteRepository,
            IstruttoreService istruttoreService) {
        this.lezioneRepository = lezioneRepository;
        this.corsoRepository = corsoRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.utenteRepository = utenteRepository;
        this.istruttoreService = istruttoreService;
    }

    @Transactional
    public LezioneResponseDto create(LezioneRequestDto request) {
        validateRequest(request);
        Corso corso = requireCorso(request.getCorsoId());
        Long actorId = AuthenticatedActor.requireId();
        if (corso.getIstruttore() == null || !corso.getIstruttore().getId().equals(actorId)) {
            throw new AccessDeniedException("Il corso non appartiene all'istruttore autenticato");
        }
        Lezione entity = toEntity(request);
        entity.setCorso(corso);
        entity.setIstruttore(istruttoreService.requireIstruttore(actorId));
        return toResponseDto(lezioneRepository.save(entity));
    }

    @Transactional
    public LezioneResponseDto update(Long id, LezioneRequestDto request) {
        Lezione entity = requireOwnedLezione(id);
        validateRequest(request);
        Corso corso = requireCorso(request.getCorsoId());
        if (!entity.getCorso().getId().equals(corso.getId())) {
            throw new AccessDeniedException("Una lezione non può essere spostata a un altro corso");
        }
        long prenotazioniAttive = activeBookingCount(id);
        if (request.getMaxPartecipanti() < prenotazioniAttive) {
            throw new IllegalArgumentException("La capienza non può essere inferiore alle prenotazioni attive");
        }
        Lezione updated = toEntity(request);
        entity.setDataLezione(updated.getDataLezione());
        entity.setOraInizio(updated.getOraInizio());
        entity.setOraFine(updated.getOraFine());
        entity.setMaxPartecipanti(updated.getMaxPartecipanti());
        entity.setAnnullata(updated.getAnnullata());
        return toResponseDto(lezioneRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        lezioneRepository.delete(requireOwnedLezione(id));
    }

    @Transactional(readOnly = true)
    public LezioneResponseDto getById(Long id) {
        Lezione lezione = requireLezione(id);
        if (isInstructor()) {
            requireOwner(lezione);
        } else if (!lezione.getDataLezione().atTime(lezione.getOraInizio()).isAfter(LocalDateTime.now())) {
            throw new EntityNotFoundException("Lezione non trovata: " + id);
        }
        return toResponseDto(lezione);
    }

    @Transactional(readOnly = true)
    public List<LezioneResponseDto> getAll(Long corsoId, LocalDate dal, LocalDate al) {
        if (dal != null && al != null && al.isBefore(dal)) {
            throw new IllegalArgumentException("La data finale deve essere uguale o successiva alla data iniziale");
        }
        List<Lezione> lessons = isInstructor()
                ? lezioneRepository.findByIstruttoreForCalendar(
                        AuthenticatedActor.requireId(), corsoId, dal, al)
                : lezioneRepository.findCalendario(LocalDate.now(), corsoId, dal, al);
        return lessons.stream().map(this::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<LezioneResponseDto> getDisponibili() {
        LocalDateTime adesso = LocalDateTime.now();
        return lezioneRepository.findDisponibili(adesso.toLocalDate(), adesso.toLocalTime())
                .stream().map(this::toResponseDto).toList();
    }

    @Transactional
    public LezioneResponseDto rinuncia(Long id) {
        Long istruttoreId = AuthenticatedActor.requireId();
        LocalDateTime adesso = LocalDateTime.now();
        // La prima operazione SQL e' la scrittura condizionale, anche per SQLite.
        Utente istruttore = utenteRepository.getReferenceById(istruttoreId);
        int modified = lezioneRepository.rinuncia(id, istruttore, adesso.toLocalDate(),
                adesso.toLocalTime(), adesso, AuthenticatedActor.requireId());
        if (modified == 0) {
            requireLezione(id);
            istruttoreService.requireIstruttore(istruttoreId);
            throw new IllegalStateException(
                    "Rinuncia consentita solo al titolare di una lezione non annullata e non iniziata");
        }
        return toResponseDto(requireLezione(id));
    }

    @Transactional
    public LezioneResponseDto prendiInCarico(Long id) {
        Long istruttoreId = AuthenticatedActor.requireId();
        LocalDateTime adesso = LocalDateTime.now();
        Utente istruttore = utenteRepository.getReferenceById(istruttoreId);
        int modified = lezioneRepository.prendiInCarico(id, istruttore, adesso.toLocalDate(),
                adesso.toLocalTime(), adesso, AuthenticatedActor.requireId());
        if (modified == 0) {
            requireLezione(id);
            istruttoreService.requireIstruttore(istruttoreId);
            throw new IllegalStateException(
                    "Presa in carico consentita solo per una lezione disponibile, non annullata e non iniziata");
        }
        return toResponseDto(requireLezione(id));
    }

    private Lezione requireLezione(Long id) {
        return lezioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lezione non trovata: " + id));
    }

    private Lezione requireOwnedLezione(Long id) {
        Lezione lezione = requireLezione(id);
        requireOwner(lezione);
        return lezione;
    }

    private void requireOwner(Lezione lezione) {
        if (lezione.getIstruttore() == null
                || !lezione.getIstruttore().getId().equals(AuthenticatedActor.requireId())) {
            throw new AccessDeniedException("La lezione non è assegnata all'istruttore autenticato");
        }
    }

    private boolean isInstructor() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ISTRUTTORE"));
    }

    private void validateRequest(LezioneRequestDto request) {
        if (request == null || request.getDataLezione() == null || request.getOraInizio() == null
                || request.getOraFine() == null || request.getMaxPartecipanti() == null
                || request.getAnnullata() == null || request.getCorsoId() == null) {
            throw new IllegalArgumentException("Dati obbligatori della lezione mancanti");
        }
        if (request.getMaxPartecipanti() <= 0 || !request.getOraFine().isAfter(request.getOraInizio())) {
            throw new IllegalArgumentException("La capienza deve essere positiva e l'ora fine successiva all'inizio");
        }
    }

    private Corso requireCorso(Long id) {
        return corsoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Corso non trovato: " + id));
    }

    private long activeBookingCount(Long lezioneId) {
        return prenotazioneRepository.findByLezioneId(lezioneId).stream()
                .map(PrenotazioneLezione::getStato)
                .filter(stato -> stato == StatoPrenotazione.PRENOTATA || stato == StatoPrenotazione.PRESENTE)
                .count();
    }

    private Lezione toEntity(LezioneRequestDto request) {
        return new Lezione(request.getDataLezione(), request.getOraInizio(), request.getOraFine(),
                request.getMaxPartecipanti(), request.getAnnullata(), null);
    }

    private LezioneResponseDto toResponseDto(Lezione lezione) {
        LezioneResponseDto response = new LezioneResponseDto(lezione.getId(), lezione.getDataLezione(),
                lezione.getOraInizio(),
                lezione.getOraFine(), lezione.getMaxPartecipanti(), lezione.getAnnullata(),
                lezione.getCorso() == null ? null : lezione.getCorso().getId(),
                lezione.getCreatedAt(), lezione.getCreatedBy(), lezione.getUpdatedAt(), lezione.getUpdatedBy());
        response.setIstruttoreId(lezione.getIstruttore() == null ? null : lezione.getIstruttore().getId());
        response.setNomeCorso(lezione.getCorso() == null ? null : lezione.getCorso().getNome());
        long occupied = prenotazioneRepository.findByLezioneId(lezione.getId()).stream()
                .filter(prenotazione -> prenotazione.getStato() == StatoPrenotazione.PRENOTATA
                        || prenotazione.getStato() == StatoPrenotazione.PRESENTE)
                .count();
        response.setPostiDisponibili(Math.max(0, lezione.getMaxPartecipanti() - (int) occupied));
        return response;
    }
}
