package it.sdf.calisteo.entity;

import it.sdf.calisteo.entity.enums.GiornoSettimana;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Rappresenta un'attività pianificata dalla palestra; ad esempio, un corso di
 * yoga può svolgersi ogni lunedì e mercoledì.
 */
@Entity
@Table(name = "corsi")
public class Corso extends BaseEntity {

    @Column(nullable = false)
    private String nome;

    @Column(length = 2000)
    private String descrizione;

    @Column(nullable = false)
    private Integer maxPartecipanti;

    @Column(nullable = false)
    private LocalDate dataInizio;

    @Column(nullable = false)
    private LocalDate dataFine;

    @Column(nullable = false)
    private LocalTime oraInizio;

    @Column(nullable = false)
    private LocalTime oraFine;

    @ElementCollection
    @CollectionTable(name = "corso_giorni_settimana", joinColumns = @JoinColumn(name = "corso_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "giorno_settimana", nullable = false)
    private Set<GiornoSettimana> giorniSettimana = new HashSet<>();

    @Column(nullable = false)
    private Boolean attivo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "istruttore_id", nullable = false)
    private Utente istruttore;

    @OneToMany(mappedBy = "corso")
    private List<Lezione> lezioni = new ArrayList<>();

    public Corso() {
    }

    public Corso(String nome, String descrizione, Integer maxPartecipanti, LocalDate dataInizio,
            LocalDate dataFine, LocalTime oraInizio, LocalTime oraFine,
            Set<GiornoSettimana> giorniSettimana, Boolean attivo) {
        this.nome = nome;
        this.descrizione = descrizione;
        this.maxPartecipanti = maxPartecipanti;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.giorniSettimana = giorniSettimana == null ? new HashSet<>() : new HashSet<>(giorniSettimana);
        this.attivo = attivo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public Integer getMaxPartecipanti() {
        return maxPartecipanti;
    }

    public void setMaxPartecipanti(Integer maxPartecipanti) {
        this.maxPartecipanti = maxPartecipanti;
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

    public Set<GiornoSettimana> getGiorniSettimana() {
        return giorniSettimana;
    }

    public void setGiorniSettimana(Set<GiornoSettimana> giorniSettimana) {
        this.giorniSettimana = giorniSettimana;
    }

    public Boolean getAttivo() {
        return attivo;
    }

    public void setAttivo(Boolean attivo) {
        this.attivo = attivo;
    }

    public List<Lezione> getLezioni() {
        return lezioni;
    }

    public Utente getIstruttore() {
        return istruttore;
    }

    public void setIstruttore(Utente istruttore) {
        this.istruttore = istruttore;
    }

    public void setLezioni(List<Lezione> lezioni) {
        this.lezioni = lezioni;
    }
}
