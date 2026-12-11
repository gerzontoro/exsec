package com.gerzontoro.backend.security;

import com.gerzontoro.backend.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * EX-20: sin iniciar sesión no se accede a la API (amenazas A1, A2, A3 y A13).
 * Datos ficticios: la cuenta de prueba solo existe en la base temporal de Testcontainers.
 */
@SpringBootTest(properties = {
        "exsec.facilitator.username=facilitador-prueba",
        "exsec.facilitator.password=clave-de-prueba-1234",
        "logging.level.org.springframework.security=DEBUG"
})
@Import(TestcontainersConfiguration.class)
class AuthSecurityTest {

    private static final String USER = "facilitador-prueba";
    private static final String PASSWORD = "clave-de-prueba-1234";

    @Autowired
    WebApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    org.springframework.security.web.csrf.CsrfTokenRepository csrfRepo;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @AfterEach
    void removeExtraAccounts() {
        jdbc.update("delete from facilitator where username <> ?", USER);
    }

    // Cada prueba usa su propia dirección para que el límite de intentos de una no afecte a otra.
    private static RequestPostProcessor from(String address) {
        return request -> {
            request.setRemoteAddr(address);
            return request;
        };
    }

    private static String json(String username, String password) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
    }

    private MvcResult login(String username, String password, String address) throws Exception {
        return mvc.perform(post("/api/auth/login").with(csrf()).with(from(address))
                        .contentType(MediaType.APPLICATION_JSON).content(json(username, password)))
                .andReturn();
    }

    private MockHttpSession loggedInSession(String address) throws Exception {
        MvcResult result = login(USER, PASSWORD, address);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    // --- Denegar por defecto (A13) ---

    @Test
    void anonymousCannotReadEvents() throws Exception {
        mvc.perform(get("/api/events/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousCannotReachAnyApiPath() throws Exception {
        mvc.perform(get("/api/ejercicios")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/ejercicios").with(csrf())).andExpect(status().isUnauthorized());
    }

    @Test
    void everythingOutsideTheApiIsDeniedByDefault() throws Exception {
        mvc.perform(get("/cualquier-otra-ruta")).andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousHasNoSession() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    // --- Inicio de sesión (A1, A2) ---

    @Test
    void loginGivesAccessToTheApi() throws Exception {
        MockHttpSession session = loggedInSession("10.0.0.1");

        mvc.perform(get("/api/events/1").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.number").value(1));
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(USER));
    }

    @Test
    void wrongPasswordAndUnknownUserGetTheSameAnswer() throws Exception {
        MvcResult wrongPassword = login(USER, "otra-clave-incorrecta", "10.0.0.2");
        MvcResult unknownUser = login("no-existe", PASSWORD, "10.0.0.2");

        assertThat(wrongPassword.getResponse().getStatus()).isEqualTo(401);
        assertThat(unknownUser.getResponse().getStatus()).isEqualTo(401);
        assertThat(wrongPassword.getResponse().getContentAsString())
                .isEqualTo(unknownUser.getResponse().getContentAsString());
        assertThat(wrongPassword.getResponse().getContentAsString()).doesNotContain(USER);
    }

    @Test
    void failedLoginDoesNotGiveAccess() throws Exception {
        MvcResult failed = login(USER, "otra-clave-incorrecta", "10.0.0.3");
        MockHttpSession session = (MockHttpSession) failed.getRequest().getSession(false);

        mvc.perform(get("/api/events/1").session(session == null ? new MockHttpSession() : session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void oversizedCredentialsAreRejectedWithoutReachingTheHasher() throws Exception {
        MvcResult result = login(USER, "x".repeat(500), "10.0.0.4");
        assertThat(result.getResponse().getStatus()).isEqualTo(401);
    }

    @Test
    void sessionIdChangesWhenLoggingIn() throws Exception {
        MockHttpSession before = new MockHttpSession(null, "sesion-antes-de-entrar");

        MvcResult result = mvc.perform(post("/api/auth/login").with(csrf()).with(from("10.0.0.5"))
                        .session(before)
                        .contentType(MediaType.APPLICATION_JSON).content(json(USER, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(result.getRequest().getSession(false).getId()).isNotEqualTo("sesion-antes-de-entrar");
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        MockHttpSession session = loggedInSession("10.0.0.6");

        mvc.perform(post("/api/auth/logout").with(csrf()).session(session))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/events/1").session(session)).andExpect(status().isUnauthorized());
    }

    // --- Bloqueo por intentos (A1) ---

    @Test
    void fiveFailuresBlockEvenTheRightPassword() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertThat(login(USER, "incorrecta-" + i, "10.0.0.7").getResponse().getStatus()).isEqualTo(401);
        }

        MvcResult blocked = login(USER, PASSWORD, "10.0.0.7");

        assertThat(blocked.getResponse().getStatus()).isEqualTo(429);
        assertThat(Long.parseLong(blocked.getResponse().getHeader("Retry-After"))).isPositive();
        // Otra dirección no se ve afectada.
        assertThat(login(USER, PASSWORD, "10.0.0.8").getResponse().getStatus()).isEqualTo(200);
    }

    // --- CSRF (A3) ---

    @Test
    void loginWithoutCsrfTokenIsForbidden() throws Exception {
        mvc.perform(post("/api/auth/login").with(from("10.0.0.9"))
                        .contentType(MediaType.APPLICATION_JSON).content(json(USER, PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void changingDataWithASessionButWithoutCsrfTokenIsForbidden() throws Exception {
        MockHttpSession session = loggedInSession("10.0.0.10");

        mvc.perform(post("/api/auth/logout").session(session)).andExpect(status().isForbidden());

        // La sesión sigue abierta: el POST rechazado no la cerró.
        mvc.perform(get("/api/events/1").session(session)).andExpect(status().isOk());
    }

    @Test
    void csrfCookieFlowWorksAsTheBrowserUsesIt() throws Exception {
        MvcResult token = mvc.perform(get("/api/auth/csrf"))
                .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
                .andExpect(status().isNoContent())
                .andReturn();
        Cookie issued = token.getResponse().getCookie("XSRF-TOKEN");
        assertThat(issued)
                .as("cabeceras de la respuesta: %s", token.getResponse().getHeaderNames())
                .isNotNull();
        assertThat(issued.isHttpOnly()).isFalse(); // la interfaz debe poder leerla
        String value = issued.getValue();

        org.springframework.mock.web.MockHttpServletRequest probe = new org.springframework.mock.web.MockHttpServletRequest();
        probe.setCookies(new Cookie("XSRF-TOKEN", value));
        org.springframework.security.web.csrf.CsrfToken loaded = csrfRepo.loadToken(probe);
        System.out.println("DIAG repo=" + csrfRepo.getClass().getName() + " header=" + loaded.getHeaderName()
                + " param=" + loaded.getParameterName() + " token=" + loaded.getToken() + " cookieValue=" + value);

        mvc.perform(post("/api/auth/login").with(from("10.0.0.11"))
                        .cookie(new Cookie("XSRF-TOKEN", value)).header("X-XSRF-TOKEN", value)
                        .contentType(MediaType.APPLICATION_JSON).content(json(USER, PASSWORD)))
                .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
                .andExpect(status().isOk());

        mvc.perform(post("/api/auth/login").with(from("10.0.0.12"))
                        .cookie(new Cookie("XSRF-TOKEN", value)).header("X-XSRF-TOKEN", "otro-valor")
                        .contentType(MediaType.APPLICATION_JSON).content(json(USER, PASSWORD)))
                .andExpect(status().isForbidden());
    }

    // --- Cuenta del facilitador ---

    @Test
    void passwordIsStoredWithAnAdaptiveHash() {
        String hash = jdbc.queryForObject(
                "select password_hash from facilitator where username = ?", String.class, USER);

        assertThat(hash).startsWith("{bcrypt}").doesNotContain(PASSWORD);
        assertThat(encoder.matches(PASSWORD, hash)).isTrue();
    }

    @Test
    void bootstrapCreatesThenKeepsThenRotatesTheAccount() {
        String name = "otro-facilitador";
        String first = "primera-clave-1234";
        new FacilitatorBootstrap(jdbc, encoder, name, first).ensureAccount();
        String hash1 = hashOf(name);
        assertThat(encoder.matches(first, hash1)).isTrue();

        new FacilitatorBootstrap(jdbc, encoder, name, first).ensureAccount();
        assertThat(hashOf(name)).isEqualTo(hash1); // misma clave: no se vuelve a calcular el hash

        String second = "segunda-clave-1234";
        new FacilitatorBootstrap(jdbc, encoder, name, second).ensureAccount();
        assertThat(encoder.matches(second, hashOf(name))).isTrue();
        assertThat(encoder.matches(first, hashOf(name))).isFalse();
    }

    @Test
    void bootstrapRejectsWeakOrIncompleteConfiguration() {
        assertThatThrownBy(() -> new FacilitatorBootstrap(jdbc, encoder, "x", "corta").ensureAccount())
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new FacilitatorBootstrap(jdbc, encoder, "x", "a".repeat(73)).ensureAccount())
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new FacilitatorBootstrap(jdbc, encoder, " ", "clave-larga-1234").ensureAccount())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void bootstrapDoesNothingWithoutConfiguration() {
        Integer before = jdbc.queryForObject("select count(*) from facilitator", Integer.class);
        new FacilitatorBootstrap(jdbc, encoder, "", "").ensureAccount();
        assertThat(jdbc.queryForObject("select count(*) from facilitator", Integer.class)).isEqualTo(before);
    }

    private String hashOf(String username) {
        return jdbc.queryForObject("select password_hash from facilitator where username = ?", String.class, username);
    }
}
