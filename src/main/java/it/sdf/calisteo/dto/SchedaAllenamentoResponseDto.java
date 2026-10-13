package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dati restituiti dall'API per una scheda di allenamento. */
@Schema(name = "SchedaAllenamentoResponse", description = "Scheda con autore istruttore e cliente destinatario, null per le bozze.")
public class SchedaAllenamentoResponseDto {

    private Long id;
    private String titolo;
    private String descrizione;
    private LocalDate dataCreazione;
    private Boolean attiva;
    private Long utenteId;
    private Long istruttoreId;
    private LocalDateTime created;
    private LocalDateTime updated;

    public SchedaAllenamentoResponseDto() {
    }

    public SchedaAllenamentoResponseDto(Long id, String titolo, String descrizione, LocalDate dataCreazione,
            Boolean attiva, Long utenteId, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.dataCreazione = dataCreazione;
        this.attiva = attiva;
        this.utenteId = utenteId;
        this.created = created;
        this.updated = updated;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
