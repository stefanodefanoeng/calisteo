package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalTime;

/** Dati richiesti per creare o aggiornare una singola lezione. */
@Schema(name = "LezioneRequest", description = "Alla creazione eredita l'istruttore del corso; l'aggiornamento non cambia l'assegnazione.")
public class LezioneRequestDto {

    @NotNull
    private LocalDate dataLezione;
    @NotNull
    private LocalTime oraInizio;
    @NotNull
    private LocalTime oraFine;
    @NotNull
    @Min(1)
    @Max(1000)
    private Integer maxPartecipanti;
    @NotNull
    private Boolean annullata;
    @NotNull
    @Positive
    private Long corsoId;

    public LezioneRequestDto() {
    }

    public LezioneRequestDto(LocalDate dataLezione, LocalTime oraInizio, LocalTime oraFine,
            Integer maxPartecipanti, Boolean annullata, Long corsoId) {
        this.dataLezione = dataLezione;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.maxPartecipanti = maxPartecipanti;
        this.annullata = annullata;
        this.corsoId = corsoId;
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

    public Long getCorsoId() {
        return corsoId;
    }

    public void setCorsoId(Long corsoId) {
        this.corsoId = corsoId;
    }
}
