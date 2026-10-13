package it.sdf.calisteo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta una singola occorrenza di un corso; ad esempio, la lezione di
 * yoga prevista per il 12 maggio alle 18:00.
 */
@Entity
@Table(name = "lezioni")
public class Lezione extends BaseEntity {

    @Column(nullable = false)
    private LocalDate dataLezione;

    @Column(nullable = false)
    private LocalTime oraInizio;

    @Column(nullable = false)
    private LocalTime oraFine;

    @Column(nullable = false)
    private Integer maxPartecipanti;

    @Column(nullable = false)
    private Boolean annullata;

    @ManyToOne(optional = false)
    @JoinColumn(name = "corso_id", nullable = false)
    private Corso corso;

    @ManyToOne
    @JoinColumn(name = "istruttore_id")
    private Utente istruttore;

    @Version
    private long versione;

    @OneToMany(mappedBy = "lezione")
    private List<PrenotazioneLezione> prenotazioni = new ArrayList<>();

    public Lezione() {
    }

    public Lezione(LocalDate dataLezione, LocalTime oraInizio, LocalTime oraFine,
            Integer maxPartecipanti, Boolean annullata, Corso corso) {
        this.dataLezione = dataLezione;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.maxPartecipanti = maxPartecipanti;
        this.annullata = annullata;
        this.corso = corso;
        this.istruttore = corso == null ? null : corso.getIstruttore();
    }

    public LocalDate getDataLezione() {
        return dataLezione;
    }

    public void setDataLezione(LocalDate dataLezione) {
        this.dataLezione = dataLezione;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    public Integer getMaxPartecipanti() {
        return maxPartecipanti;
    }

    public void setMaxPartecipanti(Integer maxPartecipanti) {
        this.maxPartecipanti = maxPartecipanti;
    }

    public Boolean getAnnullata() {
        return annullata;
    }

    public void setAnnullata(Boolean annullata) {
        this.annullata = annullata;
    }

    public Corso getCorso() {
        return corso;
    }

    public void setCorso(Corso corso) {
        this.corso = corso;
    }

    public List<PrenotazioneLezione> getPrenotazioni() {
        return prenotazioni;
    }

    public Utente getIstruttore() {
        return istruttore;
    }

    public void setIstruttore(Utente istruttore) {
        this.istruttore = istruttore;
    }

    public void setPrenotazioni(List<PrenotazioneLezione> prenotazioni) {
        this.prenotazioni = prenotazioni;
    }
}
