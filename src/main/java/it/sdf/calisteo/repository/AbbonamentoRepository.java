package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repository per la persistenza e la ricerca degli abbonamenti dei clienti. */
public interface AbbonamentoRepository extends JpaRepository<Abbonamento, Long> {

    List<Abbonamento> findByUtenteId(Long utenteId);

    List<Abbonamento> findByStato(StatoAbbonamento stato);

    boolean existsByUtenteIdAndStatoAndDataInizioLessThanEqualAndDataFineGreaterThanEqual(
            Long utenteId, StatoAbbonamento stato, java.time.LocalDate dataInizio, java.time.LocalDate dataFine);
}
