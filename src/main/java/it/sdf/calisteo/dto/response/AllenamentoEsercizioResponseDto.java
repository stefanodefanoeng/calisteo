package it.sdf.calisteo.dto.response;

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
    private LocalDateTime created;
    private LocalDateTime updated;

    public AllenamentoEsercizioResponseDto() {
    }

    public AllenamentoEsercizioResponseDto(Long id, Integer ordine, Integer serie, Integer ripetizioni,
            Integer recuperoSecondi, String note, Long schedaAllenamentoId, Long esercizioId,
            LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.ordine = ordine;
        this.serie = serie;
        this.ripetizioni = ripetizioni;
        this.recuperoSecondi = recuperoSecondi;
        this.note = note;
        this.schedaAllenamentoId = schedaAllenamentoId;
        this.esercizioId = esercizioId;
        this.created = created;
        this.updated = updated;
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
