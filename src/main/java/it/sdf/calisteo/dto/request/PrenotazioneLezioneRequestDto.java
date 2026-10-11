package it.sdf.calisteo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

/** Dati richiesti per registrare una prenotazione a una lezione. */
@Schema(name = "PrenotazioneLezioneRequest", description = "Dati in ingresso per associare un cliente a una lezione.")
public class PrenotazioneLezioneRequestDto {

    @NotNull
    @PastOrPresent
    private LocalDateTime dataPrenotazione;

    @NotNull
    private StatoPrenotazione stato;

    @NotNull
    @Positive
    private Long utenteId;

    @NotNull
    @Positive
    private Long lezioneId;

    public PrenotazioneLezioneRequestDto() {
    }

    public PrenotazioneLezioneRequestDto(LocalDateTime dataPrenotazione, StatoPrenotazione stato,
            Long utenteId, Long lezioneId) {
        this.dataPrenotazione = dataPrenotazione;
        this.stato = stato;
        this.utenteId = utenteId;
        this.lezioneId = lezioneId;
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

    public void setLezioneId(Long lezioneId) {
        this.lezioneId = lezioneId;
    }
}
