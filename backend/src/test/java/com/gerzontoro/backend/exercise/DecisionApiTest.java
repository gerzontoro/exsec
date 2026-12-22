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
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EX-23: eventos, decisiones y consecuencias. Datos ficticios. */
@SpringBootTest(properties = {
        "exsec.facilitator.username=facilitador-prueba",
        "exsec.facilitator.password=clave-de-prueba-1234"
})
@Import(TestcontainersConfiguration.class)
@WithMockUser(username = "facilitador-prueba")
class DecisionApiTest {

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
                select id, 'distribuidora', '3', 'IN_PROGRESS', 'EVENTS' from facilitator
                where username = 'facilitador-prueba' returning id
                """, Long.class);
        for (String role : new String[] {"OWNER", "OPERATIONS", "IT"}) {
            jdbc.update("insert into participant (exercise_id, role) values (?, ?)", exercise, role);
        }
    }

    private ResultActions state() throws Exception {
        return mvc.perform(get("/api/exercises/" + exercise + "/state"));
    }

    private ResultActions send(String body) throws Exception {
        return mvc.perform(post("/api/exercises/" + exercise + "/decisions")
                .cookie(new Cookie("__Host-XSRF-TOKEN", "token-de-prueba"))
                .header("X-XSRF-TOKEN", "token-de-prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions decide(int event, String option) throws Exception {
        return send("{\"eventNumber\":" + event + ",\"optionCode\":\"" + option + "\",\"responsible\":\"IT\"}");
    }

    private void play(String options) throws Exception {
        for (int i = 0; i < options.length(); i++) {
            decide(i + 1, options.substring(i, i + 1)).andExpect(status().isCreated());
        }
    }

    @Test
    void showsTheFirstEventWithoutRevealingConsequences() throws Exception {
        state().andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents").value(7))
                .andExpect(jsonPath("$.currentStep").value("EVENTS"))
                .andExpect(jsonPath("$.event.number").value(1))
                .andExpect(jsonPath("$.event.title").value("El adjunto"))
                .andExpect(jsonPath("$.event.options.length()").value(3))
                .andExpect(jsonPath("$.decisions.length()").value(0))
                .andExpect(content().string(not(containsString("consequence"))))
                .andExpect(content().string(not(containsString("DEVICE_DISCONNECTED"))));
    }

    @Test
    void savesOptionResponsibleAndTimeAndShowsTheConsequence() throws Exception {
        send("{\"eventNumber\":1,\"optionCode\":\"C\",\"responsible\":\"IT\",\"reason\":\" Frenar el avance \",\"disagreement\":\"\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.consequence", containsString("quedan detenidos")))
                .andExpect(jsonPath("$.consequence", not(containsString("Equipo desconectado"))))
                .andExpect(jsonPath("$.decidedAt").isNotEmpty());

        assertThat(jdbc.queryForObject("""
                select d.event_number || '|' || d.option_code || '|' || p.role || '|' || d.reason
                       || '|' || coalesce(d.disagreement, '-') || '|' || (d.decided_at is not null)
                from decision d join participant p on p.id = d.responsible_id
                """, String.class)).isEqualTo("1|C|IT|Frenar el avance|-|true");

        state().andExpect(jsonPath("$.event.number").value(2))
                .andExpect(jsonPath("$.decisions[0].optionCode").value("C"))
                .andExpect(jsonPath("$.decisions[0].responsible").value("IT"));
    }

    @Test
    void disconnectingInTheFirstEventChangesTheSecond() throws Exception {
        play("C");
        state().andExpect(jsonPath("$.event.situation", containsString("ese computador y el servidor")));
    }

    @Test
    void notDisconnectingSpreadsTheAttack() throws Exception {
        play("A");
        state().andExpect(jsonPath("$.event.situation", containsString("otros 3 computadores")));
    }

    @Test
    void lostEvidenceAndSilenceAppearLater() throws Exception {
        play("AAAAA");
        state().andExpect(jsonPath("$.event.situation", containsString("no puede confirmar")));
        decide(6, "B").andExpect(status().isCreated());
        state().andExpect(jsonPath("$.event.situation", containsString("transfirió dinero")));
    }

    @Test
    void keptEvidenceAndWarnedClientsAvoidThoseProblems() throws Exception {
        play("CBAAC");
        state().andExpect(jsonPath("$.event.situation", not(containsString("no puede confirmar"))));
        decide(6, "B").andExpect(status().isCreated());
        state().andExpect(jsonPath("$.event.situation", not(containsString("transfirió dinero"))));
    }

    @Test
    void afterTheSeventhDecisionTheExerciseMovesToThePlan() throws Exception {
        play("CBABCBA");

        state().andExpect(jsonPath("$.currentStep").value("PLAN"))
                .andExpect(jsonPath("$.event").doesNotExist())
                .andExpect(jsonPath("$.decisions.length()").value(7));
        decide(8, "A").andExpect(status().isConflict());
    }

    @Test
    void eventsAreDecidedOnceAndInOrder() throws Exception {
        decide(2, "A").andExpect(status().isConflict());
        decide(1, "A").andExpect(status().isCreated());
        decide(1, "B").andExpect(status().isConflict());

        assertThat(decisions()).isEqualTo(1);
    }

    @Test
    void theSheetComesBeforeTheEvents() throws Exception {
        jdbc.update("update exercise set current_step = 'SHEET' where id = ?", exercise);

        decide(1, "A").andExpect(status().isConflict());
        state().andExpect(status().isOk()).andExpect(jsonPath("$.event").doesNotExist());
    }

    @Test
    void savingTheSheetAgainDoesNotRewindTheExercise() throws Exception {
        play("CBABCBA");

        mvc.perform(put("/api/exercises/" + exercise + "/sheet")
                .cookie(new Cookie("__Host-XSRF-TOKEN", "token-de-prueba"))
                .header("X-XSRF-TOKEN", "token-de-prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(SheetFixtures.MINIMAL_SHEET)).andExpect(status().isOk());

        state().andExpect(jsonPath("$.currentStep").value("PLAN"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"eventNumber\":1,\"optionCode\":\"D\",\"responsible\":\"IT\"}",
            "{\"eventNumber\":1,\"optionCode\":\"A\"}",
            "{\"eventNumber\":1,\"optionCode\":\"A\",\"responsible\":\"CEO\"}",
            "{\"optionCode\":\"A\",\"responsible\":\"IT\"}"})
    void invalidDecisionsAreRejected(String body) throws Exception {
        send(body).andExpect(status().isBadRequest());
        assertThat(decisions()).isZero();
    }

    @Test
    void notesHaveAMaximumLength() throws Exception {
        send("{\"eventNumber\":1,\"optionCode\":\"A\",\"responsible\":\"IT\",\"reason\":\"" + "x".repeat(501) + "\"}")
                .andExpect(status().isBadRequest());
        assertThat(decisions()).isZero();
    }

    @Test
    @WithMockUser(username = "otro-facilitador")
    void anExerciseOfAnotherFacilitatorIsNotFound() throws Exception {
        state().andExpect(status().isNotFound());
        decide(1, "A").andExpect(status().isNotFound());
        assertThat(decisions()).isZero();
    }

    private int decisions() {
        return jdbc.queryForObject("select count(*) from decision", Integer.class);
    }
}
