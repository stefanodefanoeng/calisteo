package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.AllenamentoEsercizio;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository per la persistenza e la consultazione degli esercizi inseriti
 * nelle schede.
 */
public interface AllenamentoEsercizioRepository extends JpaRepository<AllenamentoEsercizio, Long> {

    List<AllenamentoEsercizio> findBySchedaAllenamentoIstruttoreId(Long istruttoreId);

    List<AllenamentoEsercizio> findBySchedaAllenamentoIdIn(Collection<Long> schedaIds);

    long countByEsercizioId(Long esercizioId);

    @Query("select count(distinct ae.schedaAllenamento.id) from AllenamentoEsercizio ae where ae.esercizio.id = :esercizioId")
    long countDistinctSchedeByEsercizioId(@Param("esercizioId") Long esercizioId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from AllenamentoEsercizio ae where ae.schedaAllenamento.id in :schedaIds")
    int deleteBySchedaIds(@Param("schedaIds") Collection<Long> schedaIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from AllenamentoEsercizio ae where ae.esercizio.id = :esercizioId")
    int deleteByEsercizioId(@Param("esercizioId") Long esercizioId);

    List<AllenamentoEsercizio> findBySchedaAllenamento_Utente_IdAndSchedaAllenamento_AttivaTrueOrderByOrdineAsc(
            Long utenteId);
}
