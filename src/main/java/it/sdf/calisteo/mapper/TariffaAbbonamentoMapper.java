package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.TariffaAbbonamentoRequestDto;
import it.sdf.calisteo.dto.response.TariffaAbbonamentoResponseDto;
import it.sdf.calisteo.entity.TariffaAbbonamento;

/** Mapper statico per convertire tariffe di abbonamento tra entity e DTO. */
public final class TariffaAbbonamentoMapper {

    private TariffaAbbonamentoMapper() {
    }

    public static TariffaAbbonamento toEntity(TariffaAbbonamentoRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new TariffaAbbonamento(dto.getNome(), dto.getPrezzo(), dto.getDurataMesi(),
                dto.getAttiva(), dto.getDescrizione());
    }

    public static TariffaAbbonamentoResponseDto toResponseDto(TariffaAbbonamento entity) {
        if (entity == null) {
            return null;
        }
        return new TariffaAbbonamentoResponseDto(entity.getId(), entity.getNome(), entity.getPrezzo(),
                entity.getDurataMesi(), entity.getAttiva(), entity.getDescrizione(),
                entity.getCreated(), entity.getUpdated());
    }
}
