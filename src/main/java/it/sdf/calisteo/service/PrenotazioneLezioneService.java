package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.PrenotazioneLezioneRequestDto;
import it.sdf.calisteo.dto.PrenotazioneLezioneResponseDto;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrenotazioneLezioneService {

    private final PrenotazioneLezioneRepository prenotazioneRepository;
    private final UtenteRepository utenteRepository;
    private final LezioneRepository lezioneRepository;

    public PrenotazioneLezioneService(PrenotazioneLezioneRepository prenotazioneRepository,
            UtenteRepository utenteRepository, LezioneRepository lezioneRepository) {
        this.prenotazioneRepository = prenotazioneRepository;
        this.utenteRepository = utenteRepository;
        this.lezioneRepository = lezioneRepository;
    }

    @Transactional
    public PrenotazioneLezioneResponseDto create(PrenotazioneLezioneRequestDto request) {
        validateRequest(request);
        Utente utente = requireCliente(request.getUtenteId());
        Lezione lezione = requireLezione(request.getLezioneId());
        validateReservation(utente, lezione, request.getStato(), null);
        PrenotazioneLezione entity = toEntity(request);
        entity.setUtente(utente);
        entity.setLezione(lezione);
        return toResponseDto(prenotazioneRepository.save(entity));
    }

    @Transactional
    public PrenotazioneLezioneResponseDto update(Long id, PrenotazioneLezioneRequestDto request) {
        PrenotazioneLezione entity = requirePrenotazione(id);
        validateRequest(request);
        Utente utente = requireCliente(request.getUtenteId());
        Lezione lezione = requireLezione(request.getLezioneId());
        validateReservation(utente, lezione, request.getStato(), id);
        PrenotazioneLezione updated = toEntity(request);
        entity.setDataPrenotazione(updated.getDataPrenotazione());
        entity.setStato(updated.getStato());
        entity.setUtente(utente);
        entity.setLezione(lezione);
        return toResponseDto(prenotazioneRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        prenotazioneRepository.delete(requirePrenotazione(id));
    }

    @Transactional(readOnly = true)
    public PrenotazioneLezioneResponseDto getById(Long id) {
        return toResponseDto(requirePrenotazione(id));
    }

    @Transactional(readOnly = true)
    public List<PrenotazioneLezioneResponseDto> getAll() {
        return prenotazioneRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private PrenotazioneLezione requirePrenotazione(Long id) {
        return prenotazioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Prenotazione lezione non trovata: " + id));
    }

    private void validateRequest(PrenotazioneLezioneRequestDto request) {
        if (request == null || request.getUtenteId() == null || request.getLezioneId() == null
                || request.getStato() == null) {
            throw new IllegalArgumentException("Utente, lezione e stato sono obbligatori per la prenotazione");
        }
    }

    private Utente requireCliente(Long id) {
        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utente non trovato: " + id));
        if (utente.getRuolo() == Ruolo.AMMINISTRATORE) {
            throw new IllegalArgumentException("Un amministratore non può prenotare lezioni");
        }
        if (utente.getRuolo() != Ruolo.CLIENTE) {
            throw new IllegalArgumentException("Solo un cliente può prenotare lezioni");
        }
        return utente;
    }

    private Lezione requireLezione(Long id) {
        return lezioneRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lezione non trovata: " + id));
    }

    private void validateReservation(Utente utente, Lezione lezione, StatoPrenotazione stato, Long excludedId) {
        boolean occupiesSeat = stato == StatoPrenotazione.PRENOTATA || stato == StatoPrenotazione.PRESENTE;
        if (!occupiesSeat) {
            return;
        }
        if (Boolean.TRUE.equals(lezione.getAnnullata())) {
            throw new IllegalStateException("Non è possibile prenotare una lezione annullata");
        }
        List<PrenotazioneLezione> existing = prenotazioneRepository.findByLezioneId(lezione.getId());
        boolean duplicate = existing.stream().anyMatch(prenotazione -> !prenotazione.getId().equals(excludedId)
                && prenotazione.getUtente().getId().equals(utente.getId())
                && (prenotazione.getStato() == StatoPrenotazione.PRENOTATA
                        || prenotazione.getStato() == StatoPrenotazione.PRESENTE));
        if (duplicate) {
            throw new IllegalStateException("L'utente ha già una prenotazione attiva per questa lezione");
        }
        long postiOccupati = existing.stream().filter(prenotazione -> !prenotazione.getId().equals(excludedId))
                .filter(prenotazione -> prenotazione.getStato() == StatoPrenotazione.PRENOTATA
                        || prenotazione.getStato() == StatoPrenotazione.PRESENTE)
                .count();
        if (lezione.getMaxPartecipanti() == null || postiOccupati >= lezione.getMaxPartecipanti()) {
            throw new IllegalStateException("La lezione ha raggiunto il numero massimo di partecipanti");
        }
    }

    private PrenotazioneLezione toEntity(PrenotazioneLezioneRequestDto request) {
        return new PrenotazioneLezione(request.getDataPrenotazione(), request.getStato(), null, null);
    }

    private PrenotazioneLezioneResponseDto toResponseDto(PrenotazioneLezione prenotazione) {
        return new PrenotazioneLezioneResponseDto(prenotazione.getId(), prenotazione.getDataPrenotazione(),
                prenotazione.getStato(),
                prenotazione.getUtente() == null ? null : prenotazione.getUtente().getId(),
                prenotazione.getLezione() == null ? null : prenotazione.getLezione().getId(),
                prenotazione.getCreated(), prenotazione.getUpdated());
    }
}
