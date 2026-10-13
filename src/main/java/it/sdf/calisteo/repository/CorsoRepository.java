package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Corso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository per la persistenza e la ricerca dei corsi della palestra. */
public interface CorsoRepository extends JpaRepository<Corso, Long> {

    List<Corso> findByAttivoTrue();

    List<Corso> findByIstruttoreId(Long istruttoreId);

    boolean existsByIstruttoreId(Long istruttoreId);
}
