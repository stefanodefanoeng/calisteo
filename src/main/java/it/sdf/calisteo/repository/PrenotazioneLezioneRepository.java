package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.PrenotazioneLezione;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la persistenza e la ricerca delle prenotazioni delle lezioni.
 */
public interface PrenotazioneLezioneRepository extends JpaRepository<PrenotazioneLezione, Long> {

    List<PrenotazioneLezione> findByUtenteId(Long utenteId);

    List<PrenotazioneLezione> findByLezioneId(Long lezioneId);
}
