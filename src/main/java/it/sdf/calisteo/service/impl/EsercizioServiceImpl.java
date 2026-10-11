package it.sdf.calisteo.service.impl;

import it.sdf.calisteo.dto.request.EsercizioRequestDto;
import it.sdf.calisteo.dto.response.EsercizioResponseDto;
import it.sdf.calisteo.entity.Esercizio;
import it.sdf.calisteo.mapper.EsercizioMapper;
import it.sdf.calisteo.repository.EsercizioRepository;
import it.sdf.calisteo.service.EsercizioService;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EsercizioServiceImpl implements EsercizioService {

    private final EsercizioRepository esercizioRepository;

    public EsercizioServiceImpl(EsercizioRepository esercizioRepository) {
        this.esercizioRepository = esercizioRepository;
    }

    @Override
    @Transactional
    public EsercizioResponseDto create(EsercizioRequestDto request) {
        return EsercizioMapper.toResponseDto(esercizioRepository.save(EsercizioMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public EsercizioResponseDto update(Long id, EsercizioRequestDto request) {
        Esercizio entity = requireEsercizio(id);
        Esercizio updated = EsercizioMapper.toEntity(request);
        entity.setNome(updated.getNome());
        entity.setDescrizione(updated.getDescrizione());
        entity.setGruppoMuscolare(updated.getGruppoMuscolare());
        return EsercizioMapper.toResponseDto(esercizioRepository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        esercizioRepository.delete(requireEsercizio(id));
    }

    @Override
    @Transactional(readOnly = true)
    public EsercizioResponseDto getById(Long id) {
        return EsercizioMapper.toResponseDto(requireEsercizio(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EsercizioResponseDto> getAll() {
        return esercizioRepository.findAll().stream().map(EsercizioMapper::toResponseDto).toList();
    }

    private Esercizio requireEsercizio(Long id) {
        return esercizioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Esercizio non trovato: " + id));
    }
}
