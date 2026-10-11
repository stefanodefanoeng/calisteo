package it.sdf.calisteo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Rappresenta un esercizio disponibile nel catalogo della palestra; ad esempio,
 * "Panca Piana" allena principalmente il petto.
 */
@Entity
@Table(name = "esercizi")
public class Esercizio extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String nome;

    @Column(length = 2000)
    private String descrizione;

    @Column(length = 100)
    private String gruppoMuscolare;

    public Esercizio() {
    }

    public Esercizio(String nome, String descrizione, String gruppoMuscolare) {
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
