package com.gerzontoro.backend.exercise;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** EX-23: la consecuencia de una opción se entrega solo después de guardar la decisión (amenaza A9). */
@RestController
class DecisionController {

    record DecisionRequest(Integer eventNumber, String optionCode, Role responsible,
                           String reason, String disagreement) {}

    private final DecisionService decisions;

    DecisionController(DecisionService decisions) {
        this.decisions = decisions;
    }

    @GetMapping("/api/exercises/{id}/state")
    DecisionService.State state(@PathVariable long id, Authentication authentication) {
        return decisions.state(id, authentication.getName());
    }

    @PostMapping("/api/exercises/{id}/decisions")
    ResponseEntity<DecisionService.Result> decide(@PathVariable long id, @RequestBody DecisionRequest body,
                                                  Authentication authentication) {
        if (body.eventNumber() == null || body.optionCode() == null || body.responsible() == null
                || !Text.isValid(body.reason()) || !Text.isValid(body.disagreement())) {
            return ResponseEntity.badRequest().build();
        }
        DecisionService.Result result = decisions.decide(id, authentication.getName(), body.eventNumber(),
                body.optionCode(), body.responsible(), body.reason(), body.disagreement());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
}
