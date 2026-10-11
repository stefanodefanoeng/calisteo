package it.sdf.calisteo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Dati richiesti per registrare un abbonamento e i riferimenti associati. */
@Schema(name = "AbbonamentoRequest", description = "Dati in ingresso per assegnare un abbonamento a un cliente e a una tariffa.")
public class AbbonamentoRequestDto {

    @NotNull
    private LocalDate dataInizio;

    @NotNull
    private LocalDate dataFine;

    @NotNull
    private StatoAbbonamento stato;

    private BigDecimal importoTotalePagato;
    private BigDecimal importoResiduo;

    @NotNull
    @Positive
    private Long utenteId;

    @NotNull
    @Positive
    private Long tariffaAbbonamentoId;

    public AbbonamentoRequestDto() {
    }

    public AbbonamentoRequestDto(LocalDate dataInizio, LocalDate dataFine, StatoAbbonamento stato,
            BigDecimal importoTotalePagato, BigDecimal importoResiduo, Long utenteId, Long tariffaAbbonamentoId) {
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.stato = stato;
        this.importoTotalePagato = importoTotalePagato;
        this.importoResiduo = importoResiduo;
        this.utenteId = utenteId;
        this.tariffaAbbonamentoId = tariffaAbbonamentoId;
    }

    public LocalDate getDataInizio() {
        return dataInizio;
    }

    public void setDataInizio(LocalDate dataInizio) {
        this.dataInizio = dataInizio;
    }

    public LocalDate getDataFine() {
        return dataFine;
    }

    public void setDataFine(LocalDate dataFine) {
        this.dataFine = dataFine;
    }

    public StatoAbbonamento getStato() {
        return stato;
    }

    public void setStato(StatoAbbonamento stato) {
        this.stato = stato;
    }

    public BigDecimal getImportoTotalePagato() {
        return importoTotalePagato;
    }

    public void setImportoTotalePagato(BigDecimal importoTotalePagato) {
        this.importoTotalePagato = importoTotalePagato;
    }

    public BigDecimal getImportoResiduo() {
        return importoResiduo;
    }

    public void setImportoResiduo(BigDecimal importoResiduo) {
        this.importoResiduo = importoResiduo;
    }

    public Long getUtenteId() {
        return utenteId;
    }

    public void setUtenteId(Long utenteId) {
        this.utenteId = utenteId;
    }

    public Long getTariffaAbbonamentoId() {
        return tariffaAbbonamentoId;
    }

    public void setTariffaAbbonamentoId(Long tariffaAbbonamentoId) {
        this.tariffaAbbonamentoId = tariffaAbbonamentoId;
    }
}
