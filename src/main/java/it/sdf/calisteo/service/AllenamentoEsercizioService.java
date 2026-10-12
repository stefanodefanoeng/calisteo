package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.AllenamentoEsercizioRequestDto;
import it.sdf.calisteo.dto.AllenamentoEsercizioResponseDto;
import it.sdf.calisteo.entity.AllenamentoEsercizio;
import it.sdf.calisteo.entity.Esercizio;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.repository.AllenamentoEsercizioRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AllenamentoEsercizioService {

    private final AllenamentoEsercizioRepository allenamentoEsercizioRepository;

    public AllenamentoEsercizioService(AllenamentoEsercizioRepository allenamentoEsercizioRepository) {
        this.allenamentoEsercizioRepository = allenamentoEsercizioRepository;
    }

    @Transactional
    public AllenamentoEsercizioResponseDto create(AllenamentoEsercizioRequestDto request) {
        validateRequest(request);
        return toResponseDto(allenamentoEsercizioRepository.save(toEntity(request)));
    }

    @Transactional
    public AllenamentoEsercizioResponseDto update(Long id, AllenamentoEsercizioRequestDto request) {
        AllenamentoEsercizio entity = requireAllenamentoEsercizio(id);
        validateRequest(request);
        AllenamentoEsercizio updated = toEntity(request);
        entity.setOrdine(updated.getOrdine());
        entity.setSerie(updated.getSerie());
        entity.setRipetizioni(updated.getRipetizioni());
        entity.setRecuperoSecondi(updated.getRecuperoSecondi());
        entity.setNote(updated.getNote());
        entity.setSchedaAllenamento(updated.getSchedaAllenamento());
        entity.setEsercizio(updated.getEsercizio());
        return toResponseDto(allenamentoEsercizioRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        allenamentoEsercizioRepository.delete(requireAllenamentoEsercizio(id));
    }

    @Transactional(readOnly = true)
    public AllenamentoEsercizioResponseDto getById(Long id) {
        return toResponseDto(requireAllenamentoEsercizio(id));
    }

    @Transactional(readOnly = true)
    public List<AllenamentoEsercizioResponseDto> getAll() {
        return allenamentoEsercizioRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private AllenamentoEsercizio requireAllenamentoEsercizio(Long id) {
        return allenamentoEsercizioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Esercizio scheda non trovato: " + id));
    }

    private void validateRequest(AllenamentoEsercizioRequestDto request) {
        if (request == null || request.getSerie() == null || request.getRipetizioni() == null
                || request.getRecuperoSecondi() == null) {
            throw new IllegalArgumentException("Serie, ripetizioni e recupero sono obbligatori");
        }
        if (request.getSerie() <= 0 || request.getRipetizioni() <= 0 || request.getRecuperoSecondi() < 0) {
            throw new IllegalArgumentException("Serie e ripetizioni devono essere positive e il recupero non negativo");
        }
    }

    private AllenamentoEsercizio toEntity(AllenamentoEsercizioRequestDto request) {
        SchedaAllenamento scheda = null;
        if (request.getSchedaAllenamentoId() != null) {
            scheda = new SchedaAllenamento();
            scheda.setId(request.getSchedaAllenamentoId());
        }
        Esercizio esercizio = null;
        if (request.getEsercizioId() != null) {
            esercizio = new Esercizio();
            esercizio.setId(request.getEsercizioId());
        }
        return new AllenamentoEsercizio(request.getOrdine(), request.getSerie(), request.getRipetizioni(),
                request.getRecuperoSecondi(), request.getNote(), scheda, esercizio);
    }

    private AllenamentoEsercizioResponseDto toResponseDto(AllenamentoEsercizio voce) {
        return new AllenamentoEsercizioResponseDto(voce.getId(), voce.getOrdine(), voce.getSerie(),
                voce.getRipetizioni(), voce.getRecuperoSecondi(), voce.getNote(),
                voce.getSchedaAllenamento() == null ? null : voce.getSchedaAllenamento().getId(),
                voce.getEsercizio() == null ? null : voce.getEsercizio().getId(),
                voce.getCreated(), voce.getUpdated());
    }
}
