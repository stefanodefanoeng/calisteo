package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.Utente;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository per la persistenza e la consultazione delle lezioni pianificate.
 */
public interface LezioneRepository extends JpaRepository<Lezione, Long> {

    List<Lezione> findByCorsoId(Long corsoId);

    List<Lezione> findByCorsoIdIn(List<Long> corsoIds);

    List<Lezione> findByIstruttoreIsNullOrderByDataLezioneAscOraInizioAsc();

    List<Lezione> findByIstruttoreId(Long istruttoreId);

    @Query("""
            select l from Lezione l
            where l.istruttore.id = :istruttoreId
              and (:corsoId is null or l.corso.id = :corsoId)
              and (:dal is null or l.dataLezione >= :dal)
              and (:al is null or l.dataLezione <= :al)
            order by l.dataLezione, l.oraInizio, l.id
            """)
    List<Lezione> findByIstruttoreForCalendar(@Param("istruttoreId") Long istruttoreId,
            @Param("corsoId") Long corsoId, @Param("dal") LocalDate dal, @Param("al") LocalDate al);

    boolean existsByIstruttoreId(Long istruttoreId);

    @Query("""
            select l from Lezione l
            where l.istruttore is null and l.annullata = false
              and (l.dataLezione > :oggi or (l.dataLezione = :oggi and l.oraInizio > :ora))
            order by l.dataLezione, l.oraInizio, l.id
            """)
    List<Lezione> findDisponibili(@Param("oggi") LocalDate oggi, @Param("ora") LocalTime ora);

    @Query("""
            select l from Lezione l
            where l.dataLezione >= :oggi
              and (:corsoId is null or l.corso.id = :corsoId)
              and (:dal is null or l.dataLezione >= :dal)
              and (:al is null or l.dataLezione <= :al)
            order by l.dataLezione, l.oraInizio, l.id
            """)
    List<Lezione> findCalendario(@Param("oggi") LocalDate oggi, @Param("corsoId") Long corsoId,
            @Param("dal") LocalDate dal, @Param("al") LocalDate al);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Lezione l
            set l.istruttore = :istruttore, l.updatedAt = :adesso,
                l.updatedBy = :attoreId, l.versione = l.versione + 1
            where l.id = :id and l.istruttore is null and l.annullata = false
              and (l.dataLezione > :oggi or (l.dataLezione = :oggi and l.oraInizio > :ora))
              and exists (select u.id from Utente u where u = :istruttore
                          and u.ruolo = it.sdf.calisteo.entity.enums.Ruolo.ISTRUTTORE)
            """)
    int prendiInCarico(@Param("id") Long id, @Param("istruttore") Utente istruttore,
            @Param("oggi") LocalDate oggi, @Param("ora") LocalTime ora,
            @Param("adesso") LocalDateTime adesso, @Param("attoreId") Long attoreId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Lezione l
            set l.istruttore = null, l.updatedAt = :adesso,
                l.updatedBy = :attoreId, l.versione = l.versione + 1
            where l.id = :id and l.istruttore = :istruttore and l.annullata = false
              and (l.dataLezione > :oggi or (l.dataLezione = :oggi and l.oraInizio > :ora))
              and exists (select u.id from Utente u where u = :istruttore
                          and u.ruolo = it.sdf.calisteo.entity.enums.Ruolo.ISTRUTTORE)
            """)
    int rinuncia(@Param("id") Long id, @Param("istruttore") Utente istruttore,
            @Param("oggi") LocalDate oggi, @Param("ora") LocalTime ora,
            @Param("adesso") LocalDateTime adesso, @Param("attoreId") Long attoreId);
}
