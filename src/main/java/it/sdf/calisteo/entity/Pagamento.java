package it.sdf.calisteo.entity;

import it.sdf.calisteo.entity.enums.MetodoPagamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Registra un versamento e il prezzo della tariffa al momento dell'acquisto; ad
 * esempio, conserva una rata di un abbonamento trimestrale.
 */
@Entity
@Table(name = "pagamenti")
public class Pagamento extends BaseEntity {

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prezzoTariffa;

    @Column(nullable = false)
    private LocalDate dataPagamento;

    @Column(name = "ora_pagamento", nullable = false)
    private LocalTime oraPagamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetodoPagamento metodoPagamento;

    @Column(length = 2000)
    private String note;

    @ManyToOne(optional = false)
    @JoinColumn(name = "abbonamento_id", nullable = false)
    private Abbonamento abbonamento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tariffa_abbonamento_id", nullable = false)
    private TariffaAbbonamento tariffaAbbonamento;

    public Pagamento() {
    }

    public Pagamento(BigDecimal importo, BigDecimal prezzoTariffa, LocalDate dataPagamento, LocalTime oraPagamento,
            MetodoPagamento metodoPagamento, String note, Abbonamento abbonamento,
            TariffaAbbonamento tariffaAbbonamento) {
        this.importo = importo;
        this.prezzoTariffa = prezzoTariffa;
        this.dataPagamento = dataPagamento;
        this.oraPagamento = oraPagamento;
        this.metodoPagamento = metodoPagamento;
        this.note = note;
        this.abbonamento = abbonamento;
        this.tariffaAbbonamento = tariffaAbbonamento;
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

    public Abbonamento getAbbonamento() {
        return abbonamento;
    }

    public void setAbbonamento(Abbonamento abbonamento) {
        this.abbonamento = abbonamento;
    }

    public TariffaAbbonamento getTariffaAbbonamento() {
        return tariffaAbbonamento;
    }

    public void setTariffaAbbonamento(TariffaAbbonamento tariffaAbbonamento) {
        this.tariffaAbbonamento = tariffaAbbonamento;
    }
}
