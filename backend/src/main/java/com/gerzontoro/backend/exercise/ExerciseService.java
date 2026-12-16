package com.gerzontoro.backend.exercise;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Crea ejercicios (EX-21). Solo se llama cuando los tres roles ya están asignados. */
@Service
class ExerciseService {

    static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    static final String STEP_SHEET = "SHEET";

    /** Primer escenario, versión de docs/escenario.md. */
    private static final String SCENARIO_KEY = "distribuidora";
    private static final String SCENARIO_VERSION = "3";

    private final JdbcTemplate jdbc;

    ExerciseService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** El ejercicio y sus participantes se guardan juntos: o quedan los cuatro registros o ninguno. */
    @Transactional
    public long start(String username) {
        long id = jdbc.queryForObject("""
                insert into exercise (facilitator_id, scenario_key, scenario_version, status, current_step, started_at)
                select id, ?, ?, ?, ?, now() from facilitator where username = ?
                returning id
                """, Long.class, SCENARIO_KEY, SCENARIO_VERSION, STATUS_IN_PROGRESS, STEP_SHEET, username);

        for (Role role : Role.values()) {
            jdbc.update("insert into participant (exercise_id, role) values (?, ?)", id, role.name());
        }
        return id;
    }

    /** Lo necesario para retomar: el ejercicio, la ficha guardada y qué preguntas ya se respondieron. */
    record Resumable(long id, String status, String currentStep, Map<String, String> answers,
                     boolean beforeAnswered, boolean afterAnswered) {}

    /** EX-28: el ejercicio más reciente de este facilitador (nunca el de otro), terminado o no. */
    @Transactional(readOnly = true)
    public Optional<Resumable> findCurrent(String username) {
        List<Resumable> found = jdbc.query("""
                select e.id, e.status, e.current_step,
                  exists (select 1 from survey_answer s join participant p on p.id = s.participant_id
                          where p.exercise_id = e.id and s.moment = 'BEFORE') as before_answered,
                  exists (select 1 from survey_answer s join participant p on p.id = s.participant_id
                          where p.exercise_id = e.id and s.moment = 'AFTER') as after_answered
                from exercise e join facilitator f on f.id = e.facilitator_id
                where f.username = ?
                order by e.id desc limit 1
                """, (rs, row) -> new Resumable(rs.getLong("id"), rs.getString("status"),
                rs.getString("current_step"), Map.of(),
                rs.getBoolean("before_answered"), rs.getBoolean("after_answered")), username);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Resumable base = found.get(0);
        Map<String, String> answers = new LinkedHashMap<>();
        jdbc.query("select field_key, value from sheet_answer where exercise_id = ? and value is not null order by field_key",
                rs -> { answers.put(rs.getString("field_key"), rs.getString("value")); }, base.id());
        return Optional.of(new Resumable(base.id(), base.status(), base.currentStep(), answers,
                base.beforeAnswered(), base.afterAnswered()));
    }
}
