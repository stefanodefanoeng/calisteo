package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.GiornoSettimana;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

/** Dati richiesti per creare o aggiornare la configurazione di un corso. */
@Schema(name = "CorsoRequest", description = "Configurazione in ingresso di un corso, con giorni e orari ricorrenti.")
public class CorsoRequestDto {

    @NotBlank
    @Size(max = 255)
    private String nome;
    @Size(max = 2000)
    private String descrizione;
    @NotNull
    @Min(1)
    @Max(1000)
    private Integer maxPartecipanti;
    @NotNull
    private LocalDate dataInizio;
    @NotNull
    private LocalDate dataFine;
    @NotNull
    private LocalTime oraInizio;
    @NotNull
    private LocalTime oraFine;
    @NotNull
    @Size(min = 1, max = 7)
    private Set<GiornoSettimana> giorniSettimana;
    @NotNull
    private Boolean attivo;
    @Positive
    @Schema(description = "ID istruttore opzionale; se specificato deve corrispondere all'istruttore autenticato.")
    private Long istruttoreId;

    public CorsoRequestDto() {
    }

    public CorsoRequestDto(String nome, String descrizione, Integer maxPartecipanti,
            LocalDate dataInizio, LocalDate dataFine, LocalTime oraInizio, LocalTime oraFine,
            Set<GiornoSettimana> giorniSettimana, Boolean attivo) {
        this.nome = nome;
        this.descrizione = descrizione;
        this.maxPartecipanti = maxPartecipanti;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.giorniSettimana = giorniSettimana;
        this.attivo = attivo;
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

    public Integer getMaxPartecipanti() {
        return maxPartecipanti;
    }

    public void setMaxPartecipanti(Integer maxPartecipanti) {
        this.maxPartecipanti = maxPartecipanti;
    }

    public LocalDate getDataInizio() {
        return dataInizio;
    }

    public void setDataInizio(LocalDate dataInizio) {
        this.dataInizio = dataInizio;
    }

    public LocalDate getDataFine() {
        return dataFine;
    }

    public void setDataFine(LocalDate dataFine) {
        this.dataFine = dataFine;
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

    public Set<GiornoSettimana> getGiorniSettimana() {
        return giorniSettimana;
    }

    public void setGiorniSettimana(Set<GiornoSettimana> giorniSettimana) {
        this.giorniSettimana = giorniSettimana;
    }

    public Boolean getAttivo() {
        return attivo;
    }

    public Long getIstruttoreId() {
        return istruttoreId;
    }

    public void setIstruttoreId(Long istruttoreId) {
        this.istruttoreId = istruttoreId;
    }

    public void setAttivo(Boolean attivo) {
        this.attivo = attivo;
    }
}
