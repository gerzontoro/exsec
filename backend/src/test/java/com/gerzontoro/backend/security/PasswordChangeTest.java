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
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EX-30: cambio de contraseña (ASVS V6.2) y su relación con la variable de entorno. */
@SpringBootTest(properties = {
        "exsec.facilitator.username=facilitador-clave",
        "exsec.facilitator.password=clave-de-prueba-1234"
})
@Import(TestcontainersConfiguration.class)
class PasswordChangeTest {

    private static final String USER = "facilitador-clave";
    private static final String PASSWORD = "clave-de-prueba-1234";
    private static final String NEW_PASSWORD = "otra-frase-ficticia-9876";
    private static final String CSRF = "__Host-XSRF-TOKEN";

    @Autowired
    WebApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    LoginAttemptLimiter limiter;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @AfterEach
    void restoreAccounts() {
        // El bloqueo es por cuenta: sin esto, una prueba que lo activa afectaría a las siguientes.
        limiter.recordSuccess("password:" + USER);
        jdbc.update("delete from facilitator where username <> ?", USER);
        jdbc.update("update facilitator set password_hash = ? where username = ?", encoder.encode(PASSWORD), USER);
    }

    private static RequestPostProcessor from(String address) {
        return request -> {
            request.setRemoteAddr(address);
            return request;
        };
    }

    private static RequestPostProcessor csrfPair() {
        return request -> {
            request.setCookies(new Cookie(CSRF, "token-de-prueba"));
            request.addHeader("X-XSRF-TOKEN", "token-de-prueba");
            return request;
        };
    }

    private int login(String username, String password, String address) throws Exception {
        return attempt(username, password, address).getResponse().getStatus();
    }

    private MvcResult attempt(String username, String password, String address) throws Exception {
        return mvc.perform(post("/api/auth/login").with(csrfPair()).with(from(address))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andReturn();
    }

    private MockHttpSession session(String username, String password, String address) throws Exception {
        MvcResult result = attempt(username, password, address);
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private MvcResult change(MockHttpSession session, String current, String next, String address) throws Exception {
        return mvc.perform(put("/api/auth/password").with(csrfPair()).with(from(address)).session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"" + current + "\",\"newPassword\":\"" + next + "\"}"))
                .andReturn();
    }

    private static void assertRejected(MvcResult result, String reason) throws Exception {
        assertThat(result.getResponse().getStatus()).isEqualTo(400);
        assertThat(result.getResponse().getContentAsString()).isEqualTo("{\"reason\":\"" + reason + "\"}");
    }

    @Test
    void changingThePasswordReplacesTheOldOne() throws Exception {
        MockHttpSession session = session(USER, PASSWORD, "10.1.0.1");
        String idBefore = session.getId();

        MvcResult result = change(session, PASSWORD, NEW_PASSWORD, "10.1.0.1");

        assertThat(result.getResponse().getStatus()).isEqualTo(204);
        assertThat(result.getRequest().getSession(false).getId()).isNotEqualTo(idBefore);
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk());
        assertThat(login(USER, PASSWORD, "10.1.0.2")).isEqualTo(401);
        assertThat(login(USER, NEW_PASSWORD, "10.1.0.2")).isEqualTo(200);
    }

    @Test
    void theCurrentPasswordIsRequired() throws Exception {
        MockHttpSession session = session(USER, PASSWORD, "10.1.0.3");

        assertThat(change(session, "no-es-la-actual", NEW_PASSWORD, "10.1.0.3").getResponse().getStatus())
                .isEqualTo(403);
        assertThat(login(USER, PASSWORD, "10.1.0.4")).isEqualTo(200);
    }

    @Test
    void fiveWrongCurrentPasswordsBlockTheChange() throws Exception {
        MockHttpSession session = session(USER, PASSWORD, "10.1.0.5");
        for (int i = 0; i < 5; i++) {
            change(session, "incorrecta-" + i, NEW_PASSWORD, "10.1.0.5");
        }

        MvcResult blocked = change(session, PASSWORD, NEW_PASSWORD, "10.1.0.5");

        assertThat(blocked.getResponse().getStatus()).isEqualTo(429);
        assertThat(blocked.getResponse().getHeader("Retry-After")).isNotNull();
    }

    @Test
    void lengthIsLimited() throws Exception {
        MockHttpSession session = session(USER, PASSWORD, "10.1.0.6");

        assertRejected(change(session, PASSWORD, "once-letras", "10.1.0.6"), "LENGTH");
        assertRejected(change(session, PASSWORD, "a1".repeat(36) + "b", "10.1.0.6"), "LENGTH");
    }

    @Test
    void commonPasswordsAreRejectedWhateverTheCase() throws Exception {
        MockHttpSession session = session(USER, PASSWORD, "10.1.0.7");

        assertRejected(change(session, PASSWORD, "passwordpassword", "10.1.0.7"), "COMMON");
        assertRejected(change(session, PASSWORD, "PasswordPassword", "10.1.0.7"), "COMMON");
    }

    @Test
    void theNewPasswordMustBeDifferent() throws Exception {
        MockHttpSession session = session(USER, PASSWORD, "10.1.0.8");

        assertRejected(change(session, PASSWORD, PASSWORD, "10.1.0.8"), "SAME");
    }

    @Test
    void anyCharactersAreAcceptedAndNothingIsTrimmed() throws Exception {
        MockHttpSession session = session(USER, PASSWORD, "10.1.0.9");
        String phrase = "  ñandú azul 🦙 sin reglas  ";

        assertThat(change(session, PASSWORD, phrase, "10.1.0.9").getResponse().getStatus()).isEqualTo(204);
        assertThat(login(USER, phrase, "10.1.0.10")).isEqualTo(200);
        assertThat(login(USER, phrase.strip(), "10.1.0.10")).isEqualTo(401);
    }

    @Test
    void changingNeedsASessionAndACsrfToken() throws Exception {
        String body = "{\"currentPassword\":\"" + PASSWORD + "\",\"newPassword\":\"" + NEW_PASSWORD + "\"}";
        mvc.perform(put("/api/auth/password").with(csrfPair()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());

        MockHttpSession session = session(USER, PASSWORD, "10.1.0.11");
        mvc.perform(put("/api/auth/password").session(session).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    // --- Variable de entorno ---

    @Test
    void aRestartKeepsAPasswordChangedInTheApp() throws Exception {
        bootstrap("cuenta-arranque", PASSWORD);
        MockHttpSession session = session("cuenta-arranque", PASSWORD, "10.1.0.12");
        change(session, PASSWORD, NEW_PASSWORD, "10.1.0.12");

        bootstrap("cuenta-arranque", PASSWORD);

        assertThat(login("cuenta-arranque", NEW_PASSWORD, "10.1.0.13")).isEqualTo(200);
        assertThat(login("cuenta-arranque", PASSWORD, "10.1.0.13")).isEqualTo(401);
    }

    @Test
    void changingTheVariableRecoversTheAccount() throws Exception {
        bootstrap("cuenta-arranque", PASSWORD);
        MockHttpSession session = session("cuenta-arranque", PASSWORD, "10.1.0.14");
        change(session, PASSWORD, NEW_PASSWORD, "10.1.0.14");

        bootstrap("cuenta-arranque", "clave-de-recuperacion-55");

        assertThat(login("cuenta-arranque", "clave-de-recuperacion-55", "10.1.0.15")).isEqualTo(200);
        assertThat(login("cuenta-arranque", NEW_PASSWORD, "10.1.0.15")).isEqualTo(401);
    }

    @Test
    void anAccountFromBeforeTheMigrationTakesTheVariable() throws Exception {
        jdbc.update("insert into facilitator (username, password_hash) values ('cuenta-antigua', ?)",
                encoder.encode("clave-antigua-1234"));

        bootstrap("cuenta-antigua", PASSWORD);

        assertThat(login("cuenta-antigua", PASSWORD, "10.1.0.16")).isEqualTo(200);
    }

    private void bootstrap(String username, String password) {
        new FacilitatorBootstrap(jdbc, encoder, username, password).ensureAccount();
    }
}
