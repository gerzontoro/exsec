package com.gerzontoro.backend.exercise;

import com.gerzontoro.backend.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EX-24: plan básico y ejercicio completo de principio a fin. Datos ficticios. */
@SpringBootTest(properties = {
        "exsec.facilitator.username=facilitador-prueba",
        "exsec.facilitator.password=clave-de-prueba-1234"
})
@Import(TestcontainersConfiguration.class)
@WithMockUser(username = "facilitador-prueba")
class PlanApiTest {

    private static final String ONE_TASK = "{\"tasks\":[{\"action\":\"Imprimir los contactos\"}]}";

    @Autowired
    WebApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    PlanService plans;

    MockMvc mvc;
    long exercise;

    @BeforeEach
    void playUntilThePlan() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        jdbc.update("delete from exercise");
        String created = send(post("/api/exercises"), "{\"roles\":[\"OWNER\",\"OPERATIONS\",\"IT\"]}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        exercise = ((Number) JsonPath.read(created, "$.id")).longValue();
        send(put(url("/sheet")), SheetFixtures.MINIMAL_SHEET).andExpect(status().isOk());
        for (int event = 1; event <= 7; event++) {
            send(post(url("/decisions")),
                    "{\"eventNumber\":" + event + ",\"optionCode\":\"B\",\"responsible\":\"IT\"}")
                    .andExpect(status().isCreated());
        }
    }

    private String url(String suffix) {
        return "/api/exercises/" + exercise + suffix;
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request
                .cookie(new Cookie("__Host-XSRF-TOKEN", "token-de-prueba"))
                .header("X-XSRF-TOKEN", "token-de-prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions save(String body) throws Exception {
        return send(put(url("/plan")), body);
    }

    @Test
    void suggestsTheTasksOfTheScenario() throws Exception {
        mvc.perform(get(url("/plan"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions.length()").value(8))
                .andExpect(jsonPath("$.suggestions[0].id").value("T1"))
                .andExpect(jsonPath("$.suggestions[0].responsible").value("OWNER"))
                .andExpect(jsonPath("$.suggestions[0].due").value("2 semanas"))
                .andExpect(jsonPath("$.tasks.length()").value(0));
    }

    @Test
    void savingThePlanFinishesTheExercise() throws Exception {
        save("""
                {"tasks":[
                  {"suggestionId":"T1","action":"Enseñar al equipo a reconocer correos sospechosos y a quién avisar","responsible":"OWNER","due":"2 semanas"},
                  {"action":"  Imprimir los contactos ","responsible":null,"due":"no definido"}
                ]}""").andExpect(status().isNoContent());

        mvc.perform(get(url("/plan")))
                .andExpect(jsonPath("$.tasks.length()").value(2))
                .andExpect(jsonPath("$.tasks[0].anciBasic").value("Capacitar periódicamente"))
                .andExpect(jsonPath("$.tasks[0].responsible").value("OWNER"))
                .andExpect(jsonPath("$.tasks[1].action").value("Imprimir los contactos"))
                .andExpect(jsonPath("$.tasks[1].responsible").value(nullValue()))
                .andExpect(jsonPath("$.tasks[1].due").value(nullValue()))
                .andExpect(jsonPath("$.tasks[1].anciBasic").value(nullValue()));
        assertThat(exerciseRow()).isEqualTo("FINISHED|DONE|true");
    }

    @Test
    void aRewrittenSuggestionLosesItsAnciBasic() throws Exception {
        save("{\"tasks\":[{\"suggestionId\":\"T1\",\"action\":\"Comprar otro computador\"}]}")
                .andExpect(status().isNoContent());

        mvc.perform(get(url("/plan"))).andExpect(jsonPath("$.tasks[0].anciBasic").value(nullValue()));
    }

    @Test
    void thePlanCanBeCorrected() throws Exception {
        save("{\"tasks\":[{\"action\":\"Uno\"},{\"action\":\"Dos\"}]}").andExpect(status().isNoContent());
        save(ONE_TASK).andExpect(status().isNoContent());

        assertThat(jdbc.queryForList("select action from plan_task order by position", String.class))
                .containsExactly("Imprimir los contactos");
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"tasks\":[]}", "{\"tasks\":[null]}", "{\"tasks\":[{\"action\":\"  \"}]}",
            "{\"tasks\":[{}]}", "{\"tasks\":[{\"suggestionId\":\"T99\",\"action\":\"x\"}]}",
            "{\"tasks\":[{\"action\":\"x\",\"responsible\":\"CEO\"}]}"})
    void invalidPlansAreRejected(String body) throws Exception {
        save(body).andExpect(status().isBadRequest());

        assertThat(tasks()).isZero();
        assertThat(exerciseRow()).isEqualTo("IN_PROGRESS|PLAN|false");
    }

    @Test
    void atMostFiveTasks() throws Exception {
        String six = String.join(",", Collections.nCopies(6, "{\"action\":\"x\"}"));
        save("{\"tasks\":[" + six + "]}").andExpect(status().isBadRequest());

        assertThat(tasks()).isZero();
    }

    @Test
    void theServiceItselfEnforcesOneToFiveTasks() {
        var task = new PlanService.NewTask(null, "x", null, null);

        assertThatThrownBy(() -> plans.save(exercise, "facilitador-prueba", List.of()))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> plans.save(exercise, "facilitador-prueba", Collections.nCopies(6, task)))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(tasks()).isZero();
        assertThat(exerciseRow()).isEqualTo("IN_PROGRESS|PLAN|false");
    }

    @Test
    void thePlanListsThePendingSheetFieldsInOrder() throws Exception {
        send(put(url("/sheet")), SheetFixtures.MINIMAL_SHEET.replaceFirst("NO DEFINIDO", "Gerente")).andExpect(status().isOk());

        mvc.perform(get(url("/plan"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.pending.length()").value(23))
                .andExpect(jsonPath("$.pending[0]").value("who_substitutes"))
                .andExpect(jsonPath("$.pending[22]").value("continuity_channel"));
    }

    @Test
    void acceptsAnActionAndADueOfTheMaximumLength() throws Exception {
        save(task("a".repeat(200), "p".repeat(40))).andExpect(status().isNoContent());

        assertThat(tasks()).isOne();
    }

    @Test
    void rejectsAnActionOrADueThatWouldNotFitOnThePage() throws Exception {
        save(task("a".repeat(201), "1 semana")).andExpect(status().isBadRequest());
        save(task("Imprimir los contactos", "p".repeat(41))).andExpect(status().isBadRequest());

        assertThat(tasks()).isZero();
    }

    private static String task(String action, String due) {
        return "{\"tasks\":[{\"action\":\"" + action + "\",\"due\":\"" + due + "\"}]}";
    }

    @Test
    void thereIsNoPlanBeforeTheLastDecision() throws Exception {
        jdbc.update("update exercise set current_step = 'EVENTS' where id = ?", exercise);

        mvc.perform(get(url("/plan"))).andExpect(status().isConflict());
        save(ONE_TASK).andExpect(status().isConflict());
        assertThat(tasks()).isZero();
    }

    @Test
    void anExerciseOfAnotherFacilitatorIsNotFound() throws Exception {
        // El usuario se cambia en cada solicitud: la preparación corre como el dueño del ejercicio.
        mvc.perform(get(url("/plan")).with(user("otro-facilitador"))).andExpect(status().isNotFound());
        send(put(url("/plan")).with(user("otro-facilitador")), ONE_TASK).andExpect(status().isNotFound());
        assertThat(tasks()).isZero();
    }

    private int tasks() {
        return jdbc.queryForObject("select count(*) from plan_task", Integer.class);
    }

    private String exerciseRow() {
        return jdbc.queryForObject(
                "select status || '|' || current_step || '|' || (finished_at is not null) from exercise where id = ?",
                String.class, exercise);
    }
}
