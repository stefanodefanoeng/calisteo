package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.UtenteRequestDto;
import it.sdf.calisteo.dto.response.UtenteResponseDto;
import java.util.List;

public interface UtenteService {
    UtenteResponseDto create(UtenteRequestDto request);

    UtenteResponseDto update(Long id, UtenteRequestDto request);

    void delete(Long id);

    UtenteResponseDto getById(Long id);

    List<UtenteResponseDto> getAll();
}
