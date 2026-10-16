package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.AbbonamentoResponseDto;
import it.sdf.calisteo.dto.AllenamentoEsercizioResponseDto;
import it.sdf.calisteo.dto.EsercizioResponseDto;
import it.sdf.calisteo.dto.PrenotazioneLezioneResponseDto;
import it.sdf.calisteo.dto.SchedaAllenamentoResponseDto;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.AllenamentoEsercizio;
import it.sdf.calisteo.entity.Esercizio;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.AllenamentoEsercizioRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import java.util.LinkedHashMap;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfiloService {

    private final AbbonamentoRepository abbonamenti;
    private final PrenotazioneLezioneRepository prenotazioni;
    private final SchedaAllenamentoRepository schede;
    private final AllenamentoEsercizioRepository prescrizioni;

    public ProfiloService(AbbonamentoRepository abbonamenti,
            PrenotazioneLezioneRepository prenotazioni, SchedaAllenamentoRepository schede,
            AllenamentoEsercizioRepository prescrizioni) {
        this.abbonamenti = abbonamenti;
        this.prenotazioni = prenotazioni;
        this.schede = schede;
        this.prescrizioni = prescrizioni;
    }

    @Transactional(readOnly = true)
    public List<AbbonamentoResponseDto> getAbbonamenti() {
        return abbonamenti.findByUtenteId(AuthenticatedActor.requireId()).stream()
                .map(this::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PrenotazioneLezioneResponseDto> getPrenotazioni() {
        return prenotazioni.findByUtenteId(AuthenticatedActor.requireId()).stream()
                .map(this::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<SchedaAllenamentoResponseDto> getSchede() {
        return schede.findByUtenteIdAndAttivaTrueOrderByCreatedAtDesc(AuthenticatedActor.requireId()).stream()
                .map(this::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<AllenamentoEsercizioResponseDto> getPrescrizioni() {
        return prescrizioni
                .findBySchedaAllenamento_Utente_IdAndSchedaAllenamento_AttivaTrueOrderByOrdineAsc(
                        AuthenticatedActor.requireId()).stream()
                .map(this::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public List<EsercizioResponseDto> getEsercizi() {
        LinkedHashMap<Long, Esercizio> unique = new LinkedHashMap<>();
        prescrizioni.findBySchedaAllenamento_Utente_IdAndSchedaAllenamento_AttivaTrueOrderByOrdineAsc(
                AuthenticatedActor.requireId()).forEach(entry -> {
                    Esercizio exercise = entry.getEsercizio();
                    if (exercise != null) {
                        unique.putIfAbsent(exercise.getId(), exercise);
                    }
                });
        return unique.values().stream().map(this::toResponseDto).toList();
    }

    private AbbonamentoResponseDto toResponseDto(Abbonamento item) {
        return new AbbonamentoResponseDto(item.getId(), item.getDataInizio(), item.getDataFine(), item.getStato(),
                item.getImportoTotalePagato(), item.getImportoResiduo(), item.getUtente().getId(),
                item.getTariffaAbbonamento().getId(), item.getCreatedAt(), item.getCreatedBy(),
                item.getUpdatedAt(), item.getUpdatedBy());
    }

    private PrenotazioneLezioneResponseDto toResponseDto(PrenotazioneLezione item) {
        PrenotazioneLezioneResponseDto dto = new PrenotazioneLezioneResponseDto(
                item.getId(), item.getDataPrenotazione(), item.getStato(),
                item.getUtente().getId(), item.getLezione().getId(), item.getCreatedAt(), item.getCreatedBy(),
                item.getUpdatedAt(), item.getUpdatedBy());
        dto.setDataLezione(item.getLezione().getDataLezione());
        dto.setOraInizio(item.getLezione().getOraInizio());
        dto.setOraFine(item.getLezione().getOraFine());
        dto.setCorsoId(item.getLezione().getCorso().getId());
        dto.setNomeCorso(item.getLezione().getCorso().getNome());
        return dto;
    }

    private SchedaAllenamentoResponseDto toResponseDto(SchedaAllenamento item) {
        SchedaAllenamentoResponseDto dto = new SchedaAllenamentoResponseDto(item.getId(), item.getTitolo(),
                item.getDescrizione(), item.getDataCreazione(), item.getAttiva(), item.getUtente().getId(),
                item.getCreatedAt(), item.getCreatedBy(), item.getUpdatedAt(), item.getUpdatedBy());
        dto.setIstruttoreId(item.getIstruttore().getId());
        return dto;
    }

    private AllenamentoEsercizioResponseDto toResponseDto(AllenamentoEsercizio item) {
        return new AllenamentoEsercizioResponseDto(item.getId(), item.getOrdine(), item.getSerie(),
                item.getRipetizioni(), item.getRecuperoSecondi(), item.getNote(),
                item.getSchedaAllenamento().getId(), item.getEsercizio().getId(),
                item.getCreatedAt(), item.getCreatedBy(), item.getUpdatedAt(), item.getUpdatedBy());
    }

    private EsercizioResponseDto toResponseDto(Esercizio item) {
        return new EsercizioResponseDto(item.getId(), item.getNome(), item.getDescrizione(),
                item.getGruppoMuscolare(), item.getCreatedAt(), item.getCreatedBy(),
                item.getUpdatedAt(), item.getUpdatedBy());
    }
}
