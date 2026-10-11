package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.EsercizioRequestDto;
import it.sdf.calisteo.dto.response.EsercizioResponseDto;
import it.sdf.calisteo.entity.Esercizio;

/** Mapper statico per convertire esercizi tra entity e DTO. */
public final class EsercizioMapper {

    private EsercizioMapper() {
    }

    public static Esercizio toEntity(EsercizioRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new Esercizio(dto.getNome(), dto.getDescrizione(), dto.getGruppoMuscolare());
    }

    public static EsercizioResponseDto toResponseDto(Esercizio entity) {
        if (entity == null) {
            return null;
        }
        return new EsercizioResponseDto(entity.getId(), entity.getNome(), entity.getDescrizione(),
                entity.getGruppoMuscolare(), entity.getCreated(), entity.getUpdated());
    }
}
