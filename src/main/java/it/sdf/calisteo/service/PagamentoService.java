package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.PagamentoRequestDto;
import it.sdf.calisteo.dto.response.PagamentoResponseDto;
import java.util.List;

public interface PagamentoService {
    PagamentoResponseDto create(PagamentoRequestDto request);

    PagamentoResponseDto update(Long id, PagamentoRequestDto request);

    void delete(Long id);

    PagamentoResponseDto getById(Long id);

    List<PagamentoResponseDto> getAll();
}
