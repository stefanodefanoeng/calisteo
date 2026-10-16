package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.GiornoSettimana;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

/** Dati restituiti dall'API per un corso della palestra. */
@Schema(name = "CorsoResponse", description = "Configurazione di un corso e della relativa ricorrenza settimanale.")
public class CorsoResponseDto {

    private Long id;
    private String nome;
    private String descrizione;
    private Integer maxPartecipanti;
    private LocalDate dataInizio;
    private LocalDate dataFine;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private Set<GiornoSettimana> giorniSettimana;
    private Boolean attivo;
    private Long istruttoreId;
    private LocalDateTime createdAt;
    private Long createdBy;
    private LocalDateTime updatedAt;
    private Long updatedBy;

    public CorsoResponseDto() {
    }

    public CorsoResponseDto(Long id, String nome, String descrizione, Integer maxPartecipanti,
            LocalDate dataInizio, LocalDate dataFine, LocalTime oraInizio, LocalTime oraFine,
            Set<GiornoSettimana> giorniSettimana, Boolean attivo, LocalDateTime createdAt,
            Long createdBy, LocalDateTime updatedAt, Long updatedBy) {
        this.id = id;
        this.nome = nome;
        this.descrizione = descrizione;
        this.maxPartecipanti = maxPartecipanti;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.giorniSettimana = giorniSettimana;
        this.attivo = attivo;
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
