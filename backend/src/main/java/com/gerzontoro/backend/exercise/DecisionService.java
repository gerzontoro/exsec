package com.gerzontoro.backend.exercise;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Eventos y decisiones (EX-23). Las marcas no se guardan: se calculan desde las decisiones. */
@Service
class DecisionService {

    static final String STEP_PLAN = "PLAN";

    record Choice(String code, String text) {}

    record CurrentEvent(int number, String time, String title, String situation, String question,
                        List<Choice> options) {}

    record Decided(int eventNumber, String title, String optionCode, String optionText, String consequence,
                   Role responsible, Instant decidedAt) {}

    /** {@code event} es null si la ficha no está guardada o ya se decidieron todos los eventos. */
    record State(String currentStep, int totalEvents, CurrentEvent event, List<Decided> decisions) {}

    record Result(String consequence, Instant decidedAt) {}

    private final JdbcTemplate jdbc;
    private final Scenario scenario;

    DecisionService(JdbcTemplate jdbc, Scenario scenario) {
        this.jdbc = jdbc;
        this.scenario = scenario;
    }

    @Transactional(readOnly = true)
    public State state(long exerciseId, String username) {
        String step = currentStep(exerciseId, username, false);
        List<Decided> decisions = decisions(exerciseId);

        CurrentEvent current = null;
        if (step.equals(SheetService.STEP_EVENTS)) {
            Scenario.Event event = scenario.event(decisions.size() + 1);
            current = new CurrentEvent(event.number(), event.time(), event.title(),
                    event.situationFor(flags(decisions)), event.question(),
                    event.options().stream().map(option -> new Choice(option.code(), option.text())).toList());
        }
        return new State(step, scenario.events().size(), current, decisions);
    }

    /** Guarda la decisión del evento pendiente. La hora la pone la base de datos. */
    @Transactional
    public Result decide(long exerciseId, String username, int eventNumber, String optionCode,
                         Role responsible, String reason, String disagreement) {
        // El bloqueo de la fila evita que dos solicitudes simultáneas decidan el mismo evento.
        String step = currentStep(exerciseId, username, true);
        int next = jdbc.queryForObject("select count(*) from decision where exercise_id = ?",
                Integer.class, exerciseId) + 1;
        if (!step.equals(SheetService.STEP_EVENTS) || eventNumber != next) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        Scenario.Option option = scenario.event(next).option(optionCode);
        if (option == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Instant decidedAt = jdbc.queryForObject("""
                insert into decision (exercise_id, event_number, option_code, responsible_id, reason, disagreement)
                select ?, ?, ?, id, ?, ? from participant where exercise_id = ? and role = ?
                returning decided_at
                """, (rs, row) -> rs.getTimestamp("decided_at").toInstant(),
                exerciseId, next, option.code(), note(reason), note(disagreement), exerciseId, responsible.name());

        if (next == scenario.events().size()) {
            jdbc.update("update exercise set current_step = ? where id = ?", STEP_PLAN, exerciseId);
        }
        return new Result(option.consequence(), decidedAt);
    }

    private String currentStep(long exerciseId, String username, boolean lock) {
        List<String> steps = jdbc.queryForList("""
                select current_step from exercise
                where id = ? and facilitator_id = (select id from facilitator where username = ?)
                """ + (lock ? " for update" : ""), String.class, exerciseId, username);
        if (steps.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return steps.get(0);
    }

    private List<Decided> decisions(long exerciseId) {
        return jdbc.query("""
                select d.event_number, d.option_code, p.role, d.decided_at
                from decision d join participant p on p.id = d.responsible_id
                where d.exercise_id = ? order by d.event_number
                """, (rs, row) -> {
            Scenario.Event event = scenario.event(rs.getInt("event_number"));
            Scenario.Option option = event.option(rs.getString("option_code"));
            return new Decided(event.number(), event.title(), option.code(), option.text(), option.consequence(),
                    Role.valueOf(rs.getString("role")), rs.getTimestamp("decided_at").toInstant());
        }, exerciseId);
    }

    private Set<String> flags(List<Decided> decisions) {
        return decisions.stream()
                .map(decided -> scenario.event(decided.eventNumber()).option(decided.optionCode()).sets())
                .filter(flag -> flag != null)
                .collect(Collectors.toSet());
    }

    private static String note(String value) {
        if (value == null) {
            return null;
        }
        String text = Text.trim(value);
        return text.isEmpty() ? null : text;
    }
}
