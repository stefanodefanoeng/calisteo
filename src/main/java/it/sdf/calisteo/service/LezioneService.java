package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.IstruttoreLezioneRequestDto;
import it.sdf.calisteo.dto.LezioneRequestDto;
import it.sdf.calisteo.dto.LezioneResponseDto;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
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
        Lezione entity = toEntity(request);
        entity.setCorso(corso);
        entity.setIstruttore(istruttoreService.requireIstruttore(corso.getIstruttore().getId()));
        return toResponseDto(lezioneRepository.save(entity));
    }

    @Transactional
    public LezioneResponseDto update(Long id, LezioneRequestDto request) {
        Lezione entity = requireLezione(id);
        validateRequest(request);
        Corso corso = requireCorso(request.getCorsoId());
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
        entity.setCorso(corso);
        return toResponseDto(lezioneRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        lezioneRepository.delete(requireLezione(id));
    }

    @Transactional(readOnly = true)
    public LezioneResponseDto getById(Long id) {
        return toResponseDto(requireLezione(id));
    }

    @Transactional(readOnly = true)
    public List<LezioneResponseDto> getAll() {
        return lezioneRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<LezioneResponseDto> getDisponibili() {
        LocalDateTime adesso = LocalDateTime.now();
        return lezioneRepository.findDisponibili(adesso.toLocalDate(), adesso.toLocalTime())
                .stream().map(this::toResponseDto).toList();
    }

    @Transactional
    public LezioneResponseDto rinuncia(Long id, IstruttoreLezioneRequestDto request) {
        Long istruttoreId = requireIstruttoreId(request);
        LocalDateTime adesso = LocalDateTime.now();
        // La prima operazione SQL e' la scrittura condizionale, anche per SQLite.
        Utente istruttore = utenteRepository.getReferenceById(istruttoreId);
        int modified = lezioneRepository.rinuncia(id, istruttore, adesso.toLocalDate(),
                adesso.toLocalTime(), adesso);
        if (modified == 0) {
            requireLezione(id);
            istruttoreService.requireIstruttore(istruttoreId);
            throw new IllegalStateException(
                    "Rinuncia consentita solo al titolare di una lezione non annullata e non iniziata");
        }
        return toResponseDto(requireLezione(id));
    }

    @Transactional
    public LezioneResponseDto prendiInCarico(Long id, IstruttoreLezioneRequestDto request) {
        Long istruttoreId = requireIstruttoreId(request);
        LocalDateTime adesso = LocalDateTime.now();
        Utente istruttore = utenteRepository.getReferenceById(istruttoreId);
        int modified = lezioneRepository.prendiInCarico(id, istruttore, adesso.toLocalDate(),
                adesso.toLocalTime(), adesso);
        if (modified == 0) {
            requireLezione(id);
            istruttoreService.requireIstruttore(istruttoreId);
            throw new IllegalStateException(
                    "Presa in carico consentita solo per una lezione disponibile, non annullata e non iniziata");
        }
        return toResponseDto(requireLezione(id));
    }

    private Long requireIstruttoreId(IstruttoreLezioneRequestDto request) {
        if (request == null || request.getIstruttoreId() == null || request.getIstruttoreId() <= 0) {
            throw new IllegalArgumentException("L'ID dell'istruttore deve essere positivo");
        }
        return request.getIstruttoreId();
    }

    private Lezione requireLezione(Long id) {
        return lezioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lezione non trovata: " + id));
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
                lezione.getCreated(), lezione.getUpdated());
        response.setIstruttoreId(lezione.getIstruttore() == null ? null : lezione.getIstruttore().getId());
        return response;
    }
}
