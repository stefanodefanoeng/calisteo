package it.sdf.calisteo.repository;

import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repository per la persistenza e la ricerca degli abbonamenti dei clienti. */
public interface AbbonamentoRepository extends JpaRepository<Abbonamento, Long> {

    List<Abbonamento> findByUtenteId(Long utenteId);

    List<Abbonamento> findByTariffaAbbonamentoId(Long tariffaId);

    @Modifying
    @Query("delete from Abbonamento a where a.utente.id = :utenteId")
    int deleteByUtenteId(@Param("utenteId") Long utenteId);

    @Modifying
    @Query("delete from Abbonamento a where a.tariffaAbbonamento.id = :tariffaId")
    int deleteByTariffaId(@Param("tariffaId") Long tariffaId);

    List<Abbonamento> findByStato(StatoAbbonamento stato);

    boolean existsByUtenteIdAndStatoAndDataInizioLessThanEqualAndDataFineGreaterThanEqual(
            Long utenteId, StatoAbbonamento stato, java.time.LocalDate dataInizio, java.time.LocalDate dataFine);
}
