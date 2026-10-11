package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.PrenotazioneLezioneRequestDto;
import it.sdf.calisteo.dto.response.PrenotazioneLezioneResponseDto;
import java.util.List;

public interface PrenotazioneLezioneService {
    PrenotazioneLezioneResponseDto create(PrenotazioneLezioneRequestDto request);

    PrenotazioneLezioneResponseDto update(Long id, PrenotazioneLezioneRequestDto request);

    void delete(Long id);

    PrenotazioneLezioneResponseDto getById(Long id);

    List<PrenotazioneLezioneResponseDto> getAll();
}
