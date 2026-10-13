package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.CorsoRequestDto;
import it.sdf.calisteo.dto.CorsoResponseDto;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.GiornoSettimana;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CorsoService {

    private final CorsoRepository corsoRepository;
    private final LezioneRepository lezioneRepository;
    private final IstruttoreService istruttoreService;

    public CorsoService(CorsoRepository corsoRepository, LezioneRepository lezioneRepository,
            IstruttoreService istruttoreService) {
        this.corsoRepository = corsoRepository;
        this.lezioneRepository = lezioneRepository;
        this.istruttoreService = istruttoreService;
    }

    @Transactional
    public CorsoResponseDto create(CorsoRequestDto request) {
        validateRequest(request);
        Corso entity = toEntity(request);
        entity.setIstruttore(istruttoreService.requireIstruttore(request.getIstruttoreId()));
        Corso corso = corsoRepository.save(entity);
        generateLessons(corso);
        return toResponseDto(corso);
    }

    @Transactional
    public CorsoResponseDto update(Long id, CorsoRequestDto request) {
        Corso entity = requireCorso(id);
        validateRequest(request);
        Utente istruttore = istruttoreService.requireIstruttore(request.getIstruttoreId());
        Long precedenteIstruttoreId = entity.getIstruttore().getId();
        if (!precedenteIstruttoreId.equals(istruttore.getId())) {
            propagateIstruttore(entity.getId(), precedenteIstruttoreId, istruttore);
        }
        Corso updated = toEntity(request);
        entity.setNome(updated.getNome());
        entity.setDescrizione(updated.getDescrizione());
        entity.setMaxPartecipanti(updated.getMaxPartecipanti());
        entity.setDataInizio(updated.getDataInizio());
        entity.setDataFine(updated.getDataFine());
        entity.setOraInizio(updated.getOraInizio());
        entity.setOraFine(updated.getOraFine());
        entity.setGiorniSettimana(updated.getGiorniSettimana());
        entity.setAttivo(updated.getAttivo());
        entity.setIstruttore(istruttore);
        Corso saved = corsoRepository.save(entity);
        generateLessons(saved);
        return toResponseDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        corsoRepository.delete(requireCorso(id));
    }

    @Transactional(readOnly = true)
    public CorsoResponseDto getById(Long id) {
        return toResponseDto(requireCorso(id));
    }

    @Transactional(readOnly = true)
    public List<CorsoResponseDto> getAll() {
        return corsoRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private Corso requireCorso(Long id) {
        return corsoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Corso non trovato: " + id));
    }

    private void validateRequest(CorsoRequestDto request) {
        if (request == null || request.getNome() == null || request.getNome().isBlank()
                || request.getMaxPartecipanti() == null || request.getDataInizio() == null
                || request.getDataFine() == null || request.getOraInizio() == null
                || request.getOraFine() == null || request.getGiorniSettimana() == null
                || request.getGiorniSettimana().isEmpty() || request.getAttivo() == null
                || request.getIstruttoreId() == null) {
            throw new IllegalArgumentException("Dati obbligatori del corso mancanti");
        }
        if (request.getMaxPartecipanti() <= 0 || request.getDataFine().isBefore(request.getDataInizio())
                || !request.getOraFine().isAfter(request.getOraInizio())) {
            throw new IllegalArgumentException("Date, orari o capienza del corso non validi");
        }
    }

    private void propagateIstruttore(Long corsoId, Long precedenteIstruttoreId, Utente istruttore) {
        LocalDateTime adesso = LocalDateTime.now();
        for (Lezione lezione : lezioneRepository.findByCorsoId(corsoId)) {
            if (!Boolean.TRUE.equals(lezione.getAnnullata())
                    && lezione.getDataLezione().atTime(lezione.getOraInizio()).isAfter(adesso)
                    && lezione.getIstruttore() != null
                    && precedenteIstruttoreId.equals(lezione.getIstruttore().getId())) {
                lezione.setIstruttore(istruttore);
            }
        }
    }

    private void generateLessons(Corso corso) {
        if (!Boolean.TRUE.equals(corso.getAttivo())) {
            return;
        }
        List<Lezione> existingLessons = lezioneRepository.findByCorsoId(corso.getId());
        LocalDate date = corso.getDataInizio();
        while (!date.isAfter(corso.getDataFine())) {
            if (corso.getGiorniSettimana().contains(toGymWeekday(date.getDayOfWeek()))) {
                LocalDate scheduledDate = date;
                Lezione existing = existingLessons.stream()
                        .filter(lezione -> scheduledDate.equals(lezione.getDataLezione()))
                        .findFirst().orElse(null);
                if (existing == null) {
                    lezioneRepository.save(new Lezione(date, corso.getOraInizio(), corso.getOraFine(),
                            corso.getMaxPartecipanti(), false, corso));
                } else if (existing.getPrenotazioni().isEmpty()) {
                    existing.setOraInizio(corso.getOraInizio());
                    existing.setOraFine(corso.getOraFine());
                    existing.setMaxPartecipanti(corso.getMaxPartecipanti());
                    lezioneRepository.save(existing);
                }
            }
            date = date.plusDays(1);
        }
    }

    private GiornoSettimana toGymWeekday(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> GiornoSettimana.LUNEDI;
            case TUESDAY -> GiornoSettimana.MARTEDI;
            case WEDNESDAY -> GiornoSettimana.MERCOLEDI;
            case THURSDAY -> GiornoSettimana.GIOVEDI;
            case FRIDAY -> GiornoSettimana.VENERDI;
            case SATURDAY -> GiornoSettimana.SABATO;
            case SUNDAY -> GiornoSettimana.DOMENICA;
        };
    }

    private Corso toEntity(CorsoRequestDto request) {
        return new Corso(request.getNome(), request.getDescrizione(), request.getMaxPartecipanti(),
                request.getDataInizio(), request.getDataFine(), request.getOraInizio(), request.getOraFine(),
                request.getGiorniSettimana(), request.getAttivo());
    }

    private CorsoResponseDto toResponseDto(Corso corso) {
        CorsoResponseDto response = new CorsoResponseDto(corso.getId(), corso.getNome(), corso.getDescrizione(),
                corso.getMaxPartecipanti(), corso.getDataInizio(), corso.getDataFine(), corso.getOraInizio(),
                corso.getOraFine(), corso.getGiorniSettimana(), corso.getAttivo(),
                corso.getCreated(), corso.getUpdated());
        response.setIstruttoreId(corso.getIstruttore().getId());
        return response;
    }
}
