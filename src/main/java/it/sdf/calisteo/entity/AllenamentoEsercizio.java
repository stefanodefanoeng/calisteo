package it.sdf.calisteo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Rappresenta un esercizio con prescrizioni e posizione in una scheda; ad
 * esempio, lo squat al secondo posto per 4 serie da 8 ripetizioni.
 */
@Entity
@Table(name = "allenamento_esercizi")
public class AllenamentoEsercizio extends BaseEntity {

    @Column(nullable = false)
    private Integer ordine;

    @Column(nullable = false)
    private Integer serie;

    @Column(nullable = false)
    private Integer ripetizioni;

    @Column(nullable = false)
    private Integer recuperoSecondi;

    @Column(length = 2000)
    private String note;

    @ManyToOne(optional = false)
    @JoinColumn(name = "scheda_allenamento_id", nullable = false)
    private SchedaAllenamento schedaAllenamento;

    @ManyToOne(optional = false)
    @JoinColumn(name = "esercizio_id", nullable = false)
    private Esercizio esercizio;

    public AllenamentoEsercizio() {
    }

    public AllenamentoEsercizio(Integer ordine, Integer serie, Integer ripetizioni,
            Integer recuperoSecondi, String note,
            SchedaAllenamento schedaAllenamento, Esercizio esercizio) {
        this.ordine = ordine;
        this.serie = serie;
        this.ripetizioni = ripetizioni;
        this.recuperoSecondi = recuperoSecondi;
        this.note = note;
        this.schedaAllenamento = schedaAllenamento;
        this.esercizio = esercizio;
    }

    public Integer getOrdine() {
        return ordine;
    }

    public void setOrdine(Integer ordine) {
        this.ordine = ordine;
    }

    public Integer getSerie() {
        return serie;
    }

    public void setSerie(Integer serie) {
        this.serie = serie;
    }

    public Integer getRipetizioni() {
        return ripetizioni;
    }

    public void setRipetizioni(Integer ripetizioni) {
        this.ripetizioni = ripetizioni;
    }

    public Integer getRecuperoSecondi() {
        return recuperoSecondi;
    }

    public void setRecuperoSecondi(Integer recuperoSecondi) {
        this.recuperoSecondi = recuperoSecondi;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public SchedaAllenamento getSchedaAllenamento() {
        return schedaAllenamento;
    }

    public void setSchedaAllenamento(SchedaAllenamento schedaAllenamento) {
        this.schedaAllenamento = schedaAllenamento;
    }

    public Esercizio getEsercizio() {
        return esercizio;
    }

    public void setEsercizio(Esercizio esercizio) {
        this.esercizio = esercizio;
    }
}
