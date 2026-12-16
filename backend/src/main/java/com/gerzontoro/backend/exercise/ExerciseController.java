package com.gerzontoro.backend.exercise;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** EX-21: iniciar un ejercicio. La regla "no comienza si falta un rol" se valida aquí, en el servidor. */
@RestController
class ExerciseController {

    record StartRequest(List<Role> roles) {}

    record StartedExercise(long id, String status, String currentStep, List<Role> roles) {}

    record CurrentExercise(long id, String status, String currentStep, List<Role> roles,
                           Map<String, String> answers, boolean beforeAnswered, boolean afterAnswered) {}

    record MissingRoles(List<Role> missingRoles) {}

    private final ExerciseService exercises;

    ExerciseController(ExerciseService exercises) {
        this.exercises = exercises;
    }

    @PostMapping("/api/exercises")
    ResponseEntity<?> start(@RequestBody StartRequest body, Authentication authentication) {
        List<Role> assigned = body.roles() == null ? List.of() : body.roles();
        // Se recorren los roles requeridos: así los repetidos o nulos no cuentan como otro rol.
        List<Role> missing = Arrays.stream(Role.values())
                .filter(role -> assigned.stream().noneMatch(role::equals))
                .toList();
        if (!missing.isEmpty()) {
            return ResponseEntity.badRequest().body(new MissingRoles(missing));
        }

        long id = exercises.start(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(new StartedExercise(
                id, ExerciseService.STATUS_IN_PROGRESS, ExerciseService.STEP_SHEET, List.of(Role.values())));
    }

    /** EX-28: devuelve el ejercicio más reciente del facilitador para retomarlo; 204 si no tiene ninguno. */
    @GetMapping("/api/exercises/current")
    ResponseEntity<CurrentExercise> current(Authentication authentication) {
        return exercises.findCurrent(authentication.getName())
                .map(found -> ResponseEntity.ok(new CurrentExercise(found.id(), found.status(), found.currentStep(),
                        List.of(Role.values()), found.answers(), found.beforeAnswered(), found.afterAnswered())))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
