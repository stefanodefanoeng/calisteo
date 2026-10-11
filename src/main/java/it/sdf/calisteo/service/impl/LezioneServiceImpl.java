package it.sdf.calisteo.service.impl;

import it.sdf.calisteo.dto.request.LezioneRequestDto;
import it.sdf.calisteo.dto.response.LezioneResponseDto;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.mapper.LezioneMapper;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.service.LezioneService;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LezioneServiceImpl implements LezioneService {

    private final LezioneRepository lezioneRepository;
    private final CorsoRepository corsoRepository;
    private final PrenotazioneLezioneRepository prenotazioneRepository;

    public LezioneServiceImpl(LezioneRepository lezioneRepository, CorsoRepository corsoRepository,
            PrenotazioneLezioneRepository prenotazioneRepository) {
        this.lezioneRepository = lezioneRepository;
        this.corsoRepository = corsoRepository;
        this.prenotazioneRepository = prenotazioneRepository;
    }

    @Override
    @Transactional
    public LezioneResponseDto create(LezioneRequestDto request) {
        validateRequest(request);
        Corso corso = requireCorso(request.getCorsoId());
        Lezione entity = LezioneMapper.toEntity(request);
        entity.setCorso(corso);
        return LezioneMapper.toResponseDto(lezioneRepository.save(entity));
    }

    @Override
    @Transactional
    public LezioneResponseDto update(Long id, LezioneRequestDto request) {
        Lezione entity = requireLezione(id);
        validateRequest(request);
        Corso corso = requireCorso(request.getCorsoId());
        long prenotazioniAttive = activeBookingCount(id);
        if (request.getMaxPartecipanti() < prenotazioniAttive) {
            throw new IllegalArgumentException("La capienza non può essere inferiore alle prenotazioni attive");
        }
        Lezione updated = LezioneMapper.toEntity(request);
        entity.setDataLezione(updated.getDataLezione());
        entity.setOraInizio(updated.getOraInizio());
        entity.setOraFine(updated.getOraFine());
        entity.setMaxPartecipanti(updated.getMaxPartecipanti());
        entity.setAnnullata(updated.getAnnullata());
        entity.setCorso(corso);
        return LezioneMapper.toResponseDto(lezioneRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        lezioneRepository.delete(requireLezione(id));
    }

    @Override
    @Transactional(readOnly = true)
    public LezioneResponseDto getById(Long id) {
        return LezioneMapper.toResponseDto(requireLezione(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LezioneResponseDto> getAll() {
        return lezioneRepository.findAll().stream().map(LezioneMapper::toResponseDto).toList();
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
}
