package com.gerzontoro.backend;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * EX-17: las migraciones crean la base desde cero y aplican las reglas de docs/modelo-datos.md.
 * Cada prueba corre en una transacción que se revierte al terminar.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class MigrationsTest {

    @Autowired
    Flyway flyway;

    @Autowired
    JdbcTemplate jdbc;

    long exercise;
    long otherExercise;
    long owner;
    long it;
    long otherOwner;

    @Test
    void createsTheSchemaFromAnEmptyDatabase() {
        assertThat(flyway.info().applied()).hasSize(1);
        assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("1");

        List<String> tables = jdbc.queryForList(
                "select table_name from information_schema.tables "
                        + "where table_schema = 'public' and table_name <> 'flyway_schema_history' order by 1",
                String.class);
        assertThat(tables).containsExactly(
                "decision", "exercise", "facilitator", "participant",
                "plan_task", "sheet_answer", "survey_answer");
    }

    @BeforeEach
    void fictitiousData() {
        long facilitator = insert("insert into facilitator (username, password_hash) values ('demo', 'x') returning id");
        exercise = insertExercise(facilitator);
        otherExercise = insertExercise(facilitator);
        owner = insertParticipant(exercise, "OWNER");
        it = insertParticipant(exercise, "IT");
        otherOwner = insertParticipant(otherExercise, "OWNER");
        insertDecision(exercise, 1, "C", owner);
    }

    @Test
    void oneParticipantPerRole() {
        assertRejected(() -> insertParticipant(exercise, "OWNER"));
    }

    @Test
    void onlyKnownRoles() {
        assertRejected(() -> insertParticipant(exercise, "CEO"));
    }

    @Test
    void oneDecisionPerEvent() {
        assertRejected(() -> insertDecision(exercise, 1, "A", it));
    }

    @Test
    void responsibleBelongsToTheSameExercise() {
        assertRejected(() -> insertDecision(exercise, 2, "A", otherOwner));
    }

    @Test
    void onlyOptionsAToC() {
        assertRejected(() -> insertDecision(exercise, 2, "D", owner));
    }

    @Test
    void atMostFivePlanTasks() {
        jdbc.update("insert into plan_task (exercise_id, position, action) values (?, 5, 'x')", exercise);
        assertRejected(() -> jdbc.update(
                "insert into plan_task (exercise_id, position, action) values (?, 6, 'x')", exercise));
    }

    @Test
    void scoreBetweenOneAndFive() {
        jdbc.update("insert into survey_answer (participant_id, moment, question_code, score) values (?, 'AFTER', 'P6', 5)", owner);
        assertRejected(() -> jdbc.update(
                "insert into survey_answer (participant_id, moment, question_code, score) values (?, 'BEFORE', 'P1', 0)", owner));
    }

    @Test
    void oneAnswerPerSheetField() {
        jdbc.update("insert into sheet_answer (exercise_id, field_key) values (?, 'who_decides')", exercise);
        assertRejected(() -> jdbc.update(
                "insert into sheet_answer (exercise_id, field_key, value) values (?, 'who_decides', 'x')", exercise));
    }

    private long insertExercise(long facilitator) {
        return insert("insert into exercise (facilitator_id, scenario_key, scenario_version, status, current_step) "
                + "values (" + facilitator + ", 'distribuidora', '3', 'CREATED', '1') returning id");
    }

    private long insertParticipant(long exerciseId, String role) {
        return jdbc.queryForObject(
                "insert into participant (exercise_id, role) values (?, ?) returning id", Long.class, exerciseId, role);
    }

    private void insertDecision(long exerciseId, int event, String option, long responsible) {
        jdbc.update("insert into decision (exercise_id, event_number, option_code, responsible_id) values (?, ?, ?, ?)",
                exerciseId, event, option, responsible);
    }

    private long insert(String sql) {
        return jdbc.queryForObject(sql, Long.class);
    }

    private static void assertRejected(Runnable insert) {
        assertThatThrownBy(insert::run).isInstanceOf(DataIntegrityViolationException.class);
    }
}
