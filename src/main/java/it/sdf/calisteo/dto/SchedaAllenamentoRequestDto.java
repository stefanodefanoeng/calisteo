package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Dati richiesti per creare o aggiornare una scheda di allenamento. */
@Schema(name = "SchedaAllenamentoRequest", description = "Creazione di bozze e assegnazione a clienti. L'autore non cambia negli aggiornamenti.")
public class SchedaAllenamentoRequestDto {

    @NotBlank
    @Size(max = 255)
    private String titolo;
    @Size(max = 2000)
    private String descrizione;
    @NotNull
    @PastOrPresent
    private LocalDate dataCreazione;
    @NotNull
    private Boolean attiva;
    @Positive
    @Schema(description = "Cliente destinatario; opzionale solo se attiva=false.")
    private Long utenteId;
    @NotNull
    @Positive
    @Schema(description = "Autore ISTRUTTORE, obbligatorio e immutabile. Non autentica il chiamante.")
    private Long istruttoreId;

    public SchedaAllenamentoRequestDto() {
    }

    public SchedaAllenamentoRequestDto(String titolo, String descrizione, LocalDate dataCreazione,
            Boolean attiva, Long utenteId) {
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.dataCreazione = dataCreazione;
        this.attiva = attiva;
        this.utenteId = utenteId;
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

    public Long getUtenteId() {
        return utenteId;
    }

    public Long getIstruttoreId() {
        return istruttoreId;
    }

    public void setIstruttoreId(Long istruttoreId) {
        this.istruttoreId = istruttoreId;
    }

    public void setUtenteId(Long utenteId) {
        this.utenteId = utenteId;
    }
}
