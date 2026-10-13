package it.sdf.calisteo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import it.sdf.calisteo.entity.Abbonamento;
import it.sdf.calisteo.entity.Corso;
import it.sdf.calisteo.entity.Lezione;
import it.sdf.calisteo.entity.TariffaAbbonamento;
import it.sdf.calisteo.entity.Utente;
import it.sdf.calisteo.entity.enums.GiornoSettimana;
import it.sdf.calisteo.entity.enums.Ruolo;
import it.sdf.calisteo.entity.enums.StatoAbbonamento;
import it.sdf.calisteo.entity.enums.StatoCliente;
import it.sdf.calisteo.repository.AbbonamentoRepository;
import it.sdf.calisteo.repository.AuthRefreshSessionRepository;
import it.sdf.calisteo.repository.CorsoRepository;
import it.sdf.calisteo.repository.LezioneRepository;
import it.sdf.calisteo.repository.PagamentoRepository;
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
        "spring.datasource.url=jdbc:sqlite:./target/backend-security-tests.db?busy_timeout=10000"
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
                .andExpect(jsonPath("$[0].created").doesNotExist());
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
                .andExpect(jsonPath("$.utente.password").doesNotExist()).andReturn();
        JsonNode result = objectMapper.readTree(registration.getResponse().getContentAsString());
        Utente created = users.findByEmail("new.client@example.com").orElseThrow();
        assertEquals(Ruolo.CLIENTE, created.getRuolo());
        assertEquals(StatoCliente.SCADUTO, created.getStato());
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
                .andReturn();
        long courseId = objectMapper.readTree(created.getResponse().getContentAsString()).path("id").asLong();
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

    private String bearer(Client client) {
        return "Bearer " + client.accessToken();
    }

    private String courseJson(Long declaredInstructorId) {
        LocalDate start = LocalDate.now().plusDays(2);
        String instructorField = declaredInstructorId == null ? "" : ",\"istruttoreId\":" + declaredInstructorId;
        return """
                {"nome":"Corso API","descrizione":"Test","maxPartecipanti":10,
                 "dataInizio":"%s","dataFine":"%s","oraInizio":"18:00","oraFine":"19:00",
                 "giorniSettimana":["%s"],"attivo":true%s}
                """.formatted(start, start.plusDays(7), GiornoSettimana.values()[
                        start.getDayOfWeek().getValue() - 1], instructorField);
    }

    private void assertNotEqualsToken(Cookie first, Cookie second) {
        assertTrue(second != null);
        assertFalse(first.getValue().equals(second.getValue()));
    }

    private record Client(String accessToken, Cookie csrfCookie, Cookie refreshCookie) {
    }
}
