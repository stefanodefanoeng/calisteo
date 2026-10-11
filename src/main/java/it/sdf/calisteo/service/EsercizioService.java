package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.EsercizioRequestDto;
import it.sdf.calisteo.dto.response.EsercizioResponseDto;
import java.util.List;

public interface EsercizioService {
    EsercizioResponseDto create(EsercizioRequestDto request);

    EsercizioResponseDto update(Long id, EsercizioRequestDto request);

    void delete(Long id);

    EsercizioResponseDto getById(Long id);

    List<EsercizioResponseDto> getAll();
}
