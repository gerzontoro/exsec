package com.gerzontoro.backend.exercise;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Plan de una página (EX-24 y EX-25): hasta cinco tareas y los pendientes de la ficha. Guardarlo termina el ejercicio. */
@Service
class PlanService {

    static final int MAX_TASKS = 5;
    // Límites para que el plan quepa en una página. Deben coincidir con frontend/src/plan.ts.
    static final int MAX_ACTION_LENGTH = 200;
    static final int MAX_DUE_LENGTH = 40;
    static final String STEP_DONE = "DONE";
    static final String STATUS_FINISHED = "FINISHED";
    private static final String NOT_DEFINED = "NO DEFINIDO";

    /** {@code responsible} y {@code due} en null significan NO DEFINIDO. */
    record PlanTask(String action, Role responsible, String due, String anciBasic) {}

    record NewTask(String suggestionId, String action, Role responsible, String due) {}

    /** {@code pending}: claves de la ficha sin definir, en el orden de la ficha. */
    record Plan(List<Scenario.Task> suggestions, List<PlanTask> tasks, List<String> pending) {}

    private final JdbcTemplate jdbc;
    private final Scenario scenario;

    PlanService(JdbcTemplate jdbc, Scenario scenario) {
        this.jdbc = jdbc;
        this.scenario = scenario;
    }

    @Transactional(readOnly = true)
    public Plan plan(long exerciseId, String username) {
        requirePlanStep(exerciseId, username, false);
        List<PlanTask> tasks = jdbc.query("""
                select action, responsible, due, anci_basic from plan_task
                where exercise_id = ? order by position
                """, (rs, row) -> {
            String role = rs.getString("responsible");
            return new PlanTask(rs.getString("action"), role == null ? null : Role.valueOf(role),
                    rs.getString("due"), rs.getString("anci_basic"));
        }, exerciseId);
        return new Plan(scenario.tasks(), tasks, pendingFields(exerciseId));
    }

    private List<String> pendingFields(long exerciseId) {
        Set<String> answered = new HashSet<>(jdbc.queryForList(
                "select field_key from sheet_answer where exercise_id = ? and value is not null",
                String.class, exerciseId));
        return SheetService.FIELDS.stream().filter(field -> !answered.contains(field)).toList();
    }

    private boolean isValid(List<NewTask> tasks) {
        return tasks != null && !tasks.isEmpty() && tasks.size() <= MAX_TASKS
                && tasks.stream().allMatch(task -> task != null
                && task.action() != null && Text.isValid(task.action()) && !Text.trim(task.action()).isEmpty()
                && Text.trim(task.action()).length() <= MAX_ACTION_LENGTH
                && Text.isValid(task.due()) && (due(task.due()) == null || due(task.due()).length() <= MAX_DUE_LENGTH)
                && (task.suggestionId() == null || scenario.task(task.suggestionId()) != null));
    }

    /** Reemplaza el plan completo, así se puede corregir. La relación con la ANCI la pone el servidor. */
    @Transactional
    public void save(long exerciseId, String username, List<NewTask> tasks) {
        // La regla de 1 a 5 tareas vive aquí para que se cumpla venga de donde venga la llamada.
        if (!isValid(tasks)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        requirePlanStep(exerciseId, username, true);
        jdbc.update("delete from plan_task where exercise_id = ?", exerciseId);
        for (int i = 0; i < tasks.size(); i++) {
            NewTask task = tasks.get(i);
            jdbc.update("""
                    insert into plan_task (exercise_id, position, action, responsible, due, anci_basic)
                    values (?, ?, ?, ?, ?, ?)
                    """, exerciseId, i + 1, Text.trim(task.action()),
                    task.responsible() == null ? null : task.responsible().name(), due(task.due()),
                    anciBasic(task));
        }
        // La primera hora de término se conserva al corregir el plan.
        jdbc.update("""
                update exercise set status = ?, current_step = ?, finished_at = coalesce(finished_at, now())
                where id = ?
                """, STATUS_FINISHED, STEP_DONE, exerciseId);
    }

    private void requirePlanStep(long exerciseId, String username, boolean lock) {
        List<String> steps = jdbc.queryForList("""
                select current_step from exercise
                where id = ? and facilitator_id = (select id from facilitator where username = ?)
                """ + (lock ? " for update" : ""), String.class, exerciseId, username);
        if (steps.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String step = steps.get(0);
        if (!step.equals(DecisionService.STEP_PLAN) && !step.equals(STEP_DONE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    /** La relación vale para el texto sugerido: si lo cambian, puede ser otra tarea y no se afirma nada. */
    private String anciBasic(NewTask task) {
        if (task.suggestionId() == null) {
            return null;
        }
        Scenario.Task suggestion = scenario.task(task.suggestionId());
        return suggestion.action().equals(Text.trim(task.action())) ? suggestion.anciBasic() : null;
    }

    private static String due(String value) {
        if (value == null) {
            return null;
        }
        String text = Text.trim(value);
        return text.isEmpty() || text.equalsIgnoreCase(NOT_DEFINED) ? null : text;
    }
}
