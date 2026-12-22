package com.gerzontoro.backend.exercise;

import com.gerzontoro.backend.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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


import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EX-28: encontrar el ejercicio más reciente para retomarlo. Datos ficticios. */
@SpringBootTest(properties = {
        "exsec.facilitator.username=facilitador-prueba",
        "exsec.facilitator.password=clave-de-prueba-1234"
})
@Import(TestcontainersConfiguration.class)
@WithMockUser(username = "facilitador-prueba")
class CurrentExerciseApiTest {

    @Autowired
    WebApplicationContext context;

    @Autowired
    JdbcTemplate jdbc;

    MockMvc mvc;

    @BeforeEach
    void startWithoutExercises() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        jdbc.update("delete from exercise");
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String body) throws Exception {
        return mvc.perform(request
                .cookie(new Cookie("__Host-XSRF-TOKEN", "token-de-prueba"))
                .header("X-XSRF-TOKEN", "token-de-prueba")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private long start() throws Exception {
        String created = send(post("/api/exercises"), "{\"roles\":[\"OWNER\",\"OPERATIONS\",\"IT\"]}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(created, "$.id")).longValue();
    }

    private void saveSheet(long id, String answers) throws Exception {
        send(put("/api/exercises/" + id + "/sheet"), "{\"answers\":" + answers + "}").andExpect(status().isOk());
    }

    private static final String SCORES = "{\"scores\":{"
            + "\"OWNER\":{\"P1\":2,\"P2\":2,\"P3\":2,\"P4\":2,\"P5\":2,\"P6\":2},"
            + "\"OPERATIONS\":{\"P1\":2,\"P2\":2,\"P3\":2,\"P4\":2,\"P5\":2,\"P6\":2},"
            + "\"IT\":{\"P1\":2,\"P2\":2,\"P3\":2,\"P4\":2,\"P5\":2,\"P6\":2}}}";

    @Test
    void thereIsNothingToResumeWithoutExercises() throws Exception {
        mvc.perform(get("/api/exercises/current")).andExpect(status().isNoContent());
    }

    @Test
    void returnsTheNewestExerciseInItsCurrentStep() throws Exception {
        start();
        long newest = start();

        mvc.perform(get("/api/exercises/current"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(newest))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.currentStep").value("SHEET"))
                .andExpect(jsonPath("$.roles.length()").value(3))
                .andExpect(jsonPath("$.answers.length()").value(0));
    }

    @Test
    void returnsTheSavedSheetWithoutThePendingFields() throws Exception {
        long id = start();
        saveSheet(id, "{\"who_leads\":\"Gerente\",\"contact_it_name\":\"Soporte Ejemplo\",\"contact_it_phone\":\"NO DEFINIDO\","
                + "\"backup_location\":\"NO DEFINIDO\"}");

        mvc.perform(get("/api/exercises/current"))
                .andExpect(jsonPath("$.currentStep").value("EVENTS"))
                .andExpect(jsonPath("$.answers.length()").value(2))
                .andExpect(jsonPath("$.answers.who_leads").value("Gerente"))
                .andExpect(jsonPath("$.answers.contact_it_name").value("Soporte Ejemplo"));
    }

    @Test
    void tellsWhichSurveysAreAlreadyAnswered() throws Exception {
        long id = start();
        saveSheet(id, "{" + SheetFixtures.REQUIRED_NOT_DEFINED + "}");
        mvc.perform(get("/api/exercises/current"))
                .andExpect(jsonPath("$.beforeAnswered").value(false))
                .andExpect(jsonPath("$.afterAnswered").value(false));

        send(put("/api/exercises/" + id + "/survey/before"), SCORES).andExpect(status().isNoContent());
        mvc.perform(get("/api/exercises/current"))
                .andExpect(jsonPath("$.beforeAnswered").value(true))
                .andExpect(jsonPath("$.afterAnswered").value(false));

        for (int event = 1; event <= 7; event++) {
            send(post("/api/exercises/" + id + "/decisions"),
                    "{\"eventNumber\":" + event + ",\"optionCode\":\"B\",\"responsible\":\"IT\"}")
                    .andExpect(status().isCreated());
        }
        send(put("/api/exercises/" + id + "/survey/after"), SCORES).andExpect(status().isNoContent());
        mvc.perform(get("/api/exercises/current"))
                .andExpect(jsonPath("$.currentStep").value("PLAN"))
                .andExpect(jsonPath("$.afterAnswered").value(true));
    }

    @Test
    void aFinishedExerciseIsStillTheOneToShow() throws Exception {
        long id = start();
        saveSheet(id, "{" + SheetFixtures.REQUIRED_NOT_DEFINED + "}");
        for (int event = 1; event <= 7; event++) {
            send(post("/api/exercises/" + id + "/decisions"),
                    "{\"eventNumber\":" + event + ",\"optionCode\":\"B\",\"responsible\":\"IT\"}")
                    .andExpect(status().isCreated());
        }
        send(put("/api/exercises/" + id + "/plan"), "{\"tasks\":[{\"action\":\"Imprimir los contactos\"}]}")
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/exercises/current"))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.currentStep").value("DONE"));
    }

    @Test
    void neverReturnsTheExerciseOfAnotherFacilitator() throws Exception {
        start();

        mvc.perform(get("/api/exercises/current").with(user("otro-facilitador"))).andExpect(status().isNoContent());
    }
}
