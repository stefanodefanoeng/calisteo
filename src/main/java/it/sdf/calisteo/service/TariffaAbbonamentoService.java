package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.request.TariffaAbbonamentoRequestDto;
import it.sdf.calisteo.dto.response.TariffaAbbonamentoResponseDto;
import java.util.List;

public interface TariffaAbbonamentoService {
    TariffaAbbonamentoResponseDto create(TariffaAbbonamentoRequestDto request);

    TariffaAbbonamentoResponseDto update(Long id, TariffaAbbonamentoRequestDto request);

    void delete(Long id);

    TariffaAbbonamentoResponseDto getById(Long id);

    List<TariffaAbbonamentoResponseDto> getAll();
}
