package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.SchedaAllenamento;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la persistenza e la consultazione delle schede di allenamento.
 */
public interface SchedaAllenamentoRepository extends JpaRepository<SchedaAllenamento, Long> {

    boolean existsByIstruttoreId(Long istruttoreId);

    boolean existsByUtenteId(Long utenteId);
}
