package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Utente;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository per la persistenza e la ricerca degli utenti, ad esempio tramite
 * email.
 */
public interface UtenteRepository extends JpaRepository<Utente, Long> {

    Optional<Utente> findByEmail(String email);
}
