package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.MetodoPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Dati restituiti dall'API per un pagamento registrato. */
@Schema(name = "PagamentoResponse", description = "Dati del versamento registrato e riferimenti all'abbonamento e alla tariffa.")
public class PagamentoResponseDto {

    private Long id;
    private BigDecimal importo;
    private BigDecimal prezzoTariffa;
    private LocalDate dataPagamento;
    private LocalTime oraPagamento;
    private MetodoPagamento metodoPagamento;
    private String note;
    private Long abbonamentoId;
    private Long tariffaAbbonamentoId;
    private LocalDateTime createdAt;
    private Long createdBy;
    private LocalDateTime updatedAt;
    private Long updatedBy;

    public PagamentoResponseDto() {
    }

    public PagamentoResponseDto(Long id, BigDecimal importo, BigDecimal prezzoTariffa, LocalDate dataPagamento,
            LocalTime oraPagamento,
            MetodoPagamento metodoPagamento, String note, Long abbonamentoId, Long tariffaAbbonamentoId,
            LocalDateTime createdAt, Long createdBy, LocalDateTime updatedAt, Long updatedBy) {
        this.id = id;
        this.importo = importo;
        this.prezzoTariffa = prezzoTariffa;
        this.dataPagamento = dataPagamento;
        this.oraPagamento = oraPagamento;
        this.metodoPagamento = metodoPagamento;
        this.note = note;
        this.abbonamentoId = abbonamentoId;
        this.tariffaAbbonamentoId = tariffaAbbonamentoId;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getImporto() {
        return importo;
    }

    public void setImporto(BigDecimal importo) {
        this.importo = importo;
    }

    public BigDecimal getPrezzoTariffa() {
        return prezzoTariffa;
    }

    public void setPrezzoTariffa(BigDecimal prezzoTariffa) {
        this.prezzoTariffa = prezzoTariffa;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public LocalTime getOraPagamento() {
        return oraPagamento;
    }

    public void setOraPagamento(LocalTime oraPagamento) {
        this.oraPagamento = oraPagamento;
    }

    public MetodoPagamento getMetodoPagamento() {
        return metodoPagamento;
    }

    public void setMetodoPagamento(MetodoPagamento metodoPagamento) {
        this.metodoPagamento = metodoPagamento;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Long getAbbonamentoId() {
        return abbonamentoId;
    }

    public void setAbbonamentoId(Long abbonamentoId) {
        this.abbonamentoId = abbonamentoId;
    }

    public Long getTariffaAbbonamentoId() {
        return tariffaAbbonamentoId;
    }

    public void setTariffaAbbonamentoId(Long tariffaAbbonamentoId) {
        this.tariffaAbbonamentoId = tariffaAbbonamentoId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}
