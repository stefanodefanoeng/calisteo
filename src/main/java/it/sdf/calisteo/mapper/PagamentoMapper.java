package it.sdf.calisteo.mapper;

import it.sdf.calisteo.dto.request.PagamentoRequestDto;
import it.sdf.calisteo.dto.response.PagamentoResponseDto;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.Pagamento;
import it.sdf.calisteo.entity.TariffaAbbonamento;

/** Mapper statico per convertire pagamenti tra entity e DTO. */
public final class PagamentoMapper {

    private PagamentoMapper() {
    }

    public static Pagamento toEntity(PagamentoRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new Pagamento(dto.getImporto(), dto.getPrezzoTariffa(), dto.getDataPagamento(),
                dto.getMetodoPagamento(), dto.getNote(), referenceAbbonamento(dto.getAbbonamentoId()),
                referenceTariffa(dto.getTariffaAbbonamentoId()));
    }

    public static PagamentoResponseDto toResponseDto(Pagamento entity) {
        if (entity == null) {
            return null;
        }
        return new PagamentoResponseDto(entity.getId(), entity.getImporto(), entity.getPrezzoTariffa(),
                entity.getDataPagamento(), entity.getMetodoPagamento(), entity.getNote(),
                entity.getAbbonamento() == null ? null : entity.getAbbonamento().getId(),
                entity.getTariffaAbbonamento() == null ? null : entity.getTariffaAbbonamento().getId(),
                entity.getCreated(), entity.getUpdated());
    }

    private static Abbonamento referenceAbbonamento(Long id) {
        if (id == null) {
            return null;
        }
        Abbonamento abbonamento = new Abbonamento();
        abbonamento.setId(id);
        return abbonamento;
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
