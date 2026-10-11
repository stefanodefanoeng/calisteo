package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Esercizio;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la persistenza e la consultazione del catalogo degli esercizi.
 */
public interface EsercizioRepository extends JpaRepository<Esercizio, Long> {
}
