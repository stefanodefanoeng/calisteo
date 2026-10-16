package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.entity.Utente;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository per la persistenza e la consultazione delle schede di allenamento.
 */
public interface SchedaAllenamentoRepository extends JpaRepository<SchedaAllenamento, Long> {

    boolean existsByIstruttoreId(Long istruttoreId);

    boolean existsByUtenteId(Long utenteId);

    List<SchedaAllenamento> findByIstruttoreIdOrderByCreatedAtDesc(Long istruttoreId);

    List<SchedaAllenamento> findByUtenteId(Long utenteId);

    List<SchedaAllenamento> findByIstruttoreIsNullOrderByCreatedAtDesc();

    List<SchedaAllenamento> findByUtenteIdAndAttivaTrueOrderByCreatedAtDesc(Long utenteId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update SchedaAllenamento s
            set s.istruttore = :istruttore, s.updatedAt = :adesso, s.updatedBy = :attoreId
            where s.id = :id and s.istruttore is null
              and exists (select u.id from Utente u where u = :istruttore
                          and u.ruolo = it.sdf.calisteo.entity.enums.Ruolo.ISTRUTTORE)
            """)
    int assegnaOrfana(@Param("id") Long id, @Param("istruttore") Utente istruttore,
            @Param("adesso") LocalDateTime adesso, @Param("attoreId") Long attoreId);
}
