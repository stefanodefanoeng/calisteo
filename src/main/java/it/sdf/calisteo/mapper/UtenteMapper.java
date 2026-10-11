package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.UtenteRequestDto;
import it.sdf.calisteo.dto.response.UtenteResponseDto;
import it.sdf.calisteo.entity.Utente;

/** Mapper statico per convertire utenti tra entity e DTO. */
public final class UtenteMapper {

    private UtenteMapper() {
    }

    public static Utente toEntity(UtenteRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new Utente(dto.getNome(), dto.getCognome(), dto.getEmail(), dto.getPassword(),
                dto.getRuolo(), dto.getStato(), dto.getDataRegistrazione());
    }

    public static UtenteResponseDto toResponseDto(Utente entity) {
        if (entity == null) {
            return null;
        }
        return new UtenteResponseDto(entity.getId(), entity.getNome(), entity.getCognome(),
                entity.getEmail(), entity.getRuolo(), entity.getStato(), entity.getDataRegistrazione(),
                entity.getCreated(), entity.getUpdated());
    }
}
