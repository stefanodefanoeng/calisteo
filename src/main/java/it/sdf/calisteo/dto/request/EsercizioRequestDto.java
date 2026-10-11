package it.sdf.calisteo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Dati richiesti per creare o aggiornare un esercizio del catalogo. */
@Schema(name = "EsercizioRequest", description = "Dati in ingresso per creare o aggiornare un esercizio del catalogo.")
public class EsercizioRequestDto {

    @NotBlank
    @Size(max = 255)
    private String nome;

    @Size(max = 2000)
    private String descrizione;

    @Size(max = 100)
    private String gruppoMuscolare;

    public EsercizioRequestDto() {
    }

    public EsercizioRequestDto(String nome, String descrizione, String gruppoMuscolare) {
        this.nome = nome;
        this.descrizione = descrizione;
        this.gruppoMuscolare = gruppoMuscolare;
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
}
