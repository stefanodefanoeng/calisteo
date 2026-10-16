package it.sdf.calisteo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoCliente;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Dati restituiti dall'API per un utente, senza esporre la password. */
@Schema(name = "UtenteResponse", description = "Dati pubblici dell'utente restituiti dall'API; non include la password.")
public class UtenteResponseDto {

    private Long id;
    private String nome;
    private String cognome;
    private String email;
    private Ruolo ruolo;
    private StatoCliente stato;
    private LocalDate dataRegistrazione;
    private LocalDateTime createdAt;
    private Long createdBy;
    private LocalDateTime updatedAt;
    private Long updatedBy;

    public UtenteResponseDto() {
    }

    public UtenteResponseDto(Long id, String nome, String cognome, String email, Ruolo ruolo,
            StatoCliente stato, LocalDate dataRegistrazione, LocalDateTime createdAt, Long createdBy,
            LocalDateTime updatedAt, Long updatedBy) {
        this.id = id;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.ruolo = ruolo;
        this.stato = stato;
        this.dataRegistrazione = dataRegistrazione;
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

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

    public void setRuolo(Ruolo ruolo) {
        this.ruolo = ruolo;
    }

    public StatoCliente getStato() {
        return stato;
    }

    public void setStato(StatoCliente stato) {
        this.stato = stato;
    }

    public LocalDate getDataRegistrazione() {
        return dataRegistrazione;
    }

    public void setDataRegistrazione(LocalDate dataRegistrazione) {
        this.dataRegistrazione = dataRegistrazione;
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
