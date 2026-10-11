package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la persistenza e la consultazione dei pagamenti registrati.
 */
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
}
