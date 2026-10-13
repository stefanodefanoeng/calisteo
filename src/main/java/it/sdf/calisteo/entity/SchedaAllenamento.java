package it.sdf.calisteo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta un programma di allenamento assegnato a un cliente; ad esempio,
 * una scheda attiva per la preparazione alla forza.
 */
@Entity
@Table(name = "schede_allenamento")
public class SchedaAllenamento extends BaseEntity {

    @Column(nullable = false)
    private String titolo;

    @Column(length = 2000)
    private String descrizione;

    @Column(nullable = false)
    private LocalDate dataCreazione;

    @Column(nullable = false)
    private Boolean attiva;

    @ManyToOne
    @JoinColumn(name = "utente_id")
    private Utente utente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "istruttore_id", nullable = false, updatable = false)
    private Utente istruttore;

    @OneToMany(mappedBy = "schedaAllenamento")
    private List<AllenamentoEsercizio> esercizi = new ArrayList<>();

    public SchedaAllenamento() {
    }

    public SchedaAllenamento(String titolo, String descrizione, LocalDate dataCreazione,
            Boolean attiva, Utente utente) {
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.dataCreazione = dataCreazione;
        this.attiva = attiva;
        this.utente = utente;
    }

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public LocalDate getDataCreazione() {
        return dataCreazione;
    }

    public void setDataCreazione(LocalDate dataCreazione) {
        this.dataCreazione = dataCreazione;
    }

    public Boolean getAttiva() {
        return attiva;
    }

    public void setAttiva(Boolean attiva) {
        this.attiva = attiva;
    }

    public Utente getUtente() {
        return utente;
    }

    public void setUtente(Utente utente) {
        this.utente = utente;
    }

    public List<AllenamentoEsercizio> getEsercizi() {
        return esercizi;
    }

    public Utente getIstruttore() {
        return istruttore;
    }

    public void setIstruttore(Utente istruttore) {
        this.istruttore = istruttore;
    }

    public void setEsercizi(List<AllenamentoEsercizio> esercizi) {
        this.esercizi = esercizi;
    }
}
