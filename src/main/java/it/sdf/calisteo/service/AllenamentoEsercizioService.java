package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.AllenamentoEsercizioRequestDto;
import it.sdf.calisteo.dto.AllenamentoEsercizioResponseDto;
import it.sdf.calisteo.entity.AllenamentoEsercizio;
import it.sdf.calisteo.entity.Esercizio;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.repository.EsercizioRepository;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.AllenamentoEsercizioRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

@Service
public class AllenamentoEsercizioService {

    private final AllenamentoEsercizioRepository allenamentoEsercizioRepository;
    private final SchedaAllenamentoRepository schedaRepository;
    private final EsercizioRepository esercizioRepository;

    public AllenamentoEsercizioService(AllenamentoEsercizioRepository allenamentoEsercizioRepository,
            SchedaAllenamentoRepository schedaRepository, EsercizioRepository esercizioRepository) {
        this.allenamentoEsercizioRepository = allenamentoEsercizioRepository;
        this.schedaRepository = schedaRepository;
        this.esercizioRepository = esercizioRepository;
    }

    @Transactional
    public AllenamentoEsercizioResponseDto create(AllenamentoEsercizioRequestDto request) {
        validateRequest(request);
        SchedaAllenamento scheda = requireOwnedScheda(request.getSchedaAllenamentoId());
        Esercizio esercizio = requireEsercizio(request.getEsercizioId());
        return toResponseDto(allenamentoEsercizioRepository.save(toEntity(request, scheda, esercizio)));
    }

    @Transactional
    public AllenamentoEsercizioResponseDto update(Long id, AllenamentoEsercizioRequestDto request) {
        AllenamentoEsercizio entity = requireOwnedEntry(id);
        validateRequest(request);
        requireOwnedScheda(entity.getSchedaAllenamento().getId());
        SchedaAllenamento scheda = requireOwnedScheda(request.getSchedaAllenamentoId());
        Esercizio esercizio = requireEsercizio(request.getEsercizioId());
        AllenamentoEsercizio updated = toEntity(request, scheda, esercizio);
        entity.setOrdine(updated.getOrdine());
        entity.setSerie(updated.getSerie());
        entity.setRipetizioni(updated.getRipetizioni());
        entity.setRecuperoSecondi(updated.getRecuperoSecondi());
        entity.setNote(updated.getNote());
        entity.setSchedaAllenamento(updated.getSchedaAllenamento());
        entity.setEsercizio(updated.getEsercizio());
        return toResponseDto(allenamentoEsercizioRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        AllenamentoEsercizio entity = requireOwnedEntry(id);
        allenamentoEsercizioRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public AllenamentoEsercizioResponseDto getById(Long id) {
        return toResponseDto(requireOwnedEntry(id));
    }

    @Transactional(readOnly = true)
    public List<AllenamentoEsercizioResponseDto> getAll() {
        return allenamentoEsercizioRepository
                .findBySchedaAllenamentoIstruttoreId(AuthenticatedActor.requireId()).stream()
                .map(this::toResponseDto).toList();
    }

    private AllenamentoEsercizio requireAllenamentoEsercizio(Long id) {
        return allenamentoEsercizioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Esercizio scheda non trovato: " + id));
    }

    private void validateRequest(AllenamentoEsercizioRequestDto request) {
        if (request == null || request.getOrdine() == null || request.getSerie() == null
                || request.getRipetizioni() == null || request.getRecuperoSecondi() == null
                || request.getSchedaAllenamentoId() == null || request.getEsercizioId() == null) {
            throw new IllegalArgumentException("Ordine, prescrizioni, scheda ed esercizio sono obbligatori");
        }
        if (request.getOrdine() <= 0 || request.getSerie() <= 0 || request.getRipetizioni() <= 0
                || request.getRecuperoSecondi() < 0) {
            throw new IllegalArgumentException("Ordine, serie e ripetizioni devono essere positive e il recupero non negativo");
        }
    }

    private AllenamentoEsercizio toEntity(AllenamentoEsercizioRequestDto request,
            SchedaAllenamento scheda, Esercizio esercizio) {
        return new AllenamentoEsercizio(request.getOrdine(), request.getSerie(), request.getRipetizioni(),
                request.getRecuperoSecondi(), request.getNote(), scheda, esercizio);
    }

    private SchedaAllenamento requireOwnedScheda(Long id) {
        SchedaAllenamento scheda = schedaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Scheda allenamento non trovata: " + id));
        if (scheda.getIstruttore() == null
                || !scheda.getIstruttore().getId().equals(AuthenticatedActor.requireId())) {
            throw new AccessDeniedException("La scheda di destinazione non appartiene all'istruttore autenticato");
        }
        return scheda;
    }

    private AllenamentoEsercizio requireOwnedEntry(Long id) {
        AllenamentoEsercizio entry = requireAllenamentoEsercizio(id);
        if (entry.getSchedaAllenamento() == null) {
            throw new EntityNotFoundException("Esercizio scheda non trovato: " + id);
        }
        requireOwnedScheda(entry.getSchedaAllenamento().getId());
        return entry;
    }

    private Esercizio requireEsercizio(Long id) {
        return esercizioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Esercizio non trovato: " + id));
    }

    private AllenamentoEsercizioResponseDto toResponseDto(AllenamentoEsercizio voce) {
        return new AllenamentoEsercizioResponseDto(voce.getId(), voce.getOrdine(), voce.getSerie(),
                voce.getRipetizioni(), voce.getRecuperoSecondi(), voce.getNote(),
                voce.getSchedaAllenamento() == null ? null : voce.getSchedaAllenamento().getId(),
                voce.getEsercizio() == null ? null : voce.getEsercizio().getId(),
                voce.getCreatedAt(), voce.getCreatedBy(), voce.getUpdatedAt(), voce.getUpdatedBy());
    }
}
