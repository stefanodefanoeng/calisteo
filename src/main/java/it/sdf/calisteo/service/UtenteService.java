package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.UtenteRequestDto;
import it.sdf.calisteo.dto.UtenteResponseDto;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtenteService {

    private final UtenteRepository utenteRepository;
    private final AbbonamentoRepository abbonamentoRepository;
    private final PrenotazioneLezioneRepository prenotazioneRepository;
    private final CorsoRepository corsoRepository;
    private final LezioneRepository lezioneRepository;
    private final SchedaAllenamentoRepository schedaRepository;

    public UtenteService(UtenteRepository utenteRepository, AbbonamentoRepository abbonamentoRepository,
            PrenotazioneLezioneRepository prenotazioneRepository, CorsoRepository corsoRepository,
            LezioneRepository lezioneRepository, SchedaAllenamentoRepository schedaRepository) {
        this.utenteRepository = utenteRepository;
        this.abbonamentoRepository = abbonamentoRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.corsoRepository = corsoRepository;
        this.lezioneRepository = lezioneRepository;
        this.schedaRepository = schedaRepository;
    }

    @Transactional
    public UtenteResponseDto create(UtenteRequestDto request) {
        validateEmail(request, null);
        return toResponseDto(utenteRepository.save(toEntity(request)));
    }

    @Transactional
    public UtenteResponseDto update(Long id, UtenteRequestDto request) {
        Utente entity = requireUtente(id);
        validateEmail(request, id);
        Utente updated = toEntity(request);
        if (updated.getRuolo() != entity.getRuolo()) {
            if (hasClienteReferences(id) || hasIstruttoreReferences(id)) {
                throw new IllegalStateException("Non è possibile cambiare ruolo a un utente con associazioni esistenti");
            }
        }
        entity.setNome(updated.getNome());
        entity.setCognome(updated.getCognome());
        entity.setEmail(updated.getEmail());
        entity.setPassword(updated.getPassword());
        entity.setRuolo(updated.getRuolo());
        entity.setStato(updated.getStato());
        entity.setDataRegistrazione(updated.getDataRegistrazione());
        return toResponseDto(utenteRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        Utente entity = requireUtente(id);
        if (hasClienteReferences(id) || hasIstruttoreReferences(id)) {
            throw new IllegalStateException("Non è possibile eliminare un utente con associazioni esistenti");
        }
        utenteRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public UtenteResponseDto getById(Long id) {
        return toResponseDto(requireUtente(id));
    }

    @Transactional(readOnly = true)
    public List<UtenteResponseDto> getAll() {
        return utenteRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    private Utente requireUtente(Long id) {
        return utenteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utente non trovato: " + id));
    }

    private boolean hasClienteReferences(Long id) {
        return !abbonamentoRepository.findByUtenteId(id).isEmpty()
                || !prenotazioneRepository.findByUtenteId(id).isEmpty()
                || schedaRepository.existsByUtenteId(id);
    }

    private boolean hasIstruttoreReferences(Long id) {
        return corsoRepository.existsByIstruttoreId(id)
                || lezioneRepository.existsByIstruttoreId(id)
                || schedaRepository.existsByIstruttoreId(id);
    }

    private Utente toEntity(UtenteRequestDto request) {
        return new Utente(request.getNome(), request.getCognome(), request.getEmail(), request.getPassword(),
                request.getRuolo(), request.getStato(), request.getDataRegistrazione());
    }

    private UtenteResponseDto toResponseDto(Utente utente) {
        return new UtenteResponseDto(utente.getId(), utente.getNome(), utente.getCognome(), utente.getEmail(),
                utente.getRuolo(), utente.getStato(), utente.getDataRegistrazione(),
                utente.getCreated(), utente.getUpdated());
    }

    private void validateEmail(UtenteRequestDto request, Long excludedId) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'email è obbligatoria");
        }
        utenteRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
            if (!existing.getId().equals(excludedId)) {
                throw new IllegalArgumentException("Email già registrata: " + request.getEmail());
            }
        });
    }
}
