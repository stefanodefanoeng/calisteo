package it.sdf.calisteo.entity;

import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/**
 * Rappresenta la prenotazione di un cliente a una lezione; ad esempio, registra
 * una prenotazione confermata per una lezione di spinning.
 */
@Entity
@Table(name = "prenotazioni_lezione", uniqueConstraints = @UniqueConstraint(
        name = "uk_prenotazione_utente_lezione", columnNames = { "utente_id", "lezione_id" }))
public class PrenotazioneLezione extends BaseEntity {

    @Column(nullable = false)
    private LocalDateTime dataPrenotazione;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatoPrenotazione stato;

    @ManyToOne(optional = false)
    @JoinColumn(name = "utente_id", nullable = false)
    private Utente utente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lezione_id", nullable = false)
    private Lezione lezione;

    public PrenotazioneLezione() {
    }

    public PrenotazioneLezione(LocalDateTime dataPrenotazione, StatoPrenotazione stato,
            Utente utente, Lezione lezione) {
        this.dataPrenotazione = dataPrenotazione;
        this.stato = stato;
        this.utente = utente;
        this.lezione = lezione;
    }

    public LocalDateTime getDataPrenotazione() {
        return dataPrenotazione;
    }

    public void setDataPrenotazione(LocalDateTime dataPrenotazione) {
        this.dataPrenotazione = dataPrenotazione;
    }

    public StatoPrenotazione getStato() {
        return stato;
    }

    public void setStato(StatoPrenotazione stato) {
        this.stato = stato;
    }

    public Utente getUtente() {
        return utente;
    }

    public void setUtente(Utente utente) {
        this.utente = utente;
    }

    public Lezione getLezione() {
        return lezione;
    }

    public void setLezione(Lezione lezione) {
        this.lezione = lezione;
    }
}
