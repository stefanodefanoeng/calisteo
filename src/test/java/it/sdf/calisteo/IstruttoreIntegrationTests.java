package it.sdf.calisteo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import it.sdf.calisteo.dto.AbbonamentoRequestDto;
import it.sdf.calisteo.dto.CorsoRequestDto;
import it.sdf.calisteo.dto.CorsoResponseDto;
import it.sdf.calisteo.dto.IstruttoreLezioneRequestDto;
import it.sdf.calisteo.dto.LezioneRequestDto;
import it.sdf.calisteo.dto.LezioneResponseDto;
import it.sdf.calisteo.dto.PrenotazioneLezioneRequestDto;
import it.sdf.calisteo.dto.SchedaAllenamentoRequestDto;
import it.sdf.calisteo.dto.SchedaAllenamentoResponseDto;
import it.sdf.calisteo.dto.UtenteRequestDto;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.GiornoSettimana;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import it.sdf.calisteo.entity.enums.StatoCliente;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import it.sdf.calisteo.service.AbbonamentoService;
import it.sdf.calisteo.service.CorsoService;
import it.sdf.calisteo.service.IstruttoreService;
import it.sdf.calisteo.service.LezioneService;
import it.sdf.calisteo.service.PrenotazioneLezioneService;
import it.sdf.calisteo.service.SchedaAllenamentoService;
import it.sdf.calisteo.service.UtenteService;
import jakarta.persistence.EntityNotFoundException;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
        "spring.datasource.hikari.connection-init-sql=PRAGMA foreign_keys=ON",
        "spring.datasource.hikari.maximum-pool-size=4"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class IstruttoreIntegrationTests {

    @TempDir
    static Path databaseDirectory;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",
                () -> "jdbc:sqlite:" + databaseDirectory.resolve("test.db") + "?busy_timeout=10000");
    }

    @Autowired UtenteRepository utenti;
    @Autowired CorsoRepository corsi;
    @Autowired LezioneRepository lezioni;
    @Autowired SchedaAllenamentoRepository schede;
    @Autowired PrenotazioneLezioneRepository prenotazioni;
    @Autowired CorsoService corsoService;
    @Autowired LezioneService lezioneService;
    @Autowired SchedaAllenamentoService schedaService;
    @Autowired UtenteService utenteService;
    @Autowired IstruttoreService istruttoreService;
    @Autowired AbbonamentoService abbonamentoService;
    @Autowired PrenotazioneLezioneService prenotazioneService;
    @Autowired JdbcTemplate jdbc;
    @Autowired WebApplicationContext context;

    private Utente titolare;
    private Utente sostituto;
    private Utente cliente;
    private MockMvc mvc;

    @BeforeEach
    void setup() throws Exception {
        try (Connection connection = jdbc.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/cleanup.sql"));
        }
        titolare = saveUtente("titolare", Ruolo.ISTRUTTORE);
        sostituto = saveUtente("sostituto", Ruolo.ISTRUTTORE);
        cliente = saveUtente("cliente", Ruolo.CLIENTE);
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void courseCreationGeneratesLessonsWithInstructorAndExposesIds() throws Exception {
        CorsoResponseDto corso = corsoService.create(courseRequest(titolare.getId()));
        List<Lezione> generated = lezioni.findByCorsoId(corso.getId());
        assertEquals(titolare.getId(), corso.getIstruttoreId());
        assertEquals(2, generated.size());
        assertTrue(generated.stream().allMatch(l -> titolare.getId().equals(l.getIstruttore().getId())));
        assertTrue(generated.stream().allMatch(l -> !l.getAnnullata() && l.getMaxPartecipanti() == 10));
        mvc.perform(get("/api/corsi/{id}", corso.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.istruttoreId").value(titolare.getId()))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void validatesInstructorRoleAndMissingIds() {
        assertThrows(IllegalArgumentException.class, () -> corsoService.create(courseRequest(cliente.getId())));
        assertThrows(IllegalArgumentException.class, () -> corsoService.create(courseRequest(null)));
        assertThrows(EntityNotFoundException.class, () -> corsoService.create(courseRequest(Long.MAX_VALUE)));
        assertThrows(IllegalArgumentException.class, () -> istruttoreService.requireIstruttore(0L));
        assertEquals(0, corsi.count());
        assertEquals(0, lezioni.count());
    }

    @Test
    void individualLessonInheritsCourseInstructorAndUpdatePreservesSubstitute() {
        Corso corso = createCorso();
        LezioneRequestDto request = lessonRequest(corso, LocalDate.now().plusDays(3));
        LezioneResponseDto created = lezioneService.create(request);
        assertEquals(titolare.getId(), created.getIstruttoreId());
        lezioneService.rinuncia(created.getId(), instructorRequest(titolare));
        lezioneService.prendiInCarico(created.getId(), instructorRequest(sostituto));
        request.setMaxPartecipanti(12);
        assertEquals(sostituto.getId(), lezioneService.update(created.getId(), request).getIstruttoreId());
        lezioneService.rinuncia(created.getId(), instructorRequest(sostituto));
        assertNull(lezioneService.update(created.getId(), request).getIstruttoreId());
    }

    @Test
    void courseInstructorChangePreservesHistoryAvailabilitySubstitutesAndBookings() {
        Corso corso = createCorso();
        Lezione booked = saveLezione(corso, LocalDate.now().plusDays(2));
        PrenotazioneLezione booking = saveBooking(booked);
        Lezione past = saveLezione(corso, LocalDate.now().minusDays(1));
        Lezione available = saveLezione(corso, LocalDate.now().plusDays(3));
        lezioneService.rinuncia(available.getId(), instructorRequest(titolare));
        Utente terzo = saveUtente("terzo", Ruolo.ISTRUTTORE);
        Lezione replaced = saveLezione(corso, LocalDate.now().plusDays(4));
        lezioneService.rinuncia(replaced.getId(), instructorRequest(titolare));
        lezioneService.prendiInCarico(replaced.getId(), instructorRequest(terzo));
        Lezione cancelled = saveLezione(corso, LocalDate.now().plusDays(5));
        cancelled.setAnnullata(true);
        lezioni.save(cancelled);

        CorsoRequestDto update = courseRequest(sostituto.getId());
        corsoService.update(corso.getId(), update);

        assertEquals(sostituto.getId(), reload(booked).getIstruttore().getId());
        assertEquals(titolare.getId(), reload(past).getIstruttore().getId());
        assertNull(reload(available).getIstruttore());
        assertEquals(terzo.getId(), reload(replaced).getIstruttore().getId());
        assertEquals(titolare.getId(), reload(cancelled).getIstruttore().getId());
        assertEquals(StatoPrenotazione.PRENOTATA, prenotazioni.findById(booking.getId()).orElseThrow().getStato());
        assertEquals(booked.getId(), prenotazioni.findById(booking.getId()).orElseThrow().getLezione().getId());
        assertEquals(7, lezioni.findByCorsoId(corso.getId()).size());
        assertEquals(sostituto.getId(), corsoService.getById(corso.getId()).getIstruttoreId());
    }

    @Test
    void regenerationDoesNotReassignAvailableOrSubstituteLessons() {
        Corso corso = createCorso();
        List<Lezione> generated = lezioni.findByCorsoId(corso.getId());
        lezioneService.rinuncia(generated.get(0).getId(), instructorRequest(titolare));
        lezioneService.rinuncia(generated.get(1).getId(), instructorRequest(titolare));
        lezioneService.prendiInCarico(generated.get(1).getId(), instructorRequest(sostituto));
        CorsoRequestDto request = courseRequest(titolare.getId());
        request.setMaxPartecipanti(12);
        corsoService.update(corso.getId(), request);
        assertEquals(2, lezioni.findByCorsoId(corso.getId()).size());
        assertNull(reload(generated.get(0)).getIstruttore());
        assertEquals(sostituto.getId(), reload(generated.get(1)).getIstruttore().getId());
        assertEquals(12, reload(generated.get(0)).getMaxPartecipanti());
    }

    @Test
    void releaseAndTakeoverPreserveAllLessonAndBookingData() throws Exception {
        Corso corso = createCorso();
        Lezione lezione = lezioni.findByCorsoId(corso.getId()).get(0);
        PrenotazioneLezione booking = saveBooking(lezione);
        LezioneResponseDto released = lezioneService.rinuncia(lezione.getId(), instructorRequest(titolare));
        assertNull(released.getIstruttoreId());
        assertFalse(released.getAnnullata());
        assertEquals(1, lezioneService.getDisponibili().size());
        mvc.perform(get("/api/lezioni/disponibili"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(lezione.getId()));
        LezioneResponseDto taken = lezioneService.prendiInCarico(lezione.getId(), instructorRequest(sostituto));
        assertEquals(sostituto.getId(), taken.getIstruttoreId());
        assertEquals(lezione.getId(), taken.getId());
        assertEquals(lezione.getDataLezione(), taken.getDataLezione());
        assertEquals(lezione.getOraInizio(), taken.getOraInizio());
        assertEquals(lezione.getOraFine(), taken.getOraFine());
        assertEquals(lezione.getMaxPartecipanti(), taken.getMaxPartecipanti());
        assertEquals(corso.getId(), taken.getCorsoId());
        assertEquals(StatoPrenotazione.PRENOTATA, prenotazioni.findById(booking.getId()).orElseThrow().getStato());
        assertTrue(lezioneService.getDisponibili().isEmpty());
        assertThrows(IllegalStateException.class,
                () -> lezioneService.prendiInCarico(lezione.getId(), instructorRequest(titolare)));
    }

    @Test
    void releaseAndTakeoverRejectWrongOwnerRoleAndUnknownResources() {
        Lezione lezione = lezioni.findByCorsoId(createCorso().getId()).get(0);
        assertThrows(IllegalStateException.class,
                () -> lezioneService.rinuncia(lezione.getId(), instructorRequest(sostituto)));
        assertThrows(IllegalArgumentException.class,
                () -> lezioneService.rinuncia(lezione.getId(), instructorRequest(cliente)));
        assertThrows(EntityNotFoundException.class,
                () -> lezioneService.rinuncia(Long.MAX_VALUE, instructorRequest(titolare)));
        lezioneService.rinuncia(lezione.getId(), instructorRequest(titolare));
        assertThrows(IllegalArgumentException.class,
                () -> lezioneService.prendiInCarico(lezione.getId(), instructorRequest(cliente)));
        IstruttoreLezioneRequestDto missing = new IstruttoreLezioneRequestDto();
        missing.setIstruttoreId(Long.MAX_VALUE);
        assertThrows(EntityNotFoundException.class, () -> lezioneService.prendiInCarico(lezione.getId(), missing));
        assertThrows(IllegalArgumentException.class, () -> lezioneService.prendiInCarico(lezione.getId(), null));
        assertNull(reload(lezione).getIstruttore());
    }

    @Test
    void releaseAndTakeoverRejectCancelledAndStartedLessons() {
        Corso corso = createCorso();
        for (Lezione lezione : List.of(saveLezione(corso, LocalDate.now().minusDays(1)),
                saveLezione(corso, LocalDate.now()))) {
            lezione.setOraInizio(LocalTime.MIN);
            Lezione started = lezioni.save(lezione);
            assertThrows(IllegalStateException.class,
                    () -> lezioneService.rinuncia(started.getId(), instructorRequest(titolare)));
            started.setIstruttore(null);
            Lezione unassigned = lezioni.save(started);
            assertThrows(IllegalStateException.class,
                    () -> lezioneService.prendiInCarico(unassigned.getId(), instructorRequest(sostituto)));
        }
        Lezione cancelled = saveLezione(corso, LocalDate.now().plusDays(3));
        cancelled.setAnnullata(true);
        Lezione savedCancelled = lezioni.save(cancelled);
        assertThrows(IllegalStateException.class,
                () -> lezioneService.rinuncia(savedCancelled.getId(), instructorRequest(titolare)));
        savedCancelled.setIstruttore(null);
        Lezione unassignedCancelled = lezioni.save(savedCancelled);
        assertThrows(IllegalStateException.class,
                () -> lezioneService.prendiInCarico(unassignedCancelled.getId(), instructorRequest(sostituto)));
        assertTrue(lezioneService.getDisponibili().isEmpty());
    }

    @Test
    void concurrentTakeoversHaveExactlyOneWinner() throws Exception {
        Lezione lezione = lezioni.findByCorsoId(createCorso().getId()).get(0);
        lezioneService.rinuncia(lezione.getId(), instructorRequest(titolare));
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> takeoverWhenReady(lezione.getId(), titolare, ready, start));
            var second = executor.submit(() -> takeoverWhenReady(lezione.getId(), sostituto, ready, start));
            try {
                assertTrue(ready.await(10, TimeUnit.SECONDS));
            } finally {
                start.countDown();
            }
            boolean firstWon = first.get(20, TimeUnit.SECONDS);
            boolean secondWon = second.get(20, TimeUnit.SECONDS);
            assertNotEquals(firstWon, secondWon);
            assertEquals(firstWon ? titolare.getId() : sostituto.getId(), reload(lezione).getIstruttore().getId());
        }
    }

    @Test
    void staleCrudUpdateCannotOverwriteTakeover() {
        Lezione stale = lezioni.findByCorsoId(createCorso().getId()).get(0);
        lezioneService.rinuncia(stale.getId(), instructorRequest(titolare));
        lezioneService.prendiInCarico(stale.getId(), instructorRequest(sostituto));
        stale.setMaxPartecipanti(15);
        assertThrows(org.springframework.dao.OptimisticLockingFailureException.class, () -> lezioni.save(stale));
        assertEquals(sostituto.getId(), reload(stale).getIstruttore().getId());
    }

    @Test
    void upcomingLessonTodayCanBeReleasedAndTakenOver() {
        Corso corso = createCorso();
        LocalDateTime inizio = LocalDateTime.now().plusMinutes(10);
        Lezione lezione = new Lezione(inizio.toLocalDate(), inizio.toLocalTime(),
                LocalTime.MAX, 10, false, corso);
        Lezione saved = lezioni.save(lezione);
        lezioneService.rinuncia(saved.getId(), instructorRequest(titolare));
        assertTrue(lezioneService.getDisponibili().stream().anyMatch(l -> l.getId().equals(saved.getId())));
        assertEquals(sostituto.getId(),
                lezioneService.prendiInCarico(saved.getId(), instructorRequest(sostituto)).getIstruttoreId());
    }

    @Test
    void instructorsCannotUseClientBookingOrSubscriptionFlows() {
        Lezione lezione = lezioni.findByCorsoId(createCorso().getId()).get(0);
        PrenotazioneLezioneRequestDto booking = new PrenotazioneLezioneRequestDto(LocalDateTime.now(),
                StatoPrenotazione.PRENOTATA, titolare.getId(), lezione.getId());
        assertThrows(IllegalArgumentException.class, () -> prenotazioneService.create(booking));
        AbbonamentoRequestDto subscription = new AbbonamentoRequestDto(LocalDate.now(),
                LocalDate.now().plusMonths(1), StatoAbbonamento.ATTIVO, null, null, titolare.getId(), 1L);
        assertThrows(IllegalArgumentException.class, () -> abbonamentoService.create(subscription));
        booking.setUtenteId(cliente.getId());
        assertEquals(cliente.getId(), prenotazioneService.create(booking).getUtenteId());
        assertThrows(IllegalStateException.class,
                () -> utenteService.update(cliente.getId(), userRequest(cliente, Ruolo.ISTRUTTORE)));
    }

    @Test
    void restCreatesInstructorAndDraftAndAssignsClient() throws Exception {
        String newInstructor = """
                {"nome":"Nuovo","cognome":"Istruttore","email":"nuovo@example.com","password":"Password123!",
                 "ruolo":"ISTRUTTORE","stato":"ATTIVO","dataRegistrazione":"%s"}
                """.formatted(LocalDate.now());
        mvc.perform(post("/api/utenti").contentType(MediaType.APPLICATION_JSON).content(newInstructor))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.ruolo").value("ISTRUTTORE"))
                .andExpect(jsonPath("$.password").doesNotExist());
        String draft = """
                {"titolo":"Bozza API","dataCreazione":"%s","attiva":false,"istruttoreId":%d}
                """.formatted(LocalDate.now(), titolare.getId());
        mvc.perform(post("/api/schede-allenamento").contentType(MediaType.APPLICATION_JSON).content(draft))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.utenteId").doesNotExist())
                .andExpect(jsonPath("$.istruttoreId").value(titolare.getId()));
        Long sheetId = schede.findAll().get(0).getId();
        String assigned = """
                {"titolo":"Scheda API","dataCreazione":"%s","attiva":true,"istruttoreId":%d,"utenteId":%d}
                """.formatted(LocalDate.now(), titolare.getId(), cliente.getId());
        mvc.perform(put("/api/schede-allenamento/{id}", sheetId)
                .contentType(MediaType.APPLICATION_JSON).content(assigned))
                .andExpect(status().isOk()).andExpect(jsonPath("$.utenteId").value(cliente.getId()))
                .andExpect(jsonPath("$.istruttoreId").value(titolare.getId()))
                .andExpect(jsonPath("$.attiva").value(true));
        String activeDraft = """
                {"titolo":"Bozza API","dataCreazione":"%s","attiva":true,"istruttoreId":%d}
                """.formatted(LocalDate.now(), titolare.getId());
        mvc.perform(post("/api/schede-allenamento").contentType(MediaType.APPLICATION_JSON).content(activeDraft))
                .andExpect(status().isBadRequest());
    }

    @Test
    void draftCanBeAssignedAndActivatedWithoutChangingAuthor() throws Exception {
        SchedaAllenamentoRequestDto draftRequest = sheetRequest(null, false);
        SchedaAllenamentoResponseDto draft = schedaService.create(draftRequest);
        assertNull(draft.getUtenteId());
        assertFalse(draft.getAttiva());
        assertEquals(titolare.getId(), draft.getIstruttoreId());
        draftRequest.setUtenteId(cliente.getId());
        draftRequest.setAttiva(true);
        SchedaAllenamentoResponseDto assigned = schedaService.update(draft.getId(), draftRequest);
        assertEquals(cliente.getId(), assigned.getUtenteId());
        assertEquals(titolare.getId(), assigned.getIstruttoreId());
        assertTrue(assigned.getAttiva());
        mvc.perform(get("/api/schede-allenamento/{id}", assigned.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.utenteId").value(cliente.getId()))
                .andExpect(jsonPath("$.istruttoreId").value(titolare.getId()));
        draftRequest.setIstruttoreId(sostituto.getId());
        assertThrows(IllegalArgumentException.class, () -> schedaService.update(draft.getId(), draftRequest));
        assertEquals(titolare.getId(), schede.findById(draft.getId()).orElseThrow().getIstruttore().getId());
    }

    @Test
    void validatesDraftClientAuthorAndSingleActiveSheet() {
        assertThrows(IllegalArgumentException.class, () -> schedaService.create(sheetRequest(null, true)));
        assertThrows(IllegalArgumentException.class, () -> schedaService.create(sheetRequest(sostituto.getId(), false)));
        SchedaAllenamentoRequestDto wrongAuthor = sheetRequest(null, false);
        wrongAuthor.setIstruttoreId(cliente.getId());
        assertThrows(IllegalArgumentException.class, () -> schedaService.create(wrongAuthor));
        wrongAuthor.setIstruttoreId(null);
        assertThrows(IllegalArgumentException.class, () -> schedaService.create(wrongAuthor));
        schedaService.create(sheetRequest(cliente.getId(), true));
        assertThrows(IllegalStateException.class, () -> schedaService.create(sheetRequest(cliente.getId(), true)));
        SchedaAllenamentoResponseDto draft = schedaService.create(sheetRequest(null, false));
        assertThrows(IllegalStateException.class,
                () -> schedaService.update(draft.getId(), sheetRequest(cliente.getId(), true)));
        assertNull(schede.findById(draft.getId()).orElseThrow().getUtente());
    }

    @Test
    void blocksRoleChangesAndDeletionForReferencedUsers() {
        createCorso();
        assertThrows(IllegalStateException.class, () -> utenteService.delete(titolare.getId()));
        assertThrows(IllegalStateException.class,
                () -> utenteService.update(titolare.getId(), userRequest(titolare, Ruolo.CLIENTE)));
        schedaService.create(sheetRequest(cliente.getId(), false));
        assertThrows(IllegalStateException.class, () -> utenteService.delete(cliente.getId()));
        assertThrows(IllegalStateException.class,
                () -> utenteService.update(cliente.getId(), userRequest(cliente, Ruolo.ISTRUTTORE)));
        assertEquals(Ruolo.ISTRUTTORE,
                utenteService.update(titolare.getId(), userRequest(titolare, Ruolo.ISTRUTTORE)).getRuolo());
        assertEquals(Ruolo.CLIENTE,
                utenteService.update(sostituto.getId(), userRequest(sostituto, Ruolo.CLIENTE)).getRuolo());
        utenteService.delete(sostituto.getId());
        assertFalse(utenti.existsById(sostituto.getId()));
    }

    @Test
    void authorReferenceAndSubstituteReferenceAlsoPreventRoleChanges() {
        SchedaAllenamentoRequestDto request = sheetRequest(null, false);
        request.setIstruttoreId(sostituto.getId());
        schedaService.create(request);
        assertThrows(IllegalStateException.class, () -> utenteService.delete(sostituto.getId()));
        assertThrows(IllegalStateException.class,
                () -> utenteService.update(sostituto.getId(), userRequest(sostituto, Ruolo.AMMINISTRATORE)));
        Utente terzo = saveUtente("terzo", Ruolo.ISTRUTTORE);
        Lezione lezione = lezioni.findByCorsoId(createCorso().getId()).get(0);
        lezioneService.rinuncia(lezione.getId(), instructorRequest(titolare));
        lezioneService.prendiInCarico(lezione.getId(), instructorRequest(terzo));
        assertThrows(IllegalStateException.class, () -> utenteService.delete(terzo.getId()));
        assertThrows(IllegalStateException.class,
                () -> utenteService.update(terzo.getId(), userRequest(terzo, Ruolo.CLIENTE)));
    }

    @Test
    void restEndpointsValidateInputAndReturnExplicitConflicts() throws Exception {
        Lezione lezione = lezioni.findByCorsoId(createCorso().getId()).get(0);
        mvc.perform(post("/api/lezioni/{id}/rinuncia", lezione.getId())
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.validationErrors.istruttoreId").exists());
        mvc.perform(post("/api/lezioni/{id}/rinuncia", lezione.getId())
                .contentType(MediaType.APPLICATION_JSON).content(instructorJson(sostituto)))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/lezioni/{id}/rinuncia", lezione.getId())
                .contentType(MediaType.APPLICATION_JSON).content(instructorJson(titolare)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.istruttoreId").doesNotExist())
                .andExpect(jsonPath("$.annullata").value(false));
        mvc.perform(post("/api/lezioni/{id}/presa-in-carico", lezione.getId())
                .contentType(MediaType.APPLICATION_JSON).content(instructorJson(cliente)))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/lezioni/{id}/presa-in-carico", lezione.getId())
                .contentType(MediaType.APPLICATION_JSON).content(instructorJson(sostituto)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.istruttoreId").value(sostituto.getId()));
        mvc.perform(post("/api/lezioni/{id}/presa-in-carico", lezione.getId())
                .contentType(MediaType.APPLICATION_JSON).content(instructorJson(titolare)))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/lezioni/{id}/rinuncia", Long.MAX_VALUE)
                .contentType(MediaType.APPLICATION_JSON).content(instructorJson(titolare)))
                .andExpect(status().isNotFound());
    }

    @Test
    void demoSeedAndCleanupWorkWithNewSchemaAndForeignKeys() throws Exception {
        try (Connection connection = jdbc.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/cleanup.sql"));
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/populate.sql"));
        }
        assertEquals(2, utenti.findAll().stream().filter(u -> u.getRuolo() == Ruolo.ISTRUTTORE).count());
        assertEquals(3, corsoService.getAll().size());
        assertEquals(1, lezioneService.getDisponibili().size());
        assertNull(lezioneService.getById(2L).getIstruttoreId());
        assertEquals(2, prenotazioni.findByLezioneId(2L).size());
        assertNull(schedaService.getById(4L).getUtenteId());
        assertFalse(schedaService.getById(4L).getAttiva());
        assertTrue(schedaService.getAll().stream().allMatch(s -> s.getIstruttoreId() != null));
        SchedaAllenamentoResponseDto existing = schedaService.getById(1L);
        SchedaAllenamentoRequestDto update = new SchedaAllenamentoRequestDto("Titolo aggiornato",
                existing.getDescrizione(), existing.getDataCreazione(), existing.getAttiva(), existing.getUtenteId());
        update.setIstruttoreId(existing.getIstruttoreId());
        assertEquals(existing.getIstruttoreId(), schedaService.update(1L, update).getIstruttoreId());
        assertEquals(3, jdbc.queryForObject(
                "select count(*) from allenamento_esercizi where scheda_allenamento_id = 1", Integer.class));
        try (Connection connection = jdbc.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/cleanup.sql"));
        }
        assertEquals(0, utenti.count());
        assertEquals(0, corsi.count());
        assertEquals(0, lezioni.count());
        assertEquals(0, schede.count());
    }

    private boolean takeoverWhenReady(Long id, Utente istruttore, CountDownLatch ready, CountDownLatch start)
            throws InterruptedException {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Timeout di sincronizzazione del test");
        }
        try {
            lezioneService.prendiInCarico(id, instructorRequest(istruttore));
            return true;
        } catch (IllegalStateException conflict) {
            return false;
        }
    }

    private Utente saveUtente(String nome, Ruolo ruolo) {
        return utenti.save(new Utente(nome, "Test", nome + "@example.com", "Password123!",
                ruolo, StatoCliente.ATTIVO, LocalDate.now().minusMonths(1)));
    }

    private CorsoRequestDto courseRequest(Long istruttoreId) {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        GiornoSettimana weekday = GiornoSettimana.values()[tomorrow.getDayOfWeek().getValue() - 1];
        CorsoRequestDto request = new CorsoRequestDto("Corso test", "Descrizione", 10,
                tomorrow, tomorrow.plusDays(7), LocalTime.of(18, 0), LocalTime.of(19, 0),
                Set.of(weekday), true);
        request.setIstruttoreId(istruttoreId);
        return request;
    }

    private Corso createCorso() {
        return corsi.findById(corsoService.create(courseRequest(titolare.getId())).getId()).orElseThrow();
    }

    private Lezione saveLezione(Corso corso, LocalDate date) {
        return lezioni.save(new Lezione(date, LocalTime.of(18, 0), LocalTime.of(19, 0), 10, false, corso));
    }

    private Lezione reload(Lezione lezione) {
        return lezioni.findById(lezione.getId()).orElseThrow();
    }

    private LezioneRequestDto lessonRequest(Corso corso, LocalDate date) {
        return new LezioneRequestDto(date, LocalTime.of(18, 0), LocalTime.of(19, 0), 10, false, corso.getId());
    }

    private PrenotazioneLezione saveBooking(Lezione lezione) {
        return prenotazioni.save(new PrenotazioneLezione(LocalDateTime.now(),
                StatoPrenotazione.PRENOTATA, cliente, lezione));
    }

    private IstruttoreLezioneRequestDto instructorRequest(Utente istruttore) {
        IstruttoreLezioneRequestDto request = new IstruttoreLezioneRequestDto();
        request.setIstruttoreId(istruttore.getId());
        return request;
    }

    private String instructorJson(Utente istruttore) {
        return "{\"istruttoreId\":" + istruttore.getId() + "}";
    }

    private SchedaAllenamentoRequestDto sheetRequest(Long clienteId, boolean attiva) {
        SchedaAllenamentoRequestDto request = new SchedaAllenamentoRequestDto(
                "Scheda test", "Descrizione", LocalDate.now(), attiva, clienteId);
        request.setIstruttoreId(titolare.getId());
        return request;
    }

    private UtenteRequestDto userRequest(Utente utente, Ruolo ruolo) {
        return new UtenteRequestDto(utente.getNome(), utente.getCognome(), utente.getEmail(),
                utente.getPassword(), ruolo, utente.getStato(), utente.getDataRegistrazione());
    }
}
