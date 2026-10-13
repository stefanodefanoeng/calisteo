package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;

/** Dati restituiti dall'API per una prenotazione di lezione. */
@Schema(name = "PrenotazioneLezioneResponse", description = "Dettaglio della prenotazione, del cliente e della lezione associati.")
public class PrenotazioneLezioneResponseDto {

    private Long id;
    private LocalDateTime dataPrenotazione;
    private StatoPrenotazione stato;
    private Long utenteId;
    private Long lezioneId;
    private LocalDate dataLezione;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private Long corsoId;
    private String nomeCorso;
    private LocalDateTime created;
    private LocalDateTime updated;

    public PrenotazioneLezioneResponseDto() {
    }

    public PrenotazioneLezioneResponseDto(Long id, LocalDateTime dataPrenotazione, StatoPrenotazione stato,
            Long utenteId, Long lezioneId, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.dataPrenotazione = dataPrenotazione;
        this.stato = stato;
        this.utenteId = utenteId;
        this.lezioneId = lezioneId;
        this.created = created;
        this.updated = updated;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getUtenteId() {
        return utenteId;
    }

    public void setUtenteId(Long utenteId) {
        this.utenteId = utenteId;
    }

    public Long getLezioneId() {
        return lezioneId;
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

    public Long getCorsoId() {
        return corsoId;
    }

    public void setCorsoId(Long corsoId) {
        this.corsoId = corsoId;
    }

    public String getNomeCorso() {
        return nomeCorso;
    }

    public void setNomeCorso(String nomeCorso) {
        this.nomeCorso = nomeCorso;
    }

    public void setLezioneId(Long lezioneId) {
        this.lezioneId = lezioneId;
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
