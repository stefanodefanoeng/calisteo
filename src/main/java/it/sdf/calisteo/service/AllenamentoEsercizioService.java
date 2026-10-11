package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.AllenamentoEsercizioRequestDto;
import it.sdf.calisteo.dto.response.AllenamentoEsercizioResponseDto;
import java.util.List;

public interface AllenamentoEsercizioService {
    AllenamentoEsercizioResponseDto create(AllenamentoEsercizioRequestDto request);

    AllenamentoEsercizioResponseDto update(Long id, AllenamentoEsercizioRequestDto request);

    void delete(Long id);

    AllenamentoEsercizioResponseDto getById(Long id);

    List<AllenamentoEsercizioResponseDto> getAll();
}
