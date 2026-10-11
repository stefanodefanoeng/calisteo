package it.sdf.calisteo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Dati restituiti dall'API per una tariffa del listino. */
@Schema(name = "TariffaAbbonamentoResponse", description = "Dettaglio di una tariffa del listino con prezzo e durata.")
public class TariffaAbbonamentoResponseDto {

    private Long id;
    private String nome;
    private BigDecimal prezzo;
    private Integer durataMesi;
    private Boolean attiva;
    private String descrizione;
    private LocalDateTime created;
    private LocalDateTime updated;

    public TariffaAbbonamentoResponseDto() {
    }

    public TariffaAbbonamentoResponseDto(Long id, String nome, BigDecimal prezzo, Integer durataMesi,
            Boolean attiva, String descrizione, LocalDateTime created, LocalDateTime updated) {
        this.id = id;
        this.nome = nome;
        this.prezzo = prezzo;
        this.durataMesi = durataMesi;
        this.attiva = attiva;
        this.descrizione = descrizione;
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
