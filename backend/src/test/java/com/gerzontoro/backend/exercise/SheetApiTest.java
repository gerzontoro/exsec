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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EX-22: la ficha se guarda y los campos sin dato quedan pendientes. Datos ficticios. */
@SpringBootTest(properties = {
        "exsec.facilitator.username=facilitador-prueba",
        "exsec.facilitator.password=clave-de-prueba-1234"
})
@Import(TestcontainersConfiguration.class)
@WithMockUser(username = "facilitador-prueba")
class SheetApiTest {

    private static final int FIELDS = 19;

    @Autowired
    WebApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    MockMvc mvc;
    long exercise;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        jdbc.update("delete from exercise");
        exercise = jdbc.queryForObject("""
                insert into exercise (facilitator_id, scenario_key, scenario_version, status, current_step)
                select id, 'distribuidora', '3', 'IN_PROGRESS', 'SHEET' from facilitator
                where username = 'facilitador-prueba' returning id
                """, Long.class);
    }

    private ResultActions save(long id, String body) throws Exception {
        return mvc.perform(put("/api/exercises/" + id + "/sheet")
                .cookie(new Cookie("__Host-XSRF-TOKEN", "token-de-prueba"))
                .header("X-XSRF-TOKEN", "token-de-prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void savesTheAnswersAndMarksTheRestAsPending() throws Exception {
        save(exercise, "{\"answers\":{\"who_leads\":\"  Gerente  \",\"backup_offline\":\"No\"}}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pending.length()").value(FIELDS - 2))
                .andExpect(jsonPath("$.pending", not(hasItem("who_leads"))))
                .andExpect(jsonPath("$.pending", hasItem("backup_location")));

        assertThat(value("who_leads")).isEqualTo("Gerente");
        assertThat(value("backup_location")).isNull();
        assertThat(rows()).isEqualTo(FIELDS);
        assertThat(currentStep()).isEqualTo("EVENTS");
    }

    @Test
    void blankAndNotDefinedCountAsPending() throws Exception {
        save(exercise, "{\"answers\":{\"who_leads\":\"   \",\"who_substitutes\":\"no definido\",\"who_disconnects\":null}}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pending.length()").value(FIELDS));
    }

    /** Al pegar texto pueden venir espacios no separables; la pantalla los ignora y el servidor también. */
    @Test
    void pastedNonBreakingSpacesDoNotCountAsAnAnswer() throws Exception {
        save(exercise, "{\"answers\":{\"who_leads\":\"\\u00a0NO DEFINIDO\\u202f\",\"who_substitutes\":\"\\u00a0\\ufeff\","
                + "\"who_disconnects\":\"\\u00a0Gerente\\u00a0\"}}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pending.length()").value(FIELDS - 1));

        assertThat(value("who_disconnects")).isEqualTo("Gerente");
    }

    @Test
    void savingAgainReplacesTheSheet() throws Exception {
        save(exercise, "{\"answers\":{\"who_leads\":\"Gerente\"}}").andExpect(status().isOk());
        save(exercise, "{\"answers\":{\"who_disconnects\":\"Cualquiera\"}}").andExpect(status().isOk());

        assertThat(value("who_leads")).isNull();
        assertThat(value("who_disconnects")).isEqualTo("Cualquiera");
        assertThat(rows()).isEqualTo(FIELDS);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"answers\":null}", "{\"answers\":{\"clave_admin\":\"x\"}}",
            "{\"answers\":{\"who_leads\":\"a\\u0000b\"}}"})
    void invalidSheetsAreRejected(String body) throws Exception {
        save(exercise, body).andExpect(status().isBadRequest());

        assertThat(rows()).isZero();
        assertThat(currentStep()).isEqualTo("SHEET");
    }

    @Test
    void valuesHaveAMaximumLength() throws Exception {
        save(exercise, answer("x".repeat(501))).andExpect(status().isBadRequest());
        assertThat(rows()).isZero();

        save(exercise, answer("x".repeat(500))).andExpect(status().isOk());
    }

    @Test
    void unknownExerciseIsNotFound() throws Exception {
        save(exercise + 1000, answer("Gerente")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "otro-facilitador")
    void anExerciseOfAnotherFacilitatorIsNotFound() throws Exception {
        save(exercise, answer("Gerente")).andExpect(status().isNotFound());
        assertThat(rows()).isZero();
    }

    private static String answer(String value) {
        return "{\"answers\":{\"who_leads\":\"" + value + "\"}}";
    }

    private String value(String key) {
        return jdbc.queryForObject("select value from sheet_answer where exercise_id = ? and field_key = ?",
                String.class, exercise, key);
    }

    private int rows() {
        return jdbc.queryForObject("select count(*) from sheet_answer", Integer.class);
    }

    private String currentStep() {
        return jdbc.queryForObject("select current_step from exercise where id = ?", String.class, exercise);
    }
}
