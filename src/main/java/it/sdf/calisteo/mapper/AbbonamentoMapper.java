package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.AbbonamentoRequestDto;
import it.sdf.calisteo.dto.response.AbbonamentoResponseDto;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.entity.Utente;

/** Mapper statico per convertire abbonamenti tra entity e DTO. */
public final class AbbonamentoMapper {

    private AbbonamentoMapper() {
    }

    public static Abbonamento toEntity(AbbonamentoRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new Abbonamento(dto.getDataInizio(), dto.getDataFine(), dto.getStato(),
                dto.getImportoTotalePagato(), dto.getImportoResiduo(),
                referenceUtente(dto.getUtenteId()), referenceTariffa(dto.getTariffaAbbonamentoId()));
    }

    public static AbbonamentoResponseDto toResponseDto(Abbonamento entity) {
        if (entity == null) {
            return null;
        }
        return new AbbonamentoResponseDto(entity.getId(), entity.getDataInizio(), entity.getDataFine(),
                entity.getStato(), entity.getImportoTotalePagato(), entity.getImportoResiduo(),
                entity.getUtente() == null ? null : entity.getUtente().getId(),
                entity.getTariffaAbbonamento() == null ? null : entity.getTariffaAbbonamento().getId(),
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

    private static TariffaAbbonamento referenceTariffa(Long id) {
        if (id == null) {
            return null;
        }
        TariffaAbbonamento tariffa = new TariffaAbbonamento();
        tariffa.setId(id);
        return tariffa;
    }
}
