package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.PrenotazioneLezione;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository per la persistenza e la ricerca delle prenotazioni delle lezioni.
 */
public interface PrenotazioneLezioneRepository extends JpaRepository<PrenotazioneLezione, Long> {

    List<PrenotazioneLezione> findByUtenteId(Long utenteId);

    List<PrenotazioneLezione> findByLezioneId(Long lezioneId);

    List<PrenotazioneLezione> findByLezioneIstruttoreId(Long istruttoreId);

    java.util.Optional<PrenotazioneLezione> findByUtenteIdAndLezioneId(Long utenteId, Long lezioneId);

    @Modifying
    @Query("delete from PrenotazioneLezione p where p.utente.id = :utenteId")
    int deleteByUtenteId(@Param("utenteId") Long utenteId);

    @Modifying
    @Query(value = "update lezioni set id = id where id = :lezioneId", nativeQuery = true)
    int acquireBookingWriteLock(@Param("lezioneId") Long lezioneId);
}
