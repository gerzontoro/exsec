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

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EX-27: preguntas P1 a P6 antes y después del ejercicio. Datos ficticios. */
@SpringBootTest(properties = {
        "exsec.facilitator.username=facilitador-prueba",
        "exsec.facilitator.password=clave-de-prueba-1234"
})
@Import(TestcontainersConfiguration.class)
@WithMockUser(username = "facilitador-prueba")
class SurveyApiTest {

    private static final List<String> ROLES = List.of("OWNER", "OPERATIONS", "IT");

    @Autowired
    WebApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    MockMvc mvc;
    long exercise;

    @BeforeEach
    void startWithTheSheetSaved() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        jdbc.update("delete from exercise");
        String created = send(post("/api/exercises"), "{\"roles\":[\"OWNER\",\"OPERATIONS\",\"IT\"]}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        exercise = ((Number) JsonPath.read(created, "$.id")).longValue();
        send(put(url("/sheet")), SheetFixtures.MINIMAL_SHEET).andExpect(status().isOk());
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

    private void decide(int from, int to) throws Exception {
        for (int event = from; event <= to; event++) {
            send(post(url("/decisions")),
                    "{\"eventNumber\":" + event + ",\"optionCode\":\"B\",\"responsible\":\"IT\"}")
                    .andExpect(status().isCreated());
        }
    }

    /** Puntajes de las seis preguntas de un rol; {@code score} se repite en todas. */
    private static String role(String name, String score) {
        String questions = IntStream.rangeClosed(1, 6)
                .mapToObj(n -> "\"P" + n + "\":" + score).collect(Collectors.joining(","));
        return "\"" + name + "\":{" + questions + "}";
    }

    private static String scores(String score) {
        return "{\"scores\":{" + ROLES.stream().map(name -> role(name, score)).collect(Collectors.joining(",")) + "}}";
    }

    private ResultActions saveBefore(String body) throws Exception {
        return send(put(url("/survey/before")), body);
    }

    private ResultActions saveAfter(String body) throws Exception {
        return send(put(url("/survey/after")), body);
    }

    private int rows() {
        return jdbc.queryForObject("select count(*) from survey_answer", Integer.class);
    }

    @Test
    void savesTheInitialQuestionsAndReadsThemBack() throws Exception {
        saveBefore(scores("2")).andExpect(status().isNoContent());

        mvc.perform(get(url("/survey")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.before.OWNER.P1").value(2))
                .andExpect(jsonPath("$.before.IT.P6").value(2))
                .andExpect(jsonPath("$.after").value(nullValue()))
                .andExpect(jsonPath("$.whoDecides").value(nullValue()));
        assertThat(rows()).isEqualTo(18);
    }

    @Test
    void savingAgainReplacesTheScoresInsteadOfDuplicatingThem() throws Exception {
        saveBefore(scores("2")).andExpect(status().isNoContent());
        saveBefore(scores("4")).andExpect(status().isNoContent());

        mvc.perform(get(url("/survey"))).andExpect(jsonPath("$.before.OPERATIONS.P3").value(4));
        assertThat(rows()).isEqualTo(18);
    }

    @Test
    void theInitialQuestionsAreClosedOnceTheFirstEventIsDecided() throws Exception {
        decide(1, 1);

        saveBefore(scores("3")).andExpect(status().isConflict());
        assertThat(rows()).isZero();
    }

    @Test
    void theFinalQuestionsWaitForTheLastEvent() throws Exception {
        decide(1, 6);

        saveAfter(scores("4")).andExpect(status().isConflict());
        assertThat(rows()).isZero();
    }

    @Test
    void savesTheFinalQuestionsAndTheAnswerAboutWhoDecides() throws Exception {
        saveBefore(scores("2")).andExpect(status().isNoContent());
        decide(1, 7);

        saveAfter("{\"scores\":{" + ROLES.stream().map(name -> role(name, "4")).collect(Collectors.joining(","))
                + "},\"whoDecides\":\"  La gerente y luego Soporte Ejemplo  \"}").andExpect(status().isNoContent());

        mvc.perform(get(url("/survey")))
                .andExpect(jsonPath("$.before.OWNER.P1").value(2))
                .andExpect(jsonPath("$.after.OWNER.P1").value(4))
                .andExpect(jsonPath("$.whoDecides").value("La gerente y luego Soporte Ejemplo"));
        assertThat(rows()).isEqualTo(36);
    }

    @Test
    void aBlankAnswerAboutWhoDecidesIsStoredAsNotDefined() throws Exception {
        decide(1, 7);

        saveAfter("{\"scores\":{" + ROLES.stream().map(name -> role(name, "4")).collect(Collectors.joining(","))
                + "},\"whoDecides\":\"   \"}").andExpect(status().isNoContent());

        mvc.perform(get(url("/survey"))).andExpect(jsonPath("$.whoDecides").value(nullValue()));
    }

    @Test
    void theAnswerAboutWhoDecidesIsOnlyForTheFinalQuestions() throws Exception {
        saveBefore("{\"scores\":{" + ROLES.stream().map(name -> role(name, "2")).collect(Collectors.joining(","))
                + "},\"whoDecides\":\"Gerente\"}").andExpect(status().isBadRequest());

        assertThat(rows()).isZero();
    }

    @Test
    void rejectsAnAnswerAboutWhoDecidesThatIsTooLong() throws Exception {
        decide(1, 7);

        saveAfter("{\"scores\":{" + ROLES.stream().map(name -> role(name, "4")).collect(Collectors.joining(","))
                + "},\"whoDecides\":\"" + "a".repeat(501) + "\"}").andExpect(status().isBadRequest());

        assertThat(rows()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "6", "-1", "null", "\"3\""})
    void rejectsScoresOutsideOneToFive(String score) throws Exception {
        saveBefore(scores(score)).andExpect(status().isBadRequest());

        assertThat(rows()).isZero();
    }

    @Test
    void rejectsAMissingQuestionOrARoleWithoutScoring() throws Exception {
        String withoutP6 = "{\"scores\":{" + ROLES.stream().map(name -> role(name, "3"))
                .collect(Collectors.joining(",")).replaceFirst(",\"P6\":3", "") + "}}";
        String withoutIt = "{\"scores\":{" + role("OWNER", "3") + "," + role("OPERATIONS", "3") + "}}";

        saveBefore(withoutP6).andExpect(status().isBadRequest());
        saveBefore(withoutIt).andExpect(status().isBadRequest());
        saveBefore("{}").andExpect(status().isBadRequest());
        assertThat(rows()).isZero();
    }

    @Test
    void rejectsAnUnknownQuestion() throws Exception {
        String body = scores("3").replace("\"P6\"", "\"P7\"");

        saveBefore(body).andExpect(status().isBadRequest());
        assertThat(rows()).isZero();
    }

    @Test
    void rejectsAnUnknownMoment() throws Exception {
        send(put(url("/survey/during")), scores("3")).andExpect(status().isBadRequest());
    }

    @Test
    void anotherFacilitatorCannotReadOrWriteTheSurvey() throws Exception {
        saveBefore(scores("3")).andExpect(status().isNoContent());

        mvc.perform(get(url("/survey")).with(user("otro-facilitador"))).andExpect(status().isNotFound());
        send(put(url("/survey/before")).with(user("otro-facilitador")), scores("1")).andExpect(status().isNotFound());
        mvc.perform(get(url("/survey"))).andExpect(jsonPath("$.before.OWNER.P1").value(3));
    }

    @Test
    void anExerciseThatDoesNotExistIs404() throws Exception {
        send(put("/api/exercises/" + (exercise + 1000) + "/survey/before"), scores("3")).andExpect(status().isNotFound());
    }
}
