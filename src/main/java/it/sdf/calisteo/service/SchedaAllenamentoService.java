package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.SchedaAllenamentoRequestDto;
import it.sdf.calisteo.dto.response.SchedaAllenamentoResponseDto;
import java.util.List;

public interface SchedaAllenamentoService {
    SchedaAllenamentoResponseDto create(SchedaAllenamentoRequestDto request);

    SchedaAllenamentoResponseDto update(Long id, SchedaAllenamentoRequestDto request);

    void delete(Long id);

    SchedaAllenamentoResponseDto getById(Long id);

    List<SchedaAllenamentoResponseDto> getAll();
}
