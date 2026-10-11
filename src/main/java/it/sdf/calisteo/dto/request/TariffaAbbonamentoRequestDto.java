package it.sdf.calisteo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Dati richiesti per creare o aggiornare una tariffa di abbonamento. */
@Schema(name = "TariffaAbbonamentoRequest", description = "Dati in ingresso per definire o aggiornare un'offerta del listino palestra.")
public class TariffaAbbonamentoRequestDto {

    @NotBlank
    @Size(max = 255)
    private String nome;

    @NotNull
    @Positive
    private BigDecimal prezzo;

    @NotNull
    @Positive
    private Integer durataMesi;

    @NotNull
    private Boolean attiva;

    @Size(max = 2000)
    private String descrizione;

    public TariffaAbbonamentoRequestDto() {
    }

    public TariffaAbbonamentoRequestDto(String nome, BigDecimal prezzo, Integer durataMesi,
            Boolean attiva, String descrizione) {
        this.nome = nome;
        this.prezzo = prezzo;
        this.durataMesi = durataMesi;
        this.attiva = attiva;
        this.descrizione = descrizione;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPrezzo() {
        return prezzo;
    }

    public void setPrezzo(BigDecimal prezzo) {
        this.prezzo = prezzo;
    }

    public Integer getDurataMesi() {
        return durataMesi;
    }

    public void setDurataMesi(Integer durataMesi) {
        this.durataMesi = durataMesi;
    }

    public Boolean getAttiva() {
        return attiva;
    }

    public void setAttiva(Boolean attiva) {
        this.attiva = attiva;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }
}
