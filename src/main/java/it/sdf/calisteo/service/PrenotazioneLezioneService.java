package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.PrenotazioneLezioneCreateRequestDto;
import it.sdf.calisteo.dto.PrenotazioneLezioneResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import it.sdf.calisteo.entity.enums.StatoCliente;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrenotazioneLezioneService {

    private final PrenotazioneLezioneRepository prenotazioneRepository;
    private final UtenteRepository utenteRepository;
    private final LezioneRepository lezioneRepository;
    private final AbbonamentoRepository abbonamentoRepository;

    public PrenotazioneLezioneService(PrenotazioneLezioneRepository prenotazioneRepository,
            UtenteRepository utenteRepository, LezioneRepository lezioneRepository,
            AbbonamentoRepository abbonamentoRepository) {
        this.prenotazioneRepository = prenotazioneRepository;
        this.utenteRepository = utenteRepository;
        this.lezioneRepository = lezioneRepository;
        this.abbonamentoRepository = abbonamentoRepository;
    }

    @Transactional
    public PrenotazioneLezioneResponseDto createForCurrentUser(PrenotazioneLezioneCreateRequestDto request) {
        if (request == null || request.lezioneId() == null || request.lezioneId() <= 0) {
            throw new IllegalArgumentException("L'ID della lezione è obbligatorio");
        }
        if (prenotazioneRepository.acquireBookingWriteLock(request.lezioneId()) == 0) {
            throw new EntityNotFoundException("Lezione non trovata: " + request.lezioneId());
        }
        Utente utente = requireCurrentCliente();
        Lezione lezione = requireLezione(request.lezioneId());
        validateBookable(utente, lezione);

        List<PrenotazioneLezione> existingForLesson = prenotazioneRepository.findByLezioneId(lezione.getId());
        PrenotazioneLezione existing = prenotazioneRepository
                .findByUtenteIdAndLezioneId(utente.getId(), lezione.getId()).orElse(null);
        if (existing != null && existing.getStato() != StatoPrenotazione.CANCELLATA) {
            throw new IllegalStateException("Esiste già una prenotazione per questa lezione");
        }
        long occupied = existingForLesson.stream()
                .filter(item -> item.getStato() == StatoPrenotazione.PRENOTATA
                        || item.getStato() == StatoPrenotazione.PRESENTE)
                .count();
        if (lezione.getMaxPartecipanti() == null || occupied >= lezione.getMaxPartecipanti()) {
            throw new IllegalStateException("La lezione ha raggiunto il numero massimo di partecipanti");
        }

        LocalDateTime now = LocalDateTime.now();
        PrenotazioneLezione booking = existing == null
                ? new PrenotazioneLezione(now, StatoPrenotazione.PRENOTATA, utente, lezione)
                : existing;
        booking.setDataPrenotazione(now);
        booking.setStato(StatoPrenotazione.PRENOTATA);
        booking.setUtente(utente);
        booking.setLezione(lezione);
        return toResponseDto(prenotazioneRepository.save(booking));
    }

    @Transactional
    public PrenotazioneLezioneResponseDto cancelForCurrentUser(Long id) {
        PrenotazioneLezione booking = requireOwnedBooking(id);
        if (prenotazioneRepository.acquireBookingWriteLock(booking.getLezione().getId()) == 0) {
            throw new EntityNotFoundException("Prenotazione non trovata: " + id);
        }
        booking = requireOwnedBooking(id);
        if (booking.getStato() != StatoPrenotazione.PRENOTATA) {
            throw new IllegalStateException("È possibile cancellare solo una prenotazione attiva");
        }
        LocalDateTime startsAt = booking.getLezione().getDataLezione().atTime(booking.getLezione().getOraInizio());
        if (!startsAt.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("La prenotazione non può essere cancellata dopo l'inizio della lezione");
        }
        booking.setStato(StatoPrenotazione.CANCELLATA);
        return toResponseDto(prenotazioneRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public PrenotazioneLezioneResponseDto getById(Long id) {
        return toResponseDto(requireOwnedBooking(id));
    }

    @Transactional(readOnly = true)
    public List<PrenotazioneLezioneResponseDto> getAll() {
        List<PrenotazioneLezione> bookings = isStaff()
                ? (isInstructor()
                        ? prenotazioneRepository.findByLezioneIstruttoreId(AuthenticatedActor.requireId())
                        : prenotazioneRepository.findAll())
                : prenotazioneRepository.findByUtenteId(AuthenticatedActor.requireId());
        return bookings.stream()
                .map(this::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public DeletionPreviewDto previewDelete(Long id) {
        PrenotazioneLezione booking = requireStaffBooking(id);
        return new DeletionPreviewDto("Eliminare definitivamente la prenotazione #" + id + "?",
                List.of("Cliente: " + booking.getUtente().getNome() + " " + booking.getUtente().getCognome(),
                        "Lezione: #" + booking.getLezione().getId() + " — " + booking.getLezione().getDataLezione(),
                        "Stato: " + booking.getStato(),
                        "La capienza disponibile verrà ricalcolata dalle prenotazioni rimaste."),
                true, null);
    }

    @Transactional
    public void deleteByStaff(Long id) {
        PrenotazioneLezione booking = requireStaffBooking(id);
        Long lessonId = booking.getLezione().getId();
        if (prenotazioneRepository.acquireBookingWriteLock(lessonId) == 0) {
            throw new EntityNotFoundException("Prenotazione non trovata: " + id);
        }
        booking = requireStaffBooking(id);
        prenotazioneRepository.delete(booking);
    }

    private Utente requireCurrentCliente() {
        Utente utente = utenteRepository.findById(AuthenticatedActor.requireId())
                .orElseThrow(() -> new EntityNotFoundException("Utente autenticato non trovato"));
        if (utente.getRuolo() != Ruolo.CLIENTE) {
            throw new AccessDeniedException("Solo un cliente può prenotare lezioni");
        }
        if (utente.getStato() == StatoCliente.SOSPESO) {
            throw new IllegalStateException("Un cliente sospeso non può prenotare lezioni");
        }
        return utente;
    }

    private Lezione requireLezione(Long id) {
        return lezioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lezione non trovata: " + id));
    }

    private void validateBookable(Utente utente, Lezione lezione) {
        LocalDateTime startsAt = lezione.getDataLezione().atTime(lezione.getOraInizio());
        if (!startsAt.isAfter(LocalDateTime.now())) {
            throw new IllegalStateException("Non è possibile prenotare una lezione già iniziata");
        }
        if (Boolean.TRUE.equals(lezione.getAnnullata())) {
            throw new IllegalStateException("Non è possibile prenotare una lezione annullata");
        }
        if (lezione.getIstruttore() == null) {
            throw new IllegalStateException("La lezione non ha un istruttore assegnato");
        }
        boolean covered = abbonamentoRepository
                .existsByUtenteIdAndStatoAndDataInizioLessThanEqualAndDataFineGreaterThanEqual(
                        utente.getId(), StatoAbbonamento.ATTIVO,
                        lezione.getDataLezione(), lezione.getDataLezione());
        if (!covered) {
            throw new IllegalStateException("È necessario un abbonamento attivo valido alla data della lezione");
        }
    }

    private PrenotazioneLezione requireOwnedBooking(Long id) {
        PrenotazioneLezione booking = prenotazioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Prenotazione non trovata: " + id));
        if (!booking.getUtente().getId().equals(AuthenticatedActor.requireId())) {
            throw new EntityNotFoundException("Prenotazione non trovata: " + id);
        }
        return booking;
    }

    private PrenotazioneLezione requireStaffBooking(Long id) {
        if (!isStaff()) {
            throw new AccessDeniedException("Solo un amministratore o un istruttore può eliminare prenotazioni");
        }
        PrenotazioneLezione booking = prenotazioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Prenotazione non trovata: " + id));
        if (isInstructor() && (booking.getLezione().getIstruttore() == null
                || !booking.getLezione().getIstruttore().getId().equals(AuthenticatedActor.requireId()))) {
            throw new AccessDeniedException("L'istruttore può eliminare solo prenotazioni delle proprie lezioni");
        }
        return booking;
    }

    private boolean isInstructor() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ISTRUTTORE"));
    }

    private boolean isStaff() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ISTRUTTORE")
                        || authority.getAuthority().equals("ROLE_AMMINISTRATORE"));
    }

    private PrenotazioneLezioneResponseDto toResponseDto(PrenotazioneLezione prenotazione) {
        PrenotazioneLezioneResponseDto response = new PrenotazioneLezioneResponseDto(prenotazione.getId(),
                prenotazione.getDataPrenotazione(),
                prenotazione.getStato(), prenotazione.getUtente().getId(), prenotazione.getLezione().getId(),
                prenotazione.getCreatedAt(), prenotazione.getCreatedBy(),
                prenotazione.getUpdatedAt(), prenotazione.getUpdatedBy());
        response.setDataLezione(prenotazione.getLezione().getDataLezione());
        response.setOraInizio(prenotazione.getLezione().getOraInizio());
        response.setOraFine(prenotazione.getLezione().getOraFine());
        response.setCorsoId(prenotazione.getLezione().getCorso().getId());
        response.setNomeCorso(prenotazione.getLezione().getCorso().getNome());
        return response;
    }
}
