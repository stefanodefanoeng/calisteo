package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/** Dati restituiti dall'API per un esercizio configurato in una scheda. */
@Schema(name = "AllenamentoEsercizioResponse", description = "Esercizio inserito in una scheda con ordine, serie, ripetizioni e recupero.")
public class AllenamentoEsercizioResponseDto {

    private Long id;
    private Integer ordine;
    private Integer serie;
    private Integer ripetizioni;
    private Integer recuperoSecondi;
    private String note;
    private Long schedaAllenamentoId;
    private Long esercizioId;
    private LocalDateTime createdAt;
    private Long createdBy;
    private LocalDateTime updatedAt;
    private Long updatedBy;

    public AllenamentoEsercizioResponseDto() {
    }

    public AllenamentoEsercizioResponseDto(Long id, Integer ordine, Integer serie, Integer ripetizioni,
            Integer recuperoSecondi, String note, Long schedaAllenamentoId, Long esercizioId,
            LocalDateTime createdAt, Long createdBy, LocalDateTime updatedAt, Long updatedBy) {
        this.id = id;
        this.ordine = ordine;
        this.serie = serie;
        this.ripetizioni = ripetizioni;
        this.recuperoSecondi = recuperoSecondi;
        this.note = note;
        this.schedaAllenamentoId = schedaAllenamentoId;
        this.esercizioId = esercizioId;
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

    public Long getSchedaAllenamentoId() {
        return schedaAllenamentoId;
    }

    public void setSchedaAllenamentoId(Long schedaAllenamentoId) {
        this.schedaAllenamentoId = schedaAllenamentoId;
    }

    public Long getEsercizioId() {
        return esercizioId;
    }

    public void setEsercizioId(Long esercizioId) {
        this.esercizioId = esercizioId;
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
