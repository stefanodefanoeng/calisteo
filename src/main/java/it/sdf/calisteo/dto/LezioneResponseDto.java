package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Dati restituiti dall'API per una lezione pianificata. */
@Schema(name = "LezioneResponse", description = "Dettaglio di una singola lezione pianificata e del corso di appartenenza.")
public class LezioneResponseDto {

    private Long id;
    private LocalDate dataLezione;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private Integer maxPartecipanti;
    private Integer postiDisponibili;
    private Boolean annullata;
    private Long corsoId;
    private String nomeCorso;
    @Schema(description = "Istruttore assegnato; null dopo rinuncia. Una lezione disponibile non e' annullata.")
    private Long istruttoreId;
    private LocalDateTime createdAt;
    private Long createdBy;
    private LocalDateTime updatedAt;
    private Long updatedBy;

    public LezioneResponseDto() {
    }

    public LezioneResponseDto(Long id, LocalDate dataLezione, LocalTime oraInizio, LocalTime oraFine,
            Integer maxPartecipanti, Boolean annullata, Long corsoId, LocalDateTime createdAt,
            Long createdBy, LocalDateTime updatedAt, Long updatedBy) {
        this.id = id;
        this.dataLezione = dataLezione;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.maxPartecipanti = maxPartecipanti;
        this.annullata = annullata;
        this.corsoId = corsoId;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
        this.updatedAt = updatedAt;
        this.updatedBy = updatedBy;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getPostiDisponibili() {
        return postiDisponibili;
    }

    public void setPostiDisponibili(Integer postiDisponibili) {
        this.postiDisponibili = postiDisponibili;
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

    public String getNomeCorso() {
        return nomeCorso;
    }

    public void setNomeCorso(String nomeCorso) {
        this.nomeCorso = nomeCorso;
    }

    public Long getIstruttoreId() {
        return istruttoreId;
    }

    public void setIstruttoreId(Long istruttoreId) {
        this.istruttoreId = istruttoreId;
    }

    public void setCorsoId(Long corsoId) {
        this.corsoId = corsoId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}
