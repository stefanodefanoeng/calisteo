package it.sdf.calisteo.entity;

import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta l'abbonamento acquistato da un cliente; ad esempio, conserva
 * date, tariffa applicata e pagamenti rateali.
 */
@Entity
@Table(name = "abbonamenti")
public class Abbonamento extends BaseEntity {

    @Column(nullable = false)
    private LocalDate dataInizio;

    @Column(nullable = false)
    private LocalDate dataFine;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatoAbbonamento stato;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importoTotalePagato;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal importoResiduo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "utente_id", nullable = false)
    private Utente utente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tariffa_abbonamento_id", nullable = false)
    private TariffaAbbonamento tariffaAbbonamento;

    @OneToMany(mappedBy = "abbonamento")
    private List<Pagamento> pagamenti = new ArrayList<>();

    public Abbonamento() {
    }

    public Abbonamento(LocalDate dataInizio, LocalDate dataFine, StatoAbbonamento stato,
            BigDecimal importoTotalePagato, BigDecimal importoResiduo,
            Utente utente, TariffaAbbonamento tariffaAbbonamento) {
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.stato = stato;
        this.importoTotalePagato = importoTotalePagato;
        this.importoResiduo = importoResiduo;
        this.utente = utente;
        this.tariffaAbbonamento = tariffaAbbonamento;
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

    public Utente getUtente() {
        return utente;
    }

    public void setUtente(Utente utente) {
        this.utente = utente;
    }

    public TariffaAbbonamento getTariffaAbbonamento() {
        return tariffaAbbonamento;
    }

    public void setTariffaAbbonamento(TariffaAbbonamento tariffaAbbonamento) {
        this.tariffaAbbonamento = tariffaAbbonamento;
    }

    public List<Pagamento> getPagamenti() {
        return pagamenti;
    }

    public void setPagamenti(List<Pagamento> pagamenti) {
        this.pagamenti = pagamenti;
    }
}
