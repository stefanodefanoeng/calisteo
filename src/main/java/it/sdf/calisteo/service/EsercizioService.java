package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.EsercizioRequestDto;
import it.sdf.calisteo.dto.EsercizioResponseDto;
import it.sdf.calisteo.entity.Esercizio;
import it.sdf.calisteo.repository.EsercizioRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EsercizioService {

    private final EsercizioRepository esercizioRepository;

    public EsercizioService(EsercizioRepository esercizioRepository) {
        this.esercizioRepository = esercizioRepository;
    }

    @Transactional
    public EsercizioResponseDto create(EsercizioRequestDto request) {
        return toResponseDto(esercizioRepository.save(toEntity(request)));
    }

    @Transactional
    public EsercizioResponseDto update(Long id, EsercizioRequestDto request) {
        Esercizio entity = requireEsercizio(id);
        Esercizio updated = toEntity(request);
        entity.setNome(updated.getNome());
        entity.setDescrizione(updated.getDescrizione());
        entity.setGruppoMuscolare(updated.getGruppoMuscolare());
        return toResponseDto(esercizioRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        esercizioRepository.delete(requireEsercizio(id));
    }

    @Transactional(readOnly = true)
    public EsercizioResponseDto getById(Long id) {
        return toResponseDto(requireEsercizio(id));
    }

    @Transactional(readOnly = true)
    public List<EsercizioResponseDto> getAll() {
        return esercizioRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private Esercizio requireEsercizio(Long id) {
        return esercizioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Esercizio non trovato: " + id));
    }

    private Esercizio toEntity(EsercizioRequestDto request) {
        return new Esercizio(request.getNome(), request.getDescrizione(), request.getGruppoMuscolare());
    }

    private EsercizioResponseDto toResponseDto(Esercizio esercizio) {
        return new EsercizioResponseDto(esercizio.getId(), esercizio.getNome(), esercizio.getDescrizione(),
                esercizio.getGruppoMuscolare(), esercizio.getCreated(), esercizio.getUpdated());
    }
}
