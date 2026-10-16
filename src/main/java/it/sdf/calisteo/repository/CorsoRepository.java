package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Utente;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repository per la persistenza e la ricerca dei corsi della palestra. */
public interface CorsoRepository extends JpaRepository<Corso, Long> {

    List<Corso> findByAttivoTrue();

    List<Corso> findByAttivoTrueAndIstruttoreIsNotNull();

    List<Corso> findByIstruttoreId(Long istruttoreId);

    List<Corso> findByIstruttoreIsNull();

    boolean existsByIstruttoreId(Long istruttoreId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Corso c
            set c.istruttore = :istruttore, c.updatedAt = :adesso, c.updatedBy = :attoreId
            where c.id = :id and c.istruttore is null
              and exists (select u.id from Utente u where u = :istruttore
                          and u.ruolo = it.sdf.calisteo.entity.enums.Ruolo.ISTRUTTORE)
            """)
    int assegnaOrfano(@Param("id") Long id, @Param("istruttore") Utente istruttore,
            @Param("adesso") LocalDateTime adesso, @Param("attoreId") Long attoreId);
}
