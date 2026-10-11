package it.sdf.calisteo.service.impl;

import it.sdf.calisteo.dto.request.AllenamentoEsercizioRequestDto;
import it.sdf.calisteo.dto.response.AllenamentoEsercizioResponseDto;
import it.sdf.calisteo.entity.AllenamentoEsercizio;
import it.sdf.calisteo.mapper.AllenamentoEsercizioMapper;
import it.sdf.calisteo.repository.AllenamentoEsercizioRepository;
import it.sdf.calisteo.service.AllenamentoEsercizioService;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AllenamentoEsercizioServiceImpl implements AllenamentoEsercizioService {

    private final AllenamentoEsercizioRepository allenamentoEsercizioRepository;

    public AllenamentoEsercizioServiceImpl(AllenamentoEsercizioRepository allenamentoEsercizioRepository) {
        this.allenamentoEsercizioRepository = allenamentoEsercizioRepository;
    }

    @Override
    @Transactional
    public AllenamentoEsercizioResponseDto create(AllenamentoEsercizioRequestDto request) {
        validateRequest(request);
        return AllenamentoEsercizioMapper.toResponseDto(
                allenamentoEsercizioRepository.save(AllenamentoEsercizioMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public AllenamentoEsercizioResponseDto update(Long id, AllenamentoEsercizioRequestDto request) {
        AllenamentoEsercizio entity = requireAllenamentoEsercizio(id);
        validateRequest(request);
        AllenamentoEsercizio updated = AllenamentoEsercizioMapper.toEntity(request);
        entity.setOrdine(updated.getOrdine());
        entity.setSerie(updated.getSerie());
        entity.setRipetizioni(updated.getRipetizioni());
        entity.setRecuperoSecondi(updated.getRecuperoSecondi());
        entity.setNote(updated.getNote());
        entity.setSchedaAllenamento(updated.getSchedaAllenamento());
        entity.setEsercizio(updated.getEsercizio());
        return AllenamentoEsercizioMapper.toResponseDto(allenamentoEsercizioRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        allenamentoEsercizioRepository.delete(requireAllenamentoEsercizio(id));
    }

    @Override
    @Transactional(readOnly = true)
    public AllenamentoEsercizioResponseDto getById(Long id) {
        return AllenamentoEsercizioMapper.toResponseDto(requireAllenamentoEsercizio(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AllenamentoEsercizioResponseDto> getAll() {
        return allenamentoEsercizioRepository.findAll().stream()
                .map(AllenamentoEsercizioMapper::toResponseDto).toList();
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
}
