package com.gerzontoro.backend.exercise;

import com.gerzontoro.backend.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EX-21: un ejercicio no comienza si falta un rol. Datos ficticios. */
@SpringBootTest(properties = {
        "exsec.facilitator.username=facilitador-prueba",
        "exsec.facilitator.password=clave-de-prueba-1234"
})
@Import(TestcontainersConfiguration.class)
@WithMockUser(username = "facilitador-prueba")
class ExerciseApiTest {

    private static final String ALL_ROLES = "{\"roles\":[\"OWNER\",\"OPERATIONS\",\"IT\"]}";

    @Autowired
    WebApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        jdbc.update("delete from exercise");
    }

    /** Cookie y encabezado con el mismo token, como los envía el navegador. */
    private ResultActions start(String body) throws Exception {
        return mvc.perform(post("/api/exercises")
                .cookie(new Cookie("__Host-XSRF-TOKEN", "token-de-prueba"))
                .header("X-XSRF-TOKEN", "token-de-prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void startsWithTheThreeRoles() throws Exception {
        start(ALL_ROLES)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.currentStep").value("SHEET"))
                .andExpect(jsonPath("$.roles.length()").value(3));

        assertThat(jdbc.queryForList(
                "select e.scenario_key || ':' || e.scenario_version || ':' || f.username from exercise e "
                        + "join facilitator f on f.id = e.facilitator_id where e.started_at is not null",
                String.class)).containsExactly("distribuidora:3:facilitador-prueba");
        assertThat(savedRoles()).containsExactly("IT", "OPERATIONS", "OWNER");
    }

    @Test
    void doesNotStartWhenARoleIsMissing() throws Exception {
        start("{\"roles\":[\"OWNER\",\"OPERATIONS\"]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.missingRoles.length()").value(1))
                .andExpect(jsonPath("$.missingRoles[0]").value("IT"));

        assertNothingSaved();
    }

    @Test
    void aRepeatedRoleDoesNotReplaceAnother() throws Exception {
        start("{\"roles\":[\"OWNER\",\"OWNER\",\"IT\"]}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.missingRoles[0]").value("OPERATIONS"));

        assertNothingSaved();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"roles\":null}", "{\"roles\":[]}", "{\"roles\":[null]}"})
    void absentRolesAreReportedAsMissing(String body) throws Exception {
        start(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.missingRoles.length()").value(3));

        assertNothingSaved();
    }

    @Test
    void unknownRolesAreRejected() throws Exception {
        start("{\"roles\":[\"OWNER\",\"OPERATIONS\",\"IT\",\"CEO\"]}").andExpect(status().isBadRequest());

        assertNothingSaved();
    }

    @Test
    void aFailureWhileSavingLeavesNoHalfExercise() {
        jdbc.execute("alter table participant add constraint prueba_sin_ti check (role <> 'IT') not valid");
        try {
            assertThatThrownBy(() -> start(ALL_ROLES)).hasRootCauseInstanceOf(org.postgresql.util.PSQLException.class);
            assertNothingSaved();
        } finally {
            jdbc.execute("alter table participant drop constraint prueba_sin_ti");
        }
    }

    private List<String> savedRoles() {
        return jdbc.queryForList("select role from participant order by role", String.class);
    }

    private void assertNothingSaved() {
        assertThat(jdbc.queryForObject("select count(*) from exercise", Integer.class)).isZero();
        assertThat(savedRoles()).isEmpty();
    }
}
