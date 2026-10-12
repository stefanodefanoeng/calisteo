package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.SchedaAllenamentoRequestDto;
import it.sdf.calisteo.dto.SchedaAllenamentoResponseDto;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SchedaAllenamentoService {

    private final SchedaAllenamentoRepository schedaRepository;
    private final UtenteRepository utenteRepository;

    public SchedaAllenamentoService(SchedaAllenamentoRepository schedaRepository,
            UtenteRepository utenteRepository) {
        this.schedaRepository = schedaRepository;
        this.utenteRepository = utenteRepository;
    }

    @Transactional
    public SchedaAllenamentoResponseDto create(SchedaAllenamentoRequestDto request) {
        validateRequest(request);
        Utente utente = requireCliente(request.getUtenteId());
        validateSingleActive(utente.getId(), request.getAttiva(), null);
        SchedaAllenamento entity = toEntity(request);
        entity.setUtente(utente);
        return toResponseDto(schedaRepository.save(entity));
    }

    @Transactional
    public SchedaAllenamentoResponseDto update(Long id, SchedaAllenamentoRequestDto request) {
        SchedaAllenamento entity = requireScheda(id);
        validateRequest(request);
        Utente utente = requireCliente(request.getUtenteId());
        validateSingleActive(utente.getId(), request.getAttiva(), id);
        SchedaAllenamento updated = toEntity(request);
        entity.setTitolo(updated.getTitolo());
        entity.setDescrizione(updated.getDescrizione());
        entity.setDataCreazione(updated.getDataCreazione());
        entity.setAttiva(updated.getAttiva());
        entity.setUtente(utente);
        return toResponseDto(schedaRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        schedaRepository.delete(requireScheda(id));
    }

    @Transactional(readOnly = true)
    public SchedaAllenamentoResponseDto getById(Long id) {
        return toResponseDto(requireScheda(id));
    }

    @Transactional(readOnly = true)
    public List<SchedaAllenamentoResponseDto> getAll() {
        return schedaRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private SchedaAllenamento requireScheda(Long id) {
        return schedaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Scheda allenamento non trovata: " + id));
    }

    private void validateRequest(SchedaAllenamentoRequestDto request) {
        if (request == null || request.getTitolo() == null || request.getTitolo().isBlank()
                || request.getDataCreazione() == null || request.getAttiva() == null
                || request.getUtenteId() == null) {
            throw new IllegalArgumentException("Dati obbligatori della scheda di allenamento mancanti");
        }
    }

    private Utente requireCliente(Long id) {
        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utente non trovato: " + id));
        if (utente.getRuolo() != Ruolo.CLIENTE) {
            throw new IllegalArgumentException("Una scheda di allenamento può appartenere solo a un cliente");
        }
        return utente;
    }

    private void validateSingleActive(Long utenteId, Boolean attiva, Long excludedId) {
        if (!Boolean.TRUE.equals(attiva)) {
            return;
        }
        boolean anotherActive = schedaRepository.findAll().stream()
                .anyMatch(scheda -> scheda.getUtente() != null
                        && utenteId.equals(scheda.getUtente().getId())
                        && Boolean.TRUE.equals(scheda.getAttiva())
                        && !scheda.getId().equals(excludedId));
        if (anotherActive) {
            throw new IllegalStateException("Il cliente possiede già una scheda attiva");
        }
    }

    private SchedaAllenamento toEntity(SchedaAllenamentoRequestDto request) {
        return new SchedaAllenamento(request.getTitolo(), request.getDescrizione(),
                request.getDataCreazione(), request.getAttiva(), null);
    }

    private SchedaAllenamentoResponseDto toResponseDto(SchedaAllenamento scheda) {
        return new SchedaAllenamentoResponseDto(scheda.getId(), scheda.getTitolo(), scheda.getDescrizione(),
                scheda.getDataCreazione(), scheda.getAttiva(),
                scheda.getUtente() == null ? null : scheda.getUtente().getId(),
                scheda.getCreated(), scheda.getUpdated());
    }
}
