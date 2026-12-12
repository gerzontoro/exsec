package com.gerzontoro.backend.exercise;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
