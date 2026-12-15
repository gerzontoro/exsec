package com.gerzontoro.backend.exercise;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** EX-27: preguntas P1 a P6 antes ({@code before}) y después ({@code after}) del ejercicio. */
@RestController
class SurveyController {

    /** {@code scores} llega como árbol JSON para rechazar sin conversiones ("3" o 3.5 no son puntajes). */
    record SurveyRequest(JsonNode scores, String whoDecides) {}

    private final SurveyService surveys;

    SurveyController(SurveyService surveys) {
        this.surveys = surveys;
    }

    @GetMapping("/api/exercises/{id}/survey")
    SurveyService.Survey survey(@PathVariable long id, Authentication authentication) {
        return surveys.survey(id, authentication.getName());
    }

    @PutMapping("/api/exercises/{id}/survey/{moment}")
    ResponseEntity<Void> save(@PathVariable long id, @PathVariable String moment, @RequestBody SurveyRequest body,
            Authentication authentication) {
        surveys.save(id, authentication.getName(), SurveyService.Moment.parse(moment), body.scores(),
                body.whoDecides());
        return ResponseEntity.noContent().build();
    }
}
