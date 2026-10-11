package it.sdf.calisteo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Dati richiesti per inserire un esercizio con prescrizioni in una scheda. */
@Schema(name = "AllenamentoEsercizioRequest", description = "Prescrizioni e riferimenti per inserire un esercizio in una scheda.")
public class AllenamentoEsercizioRequestDto {

    @NotNull
    @Positive
    private Integer ordine;

    @NotNull
    @Positive
    private Integer serie;

    @NotNull
    @Positive
    private Integer ripetizioni;

    @NotNull
    @Min(0)
    private Integer recuperoSecondi;

    @Size(max = 2000)
    private String note;

    @NotNull
    @Positive
    private Long schedaAllenamentoId;

    @NotNull
    @Positive
    private Long esercizioId;

    public AllenamentoEsercizioRequestDto() {
    }

    public AllenamentoEsercizioRequestDto(Integer ordine, Integer serie, Integer ripetizioni,
            Integer recuperoSecondi, String note, Long schedaAllenamentoId, Long esercizioId) {
        this.ordine = ordine;
        this.serie = serie;
        this.ripetizioni = ripetizioni;
        this.recuperoSecondi = recuperoSecondi;
        this.note = note;
        this.schedaAllenamentoId = schedaAllenamentoId;
        this.esercizioId = esercizioId;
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
}
