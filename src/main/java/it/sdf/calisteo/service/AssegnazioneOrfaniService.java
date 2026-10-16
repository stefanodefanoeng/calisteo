package it.sdf.calisteo.service;

import it.sdf.calisteo.dto.AssegnazioneOrfanoRequestDto;
import it.sdf.calisteo.dto.CorsoResponseDto;
import it.sdf.calisteo.dto.LezioneResponseDto;
import it.sdf.calisteo.dto.OrfaniResponseDto;
import it.sdf.calisteo.dto.SchedaAllenamentoResponseDto;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssegnazioneOrfaniService {

    private final CorsoRepository corsoRepository;
    private final LezioneRepository lezioneRepository;
    private final SchedaAllenamentoRepository schedaRepository;
    private final PrenotazioneLezioneRepository prenotazioneRepository;
    private final UtenteRepository utenteRepository;

    public AssegnazioneOrfaniService(CorsoRepository corsoRepository, LezioneRepository lezioneRepository,
            SchedaAllenamentoRepository schedaRepository, PrenotazioneLezioneRepository prenotazioneRepository,
            UtenteRepository utenteRepository) {
        this.corsoRepository = corsoRepository;
        this.lezioneRepository = lezioneRepository;
        this.schedaRepository = schedaRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.utenteRepository = utenteRepository;
    }

    @Transactional(readOnly = true)
    public OrfaniResponseDto getAll() {
        List<CorsoResponseDto> courses = corsoRepository.findByIstruttoreIsNull().stream()
                .map(this::toCourseResponse).toList();
        LocalDateTime now = LocalDateTime.now();
        List<LezioneResponseDto> lessons = lezioneRepository.findDisponibili(now.toLocalDate(), now.toLocalTime())
                .stream().map(this::toLessonResponse).toList();
        List<SchedaAllenamentoResponseDto> sheets = schedaRepository.findByIstruttoreIsNullOrderByCreatedAtDesc()
                .stream().map(this::toSheetResponse).toList();
        return new OrfaniResponseDto(courses, lessons, sheets);
    }

    @Transactional
    public void takeCourse(Long id, AssegnazioneOrfanoRequestDto request) {
        int modified = corsoRepository.assegnaOrfano(id, resolveInstructor(request), LocalDateTime.now(),
                AuthenticatedActor.requireId());
        if (modified == 0) {
            if (corsoRepository.findById(id).isEmpty()) {
                throw new EntityNotFoundException("Corso non trovato: " + id);
            }
            throw new IllegalStateException("Il corso è già stato assegnato");
        }
    }

    @Transactional
    public void takeLesson(Long id, AssegnazioneOrfanoRequestDto request) {
        LocalDateTime now = LocalDateTime.now();
        int modified = lezioneRepository.prendiInCarico(id, resolveInstructor(request),
                now.toLocalDate(), now.toLocalTime(), now, AuthenticatedActor.requireId());
        if (modified == 0) {
            if (lezioneRepository.findById(id).isEmpty()) {
                throw new EntityNotFoundException("Lezione non trovata: " + id);
            }
            throw new IllegalStateException("La lezione non è disponibile o è già stata presa in carico");
        }
    }

    @Transactional
    public void takeSheet(Long id, AssegnazioneOrfanoRequestDto request) {
        int modified = schedaRepository.assegnaOrfana(id, resolveInstructor(request), LocalDateTime.now(),
                AuthenticatedActor.requireId());
        if (modified == 0) {
            if (schedaRepository.findById(id).isEmpty()) {
                throw new EntityNotFoundException("Scheda non trovata: " + id);
            }
            throw new IllegalStateException("La scheda è già stata assegnata");
        }
    }

    private Utente resolveInstructor(AssegnazioneOrfanoRequestDto request) {
        boolean administrator = hasRole("ROLE_AMMINISTRATORE");
        Long actorId = AuthenticatedActor.requireId();
        Long instructorId = request == null ? null : request.istruttoreId();
        if (!administrator) {
            if (!hasRole("ROLE_ISTRUTTORE") || (instructorId != null && !instructorId.equals(actorId))) {
                throw new AccessDeniedException("Un istruttore può prendere in carico solo a proprio nome");
            }
            instructorId = actorId;
        } else if (instructorId == null) {
            throw new IllegalArgumentException("L'amministratore deve selezionare l'istruttore assegnatario");
        }
        Long resolvedInstructorId = instructorId;
        Utente instructor = utenteRepository.findById(resolvedInstructorId)
                .orElseThrow(() -> new EntityNotFoundException("Istruttore non trovato: " + resolvedInstructorId));
        if (instructor.getRuolo() != Ruolo.ISTRUTTORE) {
            throw new IllegalArgumentException("L'assegnatario deve avere ruolo ISTRUTTORE");
        }
        return instructor;
    }

    private boolean hasRole(String role) {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }

    private CorsoResponseDto toCourseResponse(Corso course) {
        CorsoResponseDto response = new CorsoResponseDto(course.getId(), course.getNome(), course.getDescrizione(),
                course.getMaxPartecipanti(), course.getDataInizio(), course.getDataFine(), course.getOraInizio(),
                course.getOraFine(), course.getGiorniSettimana(), course.getAttivo(),
                course.getCreatedAt(), course.getCreatedBy(), course.getUpdatedAt(), course.getUpdatedBy());
        return response;
    }

    private LezioneResponseDto toLessonResponse(Lezione lesson) {
        LezioneResponseDto response = new LezioneResponseDto(lesson.getId(), lesson.getDataLezione(),
                lesson.getOraInizio(), lesson.getOraFine(), lesson.getMaxPartecipanti(), lesson.getAnnullata(),
                lesson.getCorso().getId(), lesson.getCreatedAt(), lesson.getCreatedBy(),
                lesson.getUpdatedAt(), lesson.getUpdatedBy());
        response.setNomeCorso(lesson.getCorso().getNome());
        long occupied = prenotazioneRepository.findByLezioneId(lesson.getId()).stream()
                .filter(booking -> booking.getStato() == StatoPrenotazione.PRENOTATA
                        || booking.getStato() == StatoPrenotazione.PRESENTE)
                .count();
        response.setPostiDisponibili(Math.max(0, lesson.getMaxPartecipanti() - (int) occupied));
        return response;
    }

    private SchedaAllenamentoResponseDto toSheetResponse(SchedaAllenamento sheet) {
        return new SchedaAllenamentoResponseDto(sheet.getId(), sheet.getTitolo(), sheet.getDescrizione(),
                sheet.getDataCreazione(), sheet.getAttiva(),
                sheet.getUtente() == null ? null : sheet.getUtente().getId(),
                sheet.getCreatedAt(), sheet.getCreatedBy(), sheet.getUpdatedAt(), sheet.getUpdatedBy());
    }
}
