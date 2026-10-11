package it.sdf.calisteo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Dati restituiti dall'API per un abbonamento, inclusi i riferimenti tramite
 * identificativo.
 */
@Schema(name = "AbbonamentoResponse", description = "Dati dell'abbonamento, stato amministrativo, importi e identificativi associati.")
public class AbbonamentoResponseDto {

    private Long id;
    private LocalDate dataInizio;
    private LocalDate dataFine;
    private StatoAbbonamento stato;
    private BigDecimal importoTotalePagato;
    private BigDecimal importoResiduo;
    private Long utenteId;
    private Long tariffaAbbonamentoId;
    private LocalDateTime created;
    private LocalDateTime updated;

    public AbbonamentoResponseDto() {
    }

    public AbbonamentoResponseDto(Long id, LocalDate dataInizio, LocalDate dataFine, StatoAbbonamento stato,
            BigDecimal importoTotalePagato, BigDecimal importoResiduo, Long utenteId,
            Long tariffaAbbonamentoId, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.stato = stato;
        this.importoTotalePagato = importoTotalePagato;
        this.importoResiduo = importoResiduo;
        this.utenteId = utenteId;
        this.tariffaAbbonamentoId = tariffaAbbonamentoId;
        this.created = created;
        this.updated = updated;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    public LocalDateTime getUpdated() {
        return updated;
    }

    public void setUpdated(LocalDateTime updated) {
        this.updated = updated;
    }
}
