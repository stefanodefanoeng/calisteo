package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.AbbonamentoRequestDto;
import it.sdf.calisteo.dto.response.AbbonamentoResponseDto;
import java.util.List;

public interface AbbonamentoService {
    AbbonamentoResponseDto create(AbbonamentoRequestDto request);

    AbbonamentoResponseDto update(Long id, AbbonamentoRequestDto request);

    void delete(Long id);

    AbbonamentoResponseDto getById(Long id);

    List<AbbonamentoResponseDto> getAll();
}
