package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.MetodoPagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Dati richiesti per registrare un pagamento e i relativi riferimenti. */
@Schema(name = "PagamentoRequest", description = "Dati in ingresso per registrare un versamento associato a un abbonamento.")
public class PagamentoRequestDto {

    @NotNull
    @Positive
    private BigDecimal importo;
    @Positive
    private BigDecimal prezzoTariffa;
    @NotNull
    @PastOrPresent
    private LocalDate dataPagamento;
    @NotNull
    private LocalTime oraPagamento;
    @NotNull
    private MetodoPagamento metodoPagamento;
    @Size(max = 2000)
    private String note;
    @NotNull
    @Positive
    private Long abbonamentoId;
    @NotNull
    @Positive
    private Long tariffaAbbonamentoId;

    public PagamentoRequestDto() {
    }

    public PagamentoRequestDto(BigDecimal importo, BigDecimal prezzoTariffa, LocalDate dataPagamento, LocalTime oraPagamento,
            MetodoPagamento metodoPagamento, String note, Long abbonamentoId, Long tariffaAbbonamentoId) {
        this.importo = importo;
        this.prezzoTariffa = prezzoTariffa;
        this.dataPagamento = dataPagamento;
        this.oraPagamento = oraPagamento;
        this.metodoPagamento = metodoPagamento;
        this.note = note;
        this.abbonamentoId = abbonamentoId;
        this.tariffaAbbonamentoId = tariffaAbbonamentoId;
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
}
