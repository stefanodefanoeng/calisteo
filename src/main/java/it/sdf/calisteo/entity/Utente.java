package it.sdf.calisteo.entity;

import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoCliente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta un cliente, istruttore o amministratore della palestra; ad esempio, un
 * cliente può avere abbonamenti e prenotazioni.
 */
@Entity
@Table(name = "utenti")
public class Utente extends BaseEntity {

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String cognome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Ruolo ruolo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatoCliente stato;

    @Column(nullable = false)
    private LocalDate dataRegistrazione;

    @OneToMany(mappedBy = "utente")
    private List<Abbonamento> abbonamenti = new ArrayList<>();

    @OneToMany(mappedBy = "utente")
    private List<PrenotazioneLezione> prenotazioni = new ArrayList<>();

    @OneToMany(mappedBy = "utente")
    private List<SchedaAllenamento> schedeAllenamento = new ArrayList<>();

    public Utente() {
    }

    public Utente(String nome, String cognome, String email, String password, Ruolo ruolo,
            StatoCliente stato, LocalDate dataRegistrazione) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.password = password;
        this.ruolo = ruolo;
        this.stato = stato;
        this.dataRegistrazione = dataRegistrazione;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

    public void setRuolo(Ruolo ruolo) {
        this.ruolo = ruolo;
    }

    public StatoCliente getStato() {
        return stato;
    }

    public void setStato(StatoCliente stato) {
        this.stato = stato;
    }

    public LocalDate getDataRegistrazione() {
        return dataRegistrazione;
    }

    public void setDataRegistrazione(LocalDate dataRegistrazione) {
        this.dataRegistrazione = dataRegistrazione;
    }

    public List<Abbonamento> getAbbonamenti() {
        return abbonamenti;
    }

    public void setAbbonamenti(List<Abbonamento> abbonamenti) {
        this.abbonamenti = abbonamenti;
    }

    public List<PrenotazioneLezione> getPrenotazioni() {
        return prenotazioni;
    }

    public void setPrenotazioni(List<PrenotazioneLezione> prenotazioni) {
        this.prenotazioni = prenotazioni;
    }

    public List<SchedaAllenamento> getSchedeAllenamento() {
        return schedeAllenamento;
    }

    public void setSchedeAllenamento(List<SchedaAllenamento> schedeAllenamento) {
        this.schedeAllenamento = schedeAllenamento;
    }
}
