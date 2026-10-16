package it.sdf.calisteo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.AllenamentoEsercizio;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Esercizio;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.Pagamento;
import it.sdf.calisteo.entity.PrenotazioneLezione;
import it.sdf.calisteo.entity.SchedaAllenamento;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.GiornoSettimana;
import it.sdf.calisteo.entity.enums.MetodoPagamento;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import it.sdf.calisteo.entity.enums.StatoCliente;
import it.sdf.calisteo.entity.enums.StatoPrenotazione;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.AuthRefreshSessionRepository;
import it.sdf.calisteo.repository.AllenamentoEsercizioRepository;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PagamentoRepository;
import it.sdf.calisteo.repository.EsercizioRepository;
import it.sdf.calisteo.repository.PrenotazioneLezioneRepository;
import it.sdf.calisteo.repository.SchedaAllenamentoRepository;
import it.sdf.calisteo.repository.TariffaAbbonamentoRepository;
import it.sdf.calisteo.repository.UtenteRepository;
import jakarta.servlet.http.Cookie;
import java.math.BigDecimal;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest(properties = {
        "spring.datasource.hikari.connection-init-sql=PRAGMA foreign_keys=ON",
        "spring.datasource.hikari.maximum-pool-size=4",
        "spring.datasource.url=jdbc:sqlite:./target/backend-security-tests.db?busy_timeout=10000",
        "calisteo.auth.rate-limit.auth-attempts=1000"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class IstruttoreIntegrationTests {

    private static final String PASSWORD = "Password123!";

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    private final JsonMapper objectMapper = JsonMapper.builder().build();
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired UtenteRepository users;
    @Autowired CorsoRepository courses;
    @Autowired LezioneRepository lessons;
    @Autowired SchedaAllenamentoRepository sheets;
    @Autowired PrenotazioneLezioneRepository bookings;
    @Autowired AbbonamentoRepository subscriptions;
    @Autowired TariffaAbbonamentoRepository tariffs;
    @Autowired AuthRefreshSessionRepository refreshSessions;
    @Autowired PagamentoRepository payments;
    @Autowired AllenamentoEsercizioRepository prescriptions;
    @Autowired EsercizioRepository exercises;

    private Utente admin;
    private Utente instructor;
    private Utente otherInstructor;
    private Utente client;
    private Utente otherClient;
    private Cookie csrfCookie;

    @BeforeEach
    void setUp() throws Exception {
        try (Connection connection = jdbc.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/cleanup.sql"));
        }
        admin = saveUser("admin", Ruolo.AMMINISTRATORE, StatoCliente.ATTIVO);
        instructor = saveUser("instructor", Ruolo.ISTRUTTORE, StatoCliente.ATTIVO);
        otherInstructor = saveUser("instructor-other", Ruolo.ISTRUTTORE, StatoCliente.ATTIVO);
        client = saveUser("client", Ruolo.CLIENTE, StatoCliente.ATTIVO);
        otherClient = saveUser("client-other", Ruolo.CLIENTE, StatoCliente.ATTIVO);
        csrfCookie = csrfCookie();
    }

    @Test
    void protectedRoutesRejectAnonymousAndPublicCourseProjectionIsMinimal() throws Exception {
        createCourse(instructor);
        mvc.perform(get("/api/utenti")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/corsi")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/corsi").header("Authorization", bearer(login(admin))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/pagamenti").header("Authorization", bearer(login(client))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/pubblico/corsi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Corso demo"))
                .andExpect(jsonPath("$[0].istruttoreId").doesNotExist())
                .andExpect(jsonPath("$[0].createdAt").doesNotExist())
                .andExpect(jsonPath("$[0].createdBy").doesNotExist());
    }

    @Test
    void paymentRequiresSeparateDateAndTimeAndReturnsBoth() throws Exception {
        grantSubscription(client);
        Abbonamento subscription = subscriptions.findByUtenteId(client.getId()).getFirst();
        String requestWithoutTime = """
                {"importo":10.00,"dataPagamento":"%s","metodoPagamento":"CONTANTI",
                 "abbonamentoId":%d,"tariffaAbbonamentoId":%d}
                """.formatted(LocalDate.now(), subscription.getId(),
                subscription.getTariffaAbbonamento().getId());
        Client adminAuth = login(admin);
        mvc.perform(authPost("/api/pagamenti", null, adminAuth).contentType(MediaType.APPLICATION_JSON)
                .content(requestWithoutTime)).andExpect(status().isBadRequest());

        String request = """
                {"importo":10.00,"dataPagamento":"%s","oraPagamento":"14:35",
                 "metodoPagamento":"CONTANTI","abbonamentoId":%d,"tariffaAbbonamentoId":%d}
                """.formatted(LocalDate.now(), subscription.getId(),
                subscription.getTariffaAbbonamento().getId());
        mvc.perform(authPost("/api/pagamenti", null, adminAuth).contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataPagamento").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$.oraPagamento").value("14:35:00"));

        Pagamento saved = payments.findAll().getFirst();
        assertEquals(LocalDate.now(), saved.getDataPagamento());
        assertEquals(LocalTime.of(14, 35), saved.getOraPagamento());
    }

    @Test
    void corsAllowsOnlyConfiguredOriginsAndCredentials() throws Exception {
        mvc.perform(options("/api/auth/login").header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type,x-xsrf-token"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Access-Control-Allow-Credentials", "true"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
        mvc.perform(options("/api/auth/login").header("Origin", "https://evil.example")
                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void csrfIsRequiredAndRegistrationCreatesOnlyAHashedClient() throws Exception {
        String body = """
                {"nome":"Nuovo","cognome":"Cliente","email":"New.Client@Example.com","password":"Password123!"}
                """;
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        MvcResult registration = mvc.perform(authPost("/api/auth/register", null).contentType(MediaType.APPLICATION_JSON)
                .content(body)).andExpect(status().isOk())
                .andExpect(jsonPath("$.utente.ruolo").value("CLIENTE"))
                .andExpect(jsonPath("$.utente.email").value("new.client@example.com"))
                .andExpect(jsonPath("$.utente.createdAt").exists())
                .andExpect(jsonPath("$.utente.createdBy").doesNotExist())
                .andExpect(jsonPath("$.utente.password").doesNotExist()).andReturn();
        JsonNode result = objectMapper.readTree(registration.getResponse().getContentAsString());
        Utente created = users.findByEmail("new.client@example.com").orElseThrow();
        assertEquals(Ruolo.CLIENTE, created.getRuolo());
        assertEquals(StatoCliente.SCADUTO, created.getStato());
        assertTrue(created.getCreatedAt() != null);
        assertTrue(created.getUpdatedAt() != null);
        assertNull(created.getCreatedBy());
        assertNull(created.getUpdatedBy());
        assertTrue(created.getPassword().startsWith("$2"));
        assertTrue(passwordEncoder.matches("Password123!", created.getPassword()));
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + result.path("accessToken").asText()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(created.getId()));
    }

    @Test
    void bearerMutationsDoNotNeedCsrfButCookieAuthEndpointsAndAnonymousMutationsDo() throws Exception {
        Client adminClient = login(admin);
        mvc.perform(post("/api/tariffe-abbonamento").header("Authorization", bearer(adminClient))
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome":"Senza CSRF","descrizione":"Bearer","durataMesi":1,"prezzo":10.00,"attiva":true}
                        """)).andExpect(status().isCreated());
        mvc.perform(post("/api/tariffe-abbonamento").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/refresh").cookie(adminClient.refreshCookie())
                .header("Authorization", bearer(adminClient))).andExpect(status().isForbidden());
        mvc.perform(post("/api/auth/logout").cookie(adminClient.refreshCookie())
                .header("Authorization", bearer(adminClient))).andExpect(status().isForbidden());
        mvc.perform(get("/api/utenti").header("Authorization", bearer(adminClient))).andExpect(status().isOk());
    }

    @Test
    void loginRefreshRotationReplayAndLogoutRevokeAccess() throws Exception {
        MvcResult login = mvc.perform(authPost("/api/auth/login", null).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"client@example.com","password":"Password123!"}
                        """)).andExpect(status().isOk()).andReturn();
        String firstAccess = objectMapper.readTree(login.getResponse().getContentAsString())
                .path("accessToken").asText();
        Cookie originalRefresh = login.getResponse().getCookie("refresh_token");
        assertTrue(originalRefresh.isHttpOnly());
        assertFalse(login.getResponse().getContentAsString().contains(originalRefresh.getValue()));

        MvcResult refresh = mvc.perform(authPost("/api/auth/refresh", originalRefresh))
                .andExpect(status().isOk()).andReturn();
        String rotatedAccess = objectMapper.readTree(refresh.getResponse().getContentAsString())
                .path("accessToken").asText();
        Cookie rotatedRefresh = refresh.getResponse().getCookie("refresh_token");
        assertNotEqualsToken(originalRefresh, rotatedRefresh);

        mvc.perform(authPost("/api/auth/refresh", originalRefresh)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + firstAccess))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + rotatedAccess))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevokesSessionAndClearsRefreshCookie() throws Exception {
        Client clientAuth = login(client);
        mvc.perform(authPost("/api/auth/logout", clientAuth.refreshCookie(), clientAuth))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(clientAuth)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void instructorsCanOnlyManageTheirOwnCoursesAndCannotForgeInstructorId() throws Exception {
        Client instructorAuth = login(instructor);
        Client otherAuth = login(otherInstructor);
        String courseBody = courseJson(null);
        MvcResult created = mvc.perform(authPost("/api/corsi", null, instructorAuth)
                .contentType(MediaType.APPLICATION_JSON).content(courseBody))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.istruttoreId").value(instructor.getId()))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.createdBy").value(instructor.getId()))
                .andExpect(jsonPath("$.updatedAt").exists())
                .andExpect(jsonPath("$.updatedBy").value(instructor.getId()))
                .andReturn();
        long courseId = objectMapper.readTree(created.getResponse().getContentAsString()).path("id").asLong();
        mvc.perform(authPut("/api/corsi/" + courseId, instructorAuth).contentType(MediaType.APPLICATION_JSON)
                .content(courseBody.replace("Corso API", "Corso API modificato")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdBy").value(instructor.getId()))
                .andExpect(jsonPath("$.updatedBy").value(instructor.getId()));
        mvc.perform(get("/api/corsi").header("Authorization", bearer(instructorAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(courseId));
        mvc.perform(get("/api/corsi/{id}", courseId).header("Authorization", bearer(otherAuth)))
                .andExpect(status().isForbidden());
        mvc.perform(authPost("/api/corsi", null, instructorAuth).contentType(MediaType.APPLICATION_JSON)
                .content(courseJson(otherInstructor.getId()))).andExpect(status().isForbidden());
        mvc.perform(get("/api/corsi").header("Authorization", bearer(login(client))))
                .andExpect(status().isForbidden());
    }

    @Test
    void instructorSelectorReturnsOnlyMinimalClientFields() throws Exception {
        Client instructorAuth = login(instructor);
        mvc.perform(get("/api/utenti/selettore-clienti").header("Authorization", bearer(instructorAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(client.getId()))
                .andExpect(jsonPath("$[0].nome").value("client"))
                .andExpect(jsonPath("$[0].email").doesNotExist())
                .andExpect(jsonPath("$[0].stato").doesNotExist());
        mvc.perform(get("/api/utenti/selettore-clienti").header("Authorization", bearer(login(client))))
                .andExpect(status().isForbidden());
    }

    @Test
    void clientBookingUsesAuthenticatedOwnerRequiresSubscriptionAndCancelsWithoutDeletingHistory() throws Exception {
        Lezione lesson = createLesson(instructor, LocalDate.now().plusDays(2), 1);
        Client clientAuth = login(client);
        String payload = "{\"lezioneId\":" + lesson.getId() + ",\"utenteId\":" + otherClient.getId()
                + ",\"stato\":\"PRESENTE\"}";
        MvcResult created = mvc.perform(authPost("/api/prenotazioni-lezione", null, clientAuth)
                .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isConflict()).andReturn();
        assertTrue(created.getResponse().getContentAsString().contains("abbonamento"));
        assertEquals(0, bookings.count());

        grantSubscription(client);
        MvcResult bookingResult = mvc.perform(authPost("/api/prenotazioni-lezione", null, clientAuth)
                .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.utenteId").value(client.getId()))
                .andExpect(jsonPath("$.stato").value("PRENOTATA")).andReturn();
        long bookingId = objectMapper.readTree(bookingResult.getResponse().getContentAsString())
                .path("id").asLong();
        mvc.perform(get("/api/prenotazioni-lezione").header("Authorization", bearer(clientAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(bookingId));
        mvc.perform(get("/api/prenotazioni-lezione").header("Authorization", bearer(login(otherClient))))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(authPost("/api/prenotazioni-lezione/{id}/cancella", null, clientAuth, bookingId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stato").value("CANCELLATA"));
        assertEquals(1, bookings.count());
    }

    @Test
    void deletingClientRemovesDependentsAndMakesLessonSeatBookableAgain() throws Exception {
        Lezione lesson = createLesson(instructor, LocalDate.now().plusDays(2), 1);
        grantSubscription(client);
        Abbonamento subscription = subscriptions.findByUtenteId(client.getId()).getFirst();
        payments.saveAndFlush(new Pagamento(new BigDecimal("10.00"), new BigDecimal("50.00"),
                LocalDate.now(), LocalTime.of(10, 0), MetodoPagamento.CONTANTI, null, subscription,
                subscription.getTariffaAbbonamento()));
        SchedaAllenamento sheet = saveSheet(client, instructor);
        Esercizio exercise = exercises.saveAndFlush(new Esercizio("Squat test", null, "Gambe"));
        prescriptions.saveAndFlush(new AllenamentoEsercizio(1, 3, 10, 30, null, sheet, exercise));
        Client clientAuth = login(client);
        mvc.perform(authPost("/api/prenotazioni-lezione", null, clientAuth).contentType(MediaType.APPLICATION_JSON)
                .content("{\"lezioneId\":" + lesson.getId() + "}")).andExpect(status().isCreated());

        Client adminAuth = login(admin);
        mvc.perform(get("/api/utenti/{id}/eliminazione-preview", client.getId())
                .header("Authorization", bearer(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.details[0]").value("Abbonamenti eliminati: 1"))
                .andExpect(jsonPath("$.details[1]").value("Pagamenti eliminati: 1"))
                .andExpect(jsonPath("$.details[2]").value("Prenotazioni eliminate: 1"))
                .andExpect(jsonPath("$.details[3]").value("Schede eliminate: 1"))
                .andExpect(jsonPath("$.details[4]").value("Allenamenti/esercizi eliminati: 1"));
        mvc.perform(authDelete("/api/utenti/{id}", adminAuth, client.getId()))
                .andExpect(status().isNoContent());

        assertFalse(users.existsById(client.getId()));
        assertEquals(0, subscriptions.count());
        assertEquals(0, payments.count());
        assertEquals(0, bookings.count());
        assertEquals(0, sheets.count());
        assertEquals(0, prescriptions.count());

        grantSubscription(otherClient);
        mvc.perform(authPost("/api/prenotazioni-lezione", null, login(otherClient))
                .contentType(MediaType.APPLICATION_JSON).content("{\"lezioneId\":" + lesson.getId() + "}"))
                .andExpect(status().isCreated());
        assertEquals(1, bookings.findByLezioneId(lesson.getId()).size());
    }

    @Test
    void deletingSubscriptionAllowsReplacementAndDeletingTariffRemovesItsHistory() throws Exception {
        grantSubscription(client);
        Abbonamento first = subscriptions.findByUtenteId(client.getId()).getFirst();
        TariffaAbbonamento tariff = first.getTariffaAbbonamento();
        payments.saveAndFlush(new Pagamento(new BigDecimal("10.00"), new BigDecimal("50.00"),
                LocalDate.now(), LocalTime.of(10, 0), MetodoPagamento.CONTANTI, null, first, tariff));
        Client adminAuth = login(admin);

        mvc.perform(get("/api/abbonamenti/{id}/eliminazione-preview", first.getId())
                .header("Authorization", bearer(adminAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.details[0]").value("Pagamenti eliminati: 1"));
        mvc.perform(authDelete("/api/abbonamenti/{id}", adminAuth, first.getId()))
                .andExpect(status().isNoContent());
        assertFalse(subscriptions.existsById(first.getId()));
        assertEquals(0, payments.count());

        String replacement = """
                {"utenteId":%d,"tariffaAbbonamentoId":%d,"dataInizio":"%s","dataFine":"%s","stato":"ATTIVO"}
                """.formatted(client.getId(), tariff.getId(), LocalDate.now(), LocalDate.now().plusMonths(1));
        MvcResult replacementResult = mvc.perform(authPost("/api/abbonamenti", null, adminAuth)
                .contentType(MediaType.APPLICATION_JSON).content(replacement))
                .andExpect(status().isCreated()).andReturn();
        long replacementId = objectMapper.readTree(replacementResult.getResponse().getContentAsString())
                .path("id").asLong();
        Abbonamento replacementSubscription = subscriptions.findById(replacementId).orElseThrow();
        payments.saveAndFlush(new Pagamento(new BigDecimal("5.00"), new BigDecimal("50.00"),
                LocalDate.now(), LocalTime.of(10, 0), MetodoPagamento.CONTANTI, null, replacementSubscription, tariff));

        mvc.perform(get("/api/tariffe-abbonamento/{id}/eliminazione-preview", tariff.getId())
                .header("Authorization", bearer(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.details[0]").value("Abbonamenti eliminati: 1"))
                .andExpect(jsonPath("$.details[1]").value("Pagamenti eliminati: 1"));
        mvc.perform(authDelete("/api/tariffe-abbonamento/{id}", adminAuth, tariff.getId()))
                .andExpect(status().isNoContent());
        assertFalse(tariffs.existsById(tariff.getId()));
        assertEquals(0, subscriptions.count());
        assertEquals(0, payments.count());
    }

    @Test
    void deletingInstructorOrphansAssetsForReassignmentAndProtectsAdminAccount() throws Exception {
        Client instructorAuth = login(instructor);
        MvcResult courseResult = mvc.perform(authPost("/api/corsi", null, instructorAuth)
                .contentType(MediaType.APPLICATION_JSON).content(courseJson(null, 0)))
                .andExpect(status().isCreated()).andReturn();
        long courseId = objectMapper.readTree(courseResult.getResponse().getContentAsString()).path("id").asLong();
        Corso course = courses.findById(courseId).orElseThrow();
        Lezione lesson = lessons.findByCorsoId(courseId).getFirst();
        SchedaAllenamento sheet = saveSheet(client, instructor);
        PrenotazioneLezione booking = bookings.saveAndFlush(new PrenotazioneLezione(LocalDateTime.now(),
                StatoPrenotazione.PRENOTATA, client, lesson));
        Client adminAuth = login(admin);

        mvc.perform(get("/api/utenti/{id}/eliminazione-preview", instructor.getId())
                .header("Authorization", bearer(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.details[0]").value("Corsi conservati e resi orfani: 1"))
                .andExpect(jsonPath("$.details[1]").value("Lezioni dei corsi conservate: 1"))
                .andExpect(jsonPath("$.details[3]").value("Schede conservate e rese orfane: 1"));
        mvc.perform(authDelete("/api/utenti/{id}", adminAuth, instructor.getId()))
                .andExpect(status().isNoContent());

        assertTrue(users.findById(instructor.getId()).isEmpty());
        Corso orphanedCourse = courses.findById(course.getId()).orElseThrow();
        assertNull(orphanedCourse.getIstruttore());
        assertNull(orphanedCourse.getCreatedBy());
        assertEquals(admin.getId(), orphanedCourse.getUpdatedBy());
        assertEquals(null, lessons.findById(lesson.getId()).orElseThrow().getIstruttore());
        assertEquals(null, sheets.findById(sheet.getId()).orElseThrow().getIstruttore());
        assertTrue(bookings.existsById(booking.getId()));

        mvc.perform(get("/api/da-assegnare").header("Authorization", bearer(adminAuth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.corsi[0].id").value(course.getId()))
                .andExpect(jsonPath("$.lezioni[0].id").value(lesson.getId()))
                .andExpect(jsonPath("$.schede[0].id").value(sheet.getId()));
        String assignment = "{\"istruttoreId\":" + otherInstructor.getId() + "}";
        mvc.perform(authPost("/api/da-assegnare/corsi/{id}/presa-in-carico", null, adminAuth, course.getId())
                .contentType(MediaType.APPLICATION_JSON).content(assignment)).andExpect(status().isNoContent());
        mvc.perform(authPost("/api/da-assegnare/lezioni/{id}/presa-in-carico", null, adminAuth, lesson.getId())
                .contentType(MediaType.APPLICATION_JSON).content(assignment)).andExpect(status().isNoContent());
        mvc.perform(authPost("/api/da-assegnare/schede/{id}/presa-in-carico", null, adminAuth, sheet.getId())
                .contentType(MediaType.APPLICATION_JSON).content(assignment)).andExpect(status().isNoContent());
        assertEquals(otherInstructor.getId(), courses.findById(course.getId()).orElseThrow().getIstruttore().getId());
        assertEquals(admin.getId(), courses.findById(course.getId()).orElseThrow().getUpdatedBy());
        assertEquals(otherInstructor.getId(), lessons.findById(lesson.getId()).orElseThrow().getIstruttore().getId());
        assertEquals(otherInstructor.getId(), sheets.findById(sheet.getId()).orElseThrow().getIstruttore().getId());

        mvc.perform(get("/api/utenti/{id}/eliminazione-preview", admin.getId())
                .header("Authorization", bearer(adminAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.allowed").value(false));
        mvc.perform(authDelete("/api/utenti/{id}", adminAuth, admin.getId()))
                .andExpect(status().isConflict());
        assertTrue(users.existsById(admin.getId()));
    }

    @Test
    void everyDomainEntityHasOrderedAuditColumns() {
        List<String> tables = List.of("utenti", "tariffe_abbonamento", "abbonamenti", "pagamenti",
                "corsi", "lezioni", "prenotazioni_lezione", "schede_allenamento",
                "allenamento_esercizi", "esercizi");
        List<String> expectedAuditColumns = List.of("created_at", "created_by", "updated_at", "updated_by");

        for (String table : tables) {
            List<String> auditColumns = jdbc.query("PRAGMA table_info(" + table + ")",
                    (resultSet, row) -> resultSet.getString("name")).stream()
                    .filter(expectedAuditColumns::contains).toList();
            assertEquals(expectedAuditColumns, auditColumns, table);
            assertFalse(jdbc.query("PRAGMA table_info(" + table + ")",
                    (resultSet, row) -> resultSet.getString("name")).contains("created"));
            assertFalse(jdbc.query("PRAGMA table_info(" + table + ")",
                    (resultSet, row) -> resultSet.getString("name")).contains("updated"));
        }
    }

    @Test
    void staffCanPhysicallyDeleteBookingsSheetsAndExercisesWithImpactPreviews() throws Exception {
        Lezione lesson = createLesson(instructor, LocalDate.now().plusDays(2), 2);
        SchedaAllenamento sheet = saveSheet(client, instructor);
        Esercizio exercise = exercises.saveAndFlush(new Esercizio("Panca test", null, "Petto"));
        prescriptions.saveAndFlush(new AllenamentoEsercizio(1, 3, 8, 45, null, sheet, exercise));
        PrenotazioneLezione booking = bookings.saveAndFlush(new PrenotazioneLezione(LocalDateTime.now(),
                StatoPrenotazione.PRENOTATA, client, lesson));
        Client instructorAuth = login(instructor);

        mvc.perform(get("/api/prenotazioni-lezione/{id}/eliminazione-preview", booking.getId())
                .header("Authorization", bearer(instructorAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.details[2]").value("Stato: PRENOTATA"));
        mvc.perform(authDelete("/api/prenotazioni-lezione/{id}", instructorAuth, booking.getId()))
                .andExpect(status().isNoContent());
        assertEquals(0, bookings.count());

        mvc.perform(get("/api/esercizi/{id}/eliminazione-preview", exercise.getId())
                .header("Authorization", bearer(instructorAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.details[0]").value("Schede interessate: 1"));
        mvc.perform(authDelete("/api/esercizi/{id}", instructorAuth, exercise.getId()))
                .andExpect(status().isNoContent());
        assertFalse(exercises.existsById(exercise.getId()));
        assertEquals(0, prescriptions.count());
        assertTrue(sheets.existsById(sheet.getId()));

        Esercizio replacement = exercises.saveAndFlush(new Esercizio("Rematore test", null, "Schiena"));
        prescriptions.saveAndFlush(new AllenamentoEsercizio(1, 3, 8, 45, null, sheet, replacement));
        mvc.perform(get("/api/schede-allenamento/{id}/eliminazione-preview", sheet.getId())
                .header("Authorization", bearer(instructorAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.details[0]")
                        .value("Cliente associato: client Test"));
        mvc.perform(authDelete("/api/schede-allenamento/{id}", instructorAuth, sheet.getId()))
                .andExpect(status().isNoContent());
        assertFalse(sheets.existsById(sheet.getId()));
        assertEquals(0, prescriptions.count());
    }

    @Test
    void concurrentBookingsCannotExceedCapacity() throws Exception {
        Lezione lesson = createLesson(instructor, LocalDate.now().plusDays(2), 1);
        grantSubscription(client);
        grantSubscription(otherClient);
        Client firstClient = login(client);
        Client secondClient = login(otherClient);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> bookWhenReady(firstClient, lesson.getId(), ready, start));
            var second = executor.submit(() -> bookWhenReady(secondClient, lesson.getId(), ready, start));
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();
            int firstStatus = first.get(20, TimeUnit.SECONDS);
            int secondStatus = second.get(20, TimeUnit.SECONDS);
            assertTrue((firstStatus == 201 && secondStatus == 409)
                    || (firstStatus == 409 && secondStatus == 201));
            assertEquals(1, bookings.findByLezioneId(lesson.getId()).size());
        }
    }

    @Test
    void suspendedAccountsCannotLoginOrReuseAccessToken() throws Exception {
        Client clientAuth = login(client);
        client.setStato(StatoCliente.SOSPESO);
        users.saveAndFlush(client);
        mvc.perform(get("/api/auth/me").header("Authorization", bearer(clientAuth)))
                .andExpect(status().isUnauthorized());
        mvc.perform(authPost("/api/auth/login", null).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"client@example.com","password":"Password123!"}
                        """)).andExpect(status().isUnauthorized());
    }

    @Test
    void passwordChangeAndAdminResetInvalidatePreviouslyIssuedAccessTokens() throws Exception {
        Client clientAuth = login(client);
        String oldToken = clientAuth.accessToken();
        mvc.perform(authPost("/api/auth/password", null, clientAuth).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"passwordAttuale":"Password123!","nuovaPassword":"Different123!"}
                        """)).andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + oldToken))
                .andExpect(status().isUnauthorized());
        assertTrue(passwordEncoder.matches("Different123!",
                users.findById(client.getId()).orElseThrow().getPassword()));

        Client adminAuth = login(admin);
        mvc.perform(authPost("/api/utenti/{id}/reset-password", null, adminAuth, client.getId())
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nuovaPassword":"ResetPass123!"}
                        """)).andExpect(status().isNoContent());
        assertTrue(passwordEncoder.matches("ResetPass123!",
                users.findById(client.getId()).orElseThrow().getPassword()));
    }

    @Test
    void userProfileUpdateCannotChangeEmailRoleOrPassword() throws Exception {
        Client clientAuth = login(client);
        mvc.perform(authPut("/api/profilo", clientAuth).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome":"Nome","cognome":"Aggiornato"}
                        """)).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Nome"))
                .andExpect(jsonPath("$.email").value("client@example.com"))
                .andExpect(jsonPath("$.ruolo").value("CLIENTE"));
        assertTrue(passwordEncoder.matches(PASSWORD, users.findById(client.getId()).orElseThrow().getPassword()));
        mvc.perform(get("/api/profilo/abbonamenti").header("Authorization", bearer(clientAuth)))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void demoSqlStoresBcryptHashesAndCleanupIncludesRefreshSessions() throws Exception {
        try (Connection connection = jdbc.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/cleanup.sql"));
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/populate.sql"));
        }
        Utente demo = users.findByEmail("laura.bianchi@example.com").orElseThrow();
        assertTrue(passwordEncoder.matches("DemoCalisteo2026!", demo.getPassword()));
        assertTrue(demo.getPassword().startsWith("$2"));
        try (Connection connection = jdbc.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("sql/cleanup.sql"));
        }
        assertEquals(0, users.count());
        assertEquals(0, refreshSessions.count());
    }

    private Utente saveUser(String username, Ruolo role, StatoCliente state) {
        return users.saveAndFlush(new Utente(username, "Test", username + "@example.com",
                passwordEncoder.encode(PASSWORD), role, state, LocalDate.now().minusMonths(1)));
    }

    private Corso createCourse(Utente owner) {
        LocalDate start = LocalDate.now().plusDays(2);
        Corso course = new Corso("Corso demo", "Descrizione", 10, start, start.plusDays(7),
                LocalTime.of(18, 0), LocalTime.of(19, 0), Set.of(GiornoSettimana.values()[
                        start.getDayOfWeek().getValue() - 1]), true);
        course.setIstruttore(owner);
        return courses.saveAndFlush(course);
    }

    private Lezione createLesson(Utente owner, LocalDate date, int capacity) {
        Corso course = createCourse(owner);
        return lessons.saveAndFlush(new Lezione(date, LocalTime.of(18, 0), LocalTime.of(19, 0),
                capacity, false, course));
    }

    private void grantSubscription(Utente user) {
        TariffaAbbonamento tariff = tariffs.saveAndFlush(new TariffaAbbonamento(
                "Mensile-" + user.getId(), new BigDecimal("50.00"), 1, true, "Abbonamento test"));
        subscriptions.saveAndFlush(new Abbonamento(LocalDate.now().minusDays(1),
                LocalDate.now().plusMonths(1), StatoAbbonamento.ATTIVO,
                BigDecimal.ZERO, new BigDecimal("50.00"), user, tariff));
    }

    private SchedaAllenamento saveSheet(Utente client, Utente owner) {
        SchedaAllenamento sheet = new SchedaAllenamento("Scheda test", null, LocalDate.now(), false, client);
        sheet.setIstruttore(owner);
        return sheets.saveAndFlush(sheet);
    }

    private int bookWhenReady(Client client, Long lessonId, CountDownLatch ready, CountDownLatch start)
            throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Timeout di sincronizzazione del test");
        }
        return mvc.perform(authPost("/api/prenotazioni-lezione", null, client)
                .contentType(MediaType.APPLICATION_JSON).content("{\"lezioneId\":" + lessonId + "}"))
                .andReturn().getResponse().getStatus();
    }

    private Cookie csrfCookie() throws Exception {
        MockHttpServletResponse response = mvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isNoContent()).andReturn().getResponse();
        Cookie cookie = response.getCookie("XSRF-TOKEN");
        assertTrue(cookie != null && cookie.getValue() != null && !cookie.getValue().isBlank());
        return cookie;
    }

    private Client login(Utente user) throws Exception {
        MvcResult result = mvc.perform(authPost("/api/auth/login", null).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + user.getEmail() + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return new Client(response.path("accessToken").asText(), csrfCookie(),
                result.getResponse().getCookie("refresh_token"));
    }

    private MockHttpServletRequestBuilder authPost(String path, Cookie refresh, Object... args) {
        String resolvedPath = args.length == 0 ? path : org.springframework.web.util.UriComponentsBuilder
                .fromPath(path).buildAndExpand(args).toUriString();
        MockHttpServletRequestBuilder request = post(resolvedPath)
                .cookie(csrfCookie)
                .header("X-XSRF-TOKEN", csrfCookie.getValue());
        if (refresh != null) {
            request.cookie(refresh);
        }
        return request;
    }

    private MockHttpServletRequestBuilder authPost(String path, Cookie refresh, Client client, Object... args) {
        MockHttpServletRequestBuilder request = authPost(path, refresh, args)
                .header("Authorization", bearer(client));
        return request;
    }

    private MockHttpServletRequestBuilder authPut(String path, Client client) {
        return put(path).cookie(csrfCookie).header("X-XSRF-TOKEN", csrfCookie.getValue())
                .header("Authorization", bearer(client));
    }

    private MockHttpServletRequestBuilder authDelete(String path, Client client, Object... args) {
        String resolvedPath = org.springframework.web.util.UriComponentsBuilder.fromPath(path)
                .buildAndExpand(args).toUriString();
        return delete(resolvedPath).cookie(csrfCookie).header("X-XSRF-TOKEN", csrfCookie.getValue())
                .header("Authorization", bearer(client));
    }

    private String bearer(Client client) {
        return "Bearer " + client.accessToken();
    }

    private String courseJson(Long declaredInstructorId) {
        return courseJson(declaredInstructorId, 7);
    }

    private String courseJson(Long declaredInstructorId, int durationDays) {
        LocalDate start = LocalDate.now().plusDays(2);
        String instructorField = declaredInstructorId == null ? "" : ",\"istruttoreId\":" + declaredInstructorId;
        return """
                {"nome":"Corso API","descrizione":"Test","maxPartecipanti":10,
                 "dataInizio":"%s","dataFine":"%s","oraInizio":"18:00","oraFine":"19:00",
                 "giorniSettimana":["%s"],"attivo":true%s}
                """.formatted(start, start.plusDays(durationDays), GiornoSettimana.values()[
                        start.getDayOfWeek().getValue() - 1], instructorField);
    }

    private void assertNotEqualsToken(Cookie first, Cookie second) {
        assertTrue(second != null);
        assertFalse(first.getValue().equals(second.getValue()));
    }

    private record Client(String accessToken, Cookie csrfCookie, Cookie refreshCookie) {
    }
}
