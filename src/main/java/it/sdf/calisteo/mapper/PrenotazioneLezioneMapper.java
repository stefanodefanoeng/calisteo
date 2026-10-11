package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.PrenotazioneLezioneRequestDto;
import it.sdf.calisteo.dto.response.PrenotazioneLezioneResponseDto;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.Utente;

/**
 * Mapper statico per convertire prenotazioni delle lezioni tra entity e DTO.
 */
public final class PrenotazioneLezioneMapper {

    private PrenotazioneLezioneMapper() {
    }

    public static PrenotazioneLezione toEntity(PrenotazioneLezioneRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new PrenotazioneLezione(dto.getDataPrenotazione(), dto.getStato(),
                referenceUtente(dto.getUtenteId()), referenceLezione(dto.getLezioneId()));
    }

    public static PrenotazioneLezioneResponseDto toResponseDto(PrenotazioneLezione entity) {
        if (entity == null) {
            return null;
        }
        return new PrenotazioneLezioneResponseDto(entity.getId(), entity.getDataPrenotazione(), entity.getStato(),
                entity.getUtente() == null ? null : entity.getUtente().getId(),
                entity.getLezione() == null ? null : entity.getLezione().getId(),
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

    private static Lezione referenceLezione(Long id) {
        if (id == null) {
            return null;
        }
        Lezione lezione = new Lezione();
        lezione.setId(id);
        return lezione;
    }
}
