package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.CorsoRequestDto;
import it.sdf.calisteo.dto.response.CorsoResponseDto;
import it.sdf.calisteo.entity.Corso;

/** Mapper statico per convertire corsi tra entity e DTO. */
public final class CorsoMapper {

    private CorsoMapper() {
    }

    public static Corso toEntity(CorsoRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new Corso(dto.getNome(), dto.getDescrizione(), dto.getMaxPartecipanti(),
                dto.getDataInizio(), dto.getDataFine(), dto.getOraInizio(), dto.getOraFine(),
                dto.getGiorniSettimana(), dto.getAttivo());
    }

    public static CorsoResponseDto toResponseDto(Corso entity) {
        if (entity == null) {
            return null;
        }
        return new CorsoResponseDto(entity.getId(), entity.getNome(), entity.getDescrizione(),
                entity.getMaxPartecipanti(), entity.getDataInizio(), entity.getDataFine(),
                entity.getOraInizio(), entity.getOraFine(), entity.getGiorniSettimana(),
                entity.getAttivo(), entity.getCreated(), entity.getUpdated());
    }
}
