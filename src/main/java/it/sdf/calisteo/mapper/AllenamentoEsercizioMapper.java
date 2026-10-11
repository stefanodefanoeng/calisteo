package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.AllenamentoEsercizioRequestDto;
import it.sdf.calisteo.dto.response.AllenamentoEsercizioResponseDto;
import it.sdf.calisteo.entity.AllenamentoEsercizio;
import it.sdf.calisteo.entity.Esercizio;
import it.sdf.calisteo.entity.SchedaAllenamento;

/** Mapper statico per convertire esercizi di una scheda tra entity e DTO. */
public final class AllenamentoEsercizioMapper {

    private AllenamentoEsercizioMapper() {
    }

    public static AllenamentoEsercizio toEntity(AllenamentoEsercizioRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new AllenamentoEsercizio(dto.getOrdine(), dto.getSerie(), dto.getRipetizioni(),
                dto.getRecuperoSecondi(), dto.getNote(),
                referenceScheda(dto.getSchedaAllenamentoId()), referenceEsercizio(dto.getEsercizioId()));
    }

    public static AllenamentoEsercizioResponseDto toResponseDto(AllenamentoEsercizio entity) {
        if (entity == null) {
            return null;
        }
        return new AllenamentoEsercizioResponseDto(entity.getId(), entity.getOrdine(), entity.getSerie(),
                entity.getRipetizioni(), entity.getRecuperoSecondi(), entity.getNote(),
                entity.getSchedaAllenamento() == null ? null : entity.getSchedaAllenamento().getId(),
                entity.getEsercizio() == null ? null : entity.getEsercizio().getId(),
                entity.getCreated(), entity.getUpdated());
    }

    private static SchedaAllenamento referenceScheda(Long id) {
        if (id == null) {
            return null;
        }
        SchedaAllenamento scheda = new SchedaAllenamento();
        scheda.setId(id);
        return scheda;
    }

    private static Esercizio referenceEsercizio(Long id) {
        if (id == null) {
            return null;
        }
        Esercizio esercizio = new Esercizio();
        esercizio.setId(id);
        return esercizio;
    }
}
