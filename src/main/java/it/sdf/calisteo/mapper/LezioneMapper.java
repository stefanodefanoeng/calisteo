package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.LezioneRequestDto;
import it.sdf.calisteo.dto.response.LezioneResponseDto;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Lezione;

/** Mapper statico per convertire lezioni tra entity e DTO. */
public final class LezioneMapper {

    private LezioneMapper() {
    }

    public static Lezione toEntity(LezioneRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new Lezione(dto.getDataLezione(), dto.getOraInizio(), dto.getOraFine(),
                dto.getMaxPartecipanti(), dto.getAnnullata(), referenceCorso(dto.getCorsoId()));
    }

    public static LezioneResponseDto toResponseDto(Lezione entity) {
        if (entity == null) {
            return null;
        }
        return new LezioneResponseDto(entity.getId(), entity.getDataLezione(), entity.getOraInizio(),
                entity.getOraFine(), entity.getMaxPartecipanti(), entity.getAnnullata(),
                entity.getCorso() == null ? null : entity.getCorso().getId(),
                entity.getCreated(), entity.getUpdated());
    }

    private static Corso referenceCorso(Long id) {
        if (id == null) {
            return null;
        }
        Corso corso = new Corso();
        corso.setId(id);
        return corso;
    }
}
