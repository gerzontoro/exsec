package com.gerzontoro.backend.exercise;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** EX-24: las sugerencias se entregan solo al terminar los eventos, para no orientar las decisiones. */
@RestController
class PlanController {

    record PlanRequest(List<PlanService.NewTask> tasks) {}

    private final PlanService plans;

    PlanController(PlanService plans) {
        this.plans = plans;
    }

    @GetMapping("/api/exercises/{id}/plan")
    PlanService.Plan plan(@PathVariable long id, Authentication authentication) {
        return plans.plan(id, authentication.getName());
    }

    @PutMapping("/api/exercises/{id}/plan")
    ResponseEntity<Void> save(@PathVariable long id, @RequestBody PlanRequest body, Authentication authentication) {
        if (!plans.isValid(body.tasks())) {
            return ResponseEntity.badRequest().build();
        }
        plans.save(id, authentication.getName(), body.tasks());
        return ResponseEntity.noContent().build();
    }
}
