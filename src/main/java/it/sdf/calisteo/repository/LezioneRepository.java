package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Lezione;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la persistenza e la consultazione delle lezioni pianificate.
 */
public interface LezioneRepository extends JpaRepository<Lezione, Long> {
}
