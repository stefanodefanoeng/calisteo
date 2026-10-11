package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.LezioneRequestDto;
import it.sdf.calisteo.dto.response.LezioneResponseDto;
import java.util.List;

public interface LezioneService {
    LezioneResponseDto create(LezioneRequestDto request);

    LezioneResponseDto update(Long id, LezioneRequestDto request);

    void delete(Long id);

    LezioneResponseDto getById(Long id);

    List<LezioneResponseDto> getAll();
}
