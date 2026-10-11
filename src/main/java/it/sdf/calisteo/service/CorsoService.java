package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.CorsoRequestDto;
import it.sdf.calisteo.dto.response.CorsoResponseDto;
import java.util.List;

public interface CorsoService {
    CorsoResponseDto create(CorsoRequestDto request);

    CorsoResponseDto update(Long id, CorsoRequestDto request);

    void delete(Long id);

    CorsoResponseDto getById(Long id);

    List<CorsoResponseDto> getAll();
}
