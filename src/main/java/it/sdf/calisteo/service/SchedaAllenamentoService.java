package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.SchedaAllenamentoRequestDto;
import it.sdf.calisteo.dto.SchedaAllenamentoResponseDto;
import it.sdf.calisteo.dto.DeletionPreviewDto;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.AllenamentoEsercizioRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class SchedaAllenamentoService {

    private final SchedaAllenamentoRepository schedaRepository;
    private final UtenteRepository utenteRepository;
    private final IstruttoreService istruttoreService;
    private final AllenamentoEsercizioRepository allenamentoRepository;

    public SchedaAllenamentoService(SchedaAllenamentoRepository schedaRepository,
            UtenteRepository utenteRepository, IstruttoreService istruttoreService,
            AllenamentoEsercizioRepository allenamentoRepository) {
        this.schedaRepository = schedaRepository;
        this.utenteRepository = utenteRepository;
        this.istruttoreService = istruttoreService;
        this.allenamentoRepository = allenamentoRepository;
    }

    @Transactional
    public SchedaAllenamentoResponseDto create(SchedaAllenamentoRequestDto request) {
        validateRequest(request);
        Long actorId = AuthenticatedActor.requireId();
        validateDeclaredInstructor(request.getIstruttoreId(), actorId);
        Utente istruttore = istruttoreService.requireIstruttore(actorId);
        Utente utente = request.getUtenteId() == null ? null : requireCliente(request.getUtenteId());
        validateSingleActive(request.getUtenteId(), request.getAttiva(), null);
        SchedaAllenamento entity = toEntity(request);
        entity.setUtente(utente);
        entity.setIstruttore(istruttore);
        return toResponseDto(schedaRepository.save(entity));
    }

    @Transactional
    public SchedaAllenamentoResponseDto update(Long id, SchedaAllenamentoRequestDto request) {
        SchedaAllenamento entity = requireOwnedScheda(id);
        validateRequest(request);
        validateDeclaredInstructor(request.getIstruttoreId(), AuthenticatedActor.requireId());
        Utente utente = request.getUtenteId() == null ? null : requireCliente(request.getUtenteId());
        validateSingleActive(request.getUtenteId(), request.getAttiva(), id);
        SchedaAllenamento updated = toEntity(request);
        entity.setTitolo(updated.getTitolo());
        entity.setDescrizione(updated.getDescrizione());
        entity.setDataCreazione(updated.getDataCreazione());
        entity.setAttiva(updated.getAttiva());
        entity.setUtente(utente);
        return toResponseDto(schedaRepository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        SchedaAllenamento sheet = requireDeletableScheda(id);
        allenamentoRepository.deleteBySchedaIds(List.of(id));
        schedaRepository.delete(sheet);
    }

    @Transactional(readOnly = true)
    public DeletionPreviewDto previewDelete(Long id) {
        SchedaAllenamento sheet = requireDeletableScheda(id);
        String client = sheet.getUtente() == null ? "Nessun cliente (bozza)"
                : sheet.getUtente().getNome() + " " + sheet.getUtente().getCognome();
        return new DeletionPreviewDto("Eliminare definitivamente la scheda \"" + sheet.getTitolo() + "\"?",
                List.of("Cliente associato: " + client,
                        "Righe allenamento/esercizi eliminate: " + allenamentoRepository.findBySchedaAllenamentoIdIn(List.of(id)).size()),
                true, null);
    }

    @Transactional(readOnly = true)
    public SchedaAllenamentoResponseDto getById(Long id) {
        return toResponseDto(requireVisibleScheda(id));
    }

    @Transactional(readOnly = true)
    public List<SchedaAllenamentoResponseDto> getAll() {
        List<SchedaAllenamento> schede = isInstructor()
                ? schedaRepository.findByIstruttoreIdOrderByCreatedAtDesc(AuthenticatedActor.requireId())
                : isAdministrator() ? schedaRepository.findAll()
                        : schedaRepository.findByUtenteIdAndAttivaTrueOrderByCreatedAtDesc(AuthenticatedActor.requireId());
        return schede.stream().map(this::toResponseDto).toList();
    }

    private SchedaAllenamento requireScheda(Long id) {
        return schedaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Scheda allenamento non trovata: " + id));
    }

    private void validateRequest(SchedaAllenamentoRequestDto request) {
        if (request == null || request.getTitolo() == null || request.getTitolo().isBlank()
                || request.getDataCreazione() == null || request.getAttiva() == null) {
            throw new IllegalArgumentException("Dati obbligatori della scheda di allenamento mancanti");
        }
        if (request.getUtenteId() == null && Boolean.TRUE.equals(request.getAttiva())) {
            throw new IllegalArgumentException("Una scheda senza cliente deve essere una bozza non attiva");
        }
        if (request.getUtenteId() != null && request.getUtenteId() <= 0) {
            throw new IllegalArgumentException("L'ID del cliente deve essere positivo");
        }
    }

    private SchedaAllenamento requireOwnedScheda(Long id) {
        SchedaAllenamento scheda = requireScheda(id);
        if (scheda.getIstruttore() == null
                || !scheda.getIstruttore().getId().equals(AuthenticatedActor.requireId())) {
            throw new AccessDeniedException("La scheda non appartiene all'istruttore autenticato");
        }
        return scheda;
    }

    private SchedaAllenamento requireDeletableScheda(Long id) {
        SchedaAllenamento scheda = requireScheda(id);
        if (!isAdministrator() && (scheda.getIstruttore() == null
                || !scheda.getIstruttore().getId().equals(AuthenticatedActor.requireId()))) {
            throw new AccessDeniedException("La scheda non appartiene all'istruttore autenticato");
        }
        return scheda;
    }

    private SchedaAllenamento requireVisibleScheda(Long id) {
        SchedaAllenamento scheda = requireScheda(id);
        Long actorId = AuthenticatedActor.requireId();
        if (isAdministrator()) {
            return scheda;
        }
        if (isInstructor()) {
            if (scheda.getIstruttore() == null || !scheda.getIstruttore().getId().equals(actorId)) {
                throw new EntityNotFoundException("Scheda allenamento non trovata: " + id);
            }
        } else if (!Boolean.TRUE.equals(scheda.getAttiva()) || scheda.getUtente() == null
                || !scheda.getUtente().getId().equals(actorId)) {
            throw new EntityNotFoundException("Scheda allenamento non trovata: " + id);
        }
        return scheda;
    }

    private void validateDeclaredInstructor(Long declaredId, Long actorId) {
        if (declaredId != null && !declaredId.equals(actorId)) {
            throw new AccessDeniedException("L'autore della scheda deve coincidere con l'istruttore autenticato");
        }
    }

    private boolean isInstructor() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ISTRUTTORE"));
    }

    private boolean isAdministrator() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_AMMINISTRATORE"));
    }

    private Utente requireCliente(Long id) {
        Utente utente = utenteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utente non trovato: " + id));
        if (utente.getRuolo() != Ruolo.CLIENTE) {
            throw new IllegalArgumentException("Una scheda di allenamento può appartenere solo a un cliente");
        }
        return utente;
    }

    private void validateSingleActive(Long utenteId, Boolean attiva, Long excludedId) {
        if (!Boolean.TRUE.equals(attiva)) {
            return;
        }
        boolean anotherActive = schedaRepository.findByUtenteIdAndAttivaTrueOrderByCreatedAtDesc(utenteId).stream()
                .anyMatch(scheda -> !scheda.getId().equals(excludedId));
        if (anotherActive) {
            throw new IllegalStateException("Il cliente possiede già una scheda attiva");
        }
    }

    private SchedaAllenamento toEntity(SchedaAllenamentoRequestDto request) {
        return new SchedaAllenamento(request.getTitolo(), request.getDescrizione(),
                request.getDataCreazione(), request.getAttiva(), null);
    }

    private SchedaAllenamentoResponseDto toResponseDto(SchedaAllenamento scheda) {
        SchedaAllenamentoResponseDto response = new SchedaAllenamentoResponseDto(scheda.getId(), scheda.getTitolo(),
                scheda.getDescrizione(),
                scheda.getDataCreazione(), scheda.getAttiva(),
                scheda.getUtente() == null ? null : scheda.getUtente().getId(),
                scheda.getCreatedAt(), scheda.getCreatedBy(), scheda.getUpdatedAt(), scheda.getUpdatedBy());
        response.setIstruttoreId(scheda.getIstruttore() == null ? null : scheda.getIstruttore().getId());
        return response;
    }
}
