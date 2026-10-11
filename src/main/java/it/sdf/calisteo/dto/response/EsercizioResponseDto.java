package it.sdf.calisteo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/** Dati restituiti dall'API per un esercizio del catalogo. */
@Schema(name = "EsercizioResponse", description = "Dati di un esercizio disponibile nel catalogo della palestra.")
public class EsercizioResponseDto {

    private Long id;
    private String nome;
    private String descrizione;
    private String gruppoMuscolare;
    private LocalDateTime created;
    private LocalDateTime updated;

    public EsercizioResponseDto() {
    }

    public EsercizioResponseDto(Long id, String nome, String descrizione, String gruppoMuscolare,
            LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.nome = nome;
        this.descrizione = descrizione;
        this.gruppoMuscolare = gruppoMuscolare;
        this.created = created;
        this.updated = updated;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getGruppoMuscolare() {
        return gruppoMuscolare;
    }

    public void setGruppoMuscolare(String gruppoMuscolare) {
        this.gruppoMuscolare = gruppoMuscolare;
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
