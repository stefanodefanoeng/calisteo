package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.SchedaAllenamentoRequestDto;
import it.sdf.calisteo.dto.response.SchedaAllenamentoResponseDto;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.entity.Utente;

/** Mapper statico per convertire schede di allenamento tra entity e DTO. */
public final class SchedaAllenamentoMapper {

    private SchedaAllenamentoMapper() {
    }

    public static SchedaAllenamento toEntity(SchedaAllenamentoRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new SchedaAllenamento(dto.getTitolo(), dto.getDescrizione(), dto.getDataCreazione(),
                dto.getAttiva(), referenceUtente(dto.getUtenteId()));
    }

    public static SchedaAllenamentoResponseDto toResponseDto(SchedaAllenamento entity) {
        if (entity == null) {
            return null;
        }
        return new SchedaAllenamentoResponseDto(entity.getId(), entity.getTitolo(), entity.getDescrizione(),
                entity.getDataCreazione(), entity.getAttiva(),
                entity.getUtente() == null ? null : entity.getUtente().getId(),
                entity.getCreated(), entity.getUpdated());
    }

    private static Utente referenceUtente(Long id) {
        if (id == null) {
            return null;
        }
        Utente utente = new Utente();
        utente.setId(id);
        return utente;
    }
}
