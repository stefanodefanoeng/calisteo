package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.AllenamentoEsercizio;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la persistenza e la consultazione degli esercizi inseriti
 * nelle schede.
 */
public interface AllenamentoEsercizioRepository extends JpaRepository<AllenamentoEsercizio, Long> {
}
