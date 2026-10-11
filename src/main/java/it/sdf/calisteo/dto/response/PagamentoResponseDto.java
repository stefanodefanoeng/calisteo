package it.sdf.calisteo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.MetodoPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dati restituiti dall'API per un pagamento registrato. */
@Schema(name = "PagamentoResponse", description = "Dati del versamento registrato e riferimenti all'abbonamento e alla tariffa.")
public class PagamentoResponseDto {

    private Long id;
    private BigDecimal importo;
    private BigDecimal prezzoTariffa;
    private LocalDate dataPagamento;
    private MetodoPagamento metodoPagamento;
    private String note;
    private Long abbonamentoId;
    private Long tariffaAbbonamentoId;
    private LocalDateTime created;
    private LocalDateTime updated;

    public PagamentoResponseDto() {
    }

    public PagamentoResponseDto(Long id, BigDecimal importo, BigDecimal prezzoTariffa, LocalDate dataPagamento,
            MetodoPagamento metodoPagamento, String note, Long abbonamentoId, Long tariffaAbbonamentoId,
            LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.importo = importo;
        this.prezzoTariffa = prezzoTariffa;
        this.dataPagamento = dataPagamento;
        this.metodoPagamento = metodoPagamento;
        this.note = note;
        this.abbonamentoId = abbonamentoId;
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
