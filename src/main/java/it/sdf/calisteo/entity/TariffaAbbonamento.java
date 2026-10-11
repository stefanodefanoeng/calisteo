package it.sdf.calisteo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta un'offerta del listino della palestra; ad esempio, la tariffa
 * "Mensile Base" può essere associata a più abbonamenti.
 */
@Entity
@Table(name = "tariffe_abbonamento")
public class TariffaAbbonamento extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String nome;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prezzo;

    @Column(nullable = false)
    private Integer durataMesi;

    @Column(nullable = false)
    private Boolean attiva;

    @Column(length = 2000)
    private String descrizione;

    @OneToMany(mappedBy = "tariffaAbbonamento")
    private List<Abbonamento> abbonamenti = new ArrayList<>();

    @OneToMany(mappedBy = "tariffaAbbonamento")
    private List<Pagamento> pagamenti = new ArrayList<>();

    public TariffaAbbonamento() {
    }

    public TariffaAbbonamento(String nome, BigDecimal prezzo, Integer durataMesi, Boolean attiva, String descrizione) {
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

    public List<Abbonamento> getAbbonamenti() {
        return abbonamenti;
    }

    public void setAbbonamenti(List<Abbonamento> abbonamenti) {
        this.abbonamenti = abbonamenti;
    }

    public List<Pagamento> getPagamenti() {
        return pagamenti;
    }

    public void setPagamenti(List<Pagamento> pagamenti) {
        this.pagamenti = pagamenti;
    }
}
