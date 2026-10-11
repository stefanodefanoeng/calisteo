package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.TariffaAbbonamento;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la persistenza e la consultazione delle tariffe degli
 * abbonamenti.
 */
public interface TariffaAbbonamentoRepository extends JpaRepository<TariffaAbbonamento, Long> {
}
