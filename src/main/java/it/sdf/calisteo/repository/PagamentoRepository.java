package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Pagamento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository per la persistenza e la consultazione dei pagamenti registrati.
 */
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByAbbonamentoId(Long abbonamentoId);

    @Query("""
            select count(distinct p.id) from Pagamento p
            where p.tariffaAbbonamento.id = :tariffaId
               or p.abbonamento.tariffaAbbonamento.id = :tariffaId
            """)
    long countImpactedByTariffa(@Param("tariffaId") Long tariffaId);

    @Modifying
    @Query("delete from Pagamento p where p.tariffaAbbonamento.id = :tariffaId")
    int deleteByTariffaId(@Param("tariffaId") Long tariffaId);

    @Modifying
    @Query("delete from Pagamento p where p.abbonamento.tariffaAbbonamento.id = :tariffaId")
    int deleteByAbbonamentoTariffaId(@Param("tariffaId") Long tariffaId);

    @Modifying
    @Query("delete from Pagamento p where p.abbonamento.id = :abbonamentoId")
    int deleteByAbbonamentoId(@Param("abbonamentoId") Long abbonamentoId);
}
