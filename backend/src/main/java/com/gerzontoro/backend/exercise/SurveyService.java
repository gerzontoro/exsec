package com.gerzontoro.backend.exercise;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Preguntas antes y después (EX-27). Las iniciales se cierran al decidir el primer evento y las finales se abren
 * al decidir el último, para que nadie ajuste las iniciales viendo el resultado.
 */
@Service
class SurveyService {

    static final List<String> QUESTIONS = List.of("P1", "P2", "P3", "P4", "P5", "P6");
    private static final int MIN_SCORE = 1;
    private static final int MAX_SCORE = 5;

    enum Moment {
        BEFORE, AFTER;

        static Moment parse(String text) {
            return switch (text) {
                case "before" -> BEFORE;
                case "after" -> AFTER;
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            };
        }
    }

    /** Puntajes por rol y pregunta. {@code before} y {@code after} son null mientras no se responden. */
    record Survey(Map<Role, Map<String, Integer>> before, Map<Role, Map<String, Integer>> after, String whoDecides) {}

    private final JdbcTemplate jdbc;

    SurveyService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public Survey survey(long exerciseId, String username) {
        List<String> whoDecides = jdbc.queryForList("""
                select who_decides_answer from exercise
                where id = ? and facilitator_id = (select id from facilitator where username = ?)
                """, String.class, exerciseId, username);
        if (whoDecides.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return new Survey(scores(exerciseId, Moment.BEFORE), scores(exerciseId, Moment.AFTER), whoDecides.get(0));
    }

    private Map<Role, Map<String, Integer>> scores(long exerciseId, Moment moment) {
        Map<Role, Map<String, Integer>> byRole = new EnumMap<>(Role.class);
        jdbc.query("""
                select p.role, s.question_code, s.score from survey_answer s
                join participant p on p.id = s.participant_id
                where p.exercise_id = ? and s.moment = ? order by s.question_code
                """, rs -> {
            byRole.computeIfAbsent(Role.valueOf(rs.getString("role")), role -> new LinkedHashMap<>())
                    .put(rs.getString("question_code"), rs.getInt("score"));
        }, exerciseId, moment.name());
        return byRole.isEmpty() ? null : byRole;
    }

    /** Reemplaza las 18 respuestas del momento, así un reintento no duplica ni falla. */
    @Transactional
    public void save(long exerciseId, String username, Moment moment, JsonNode scores, String whoDecides) {
        Map<Role, Map<String, Integer>> parsed = parse(scores);
        boolean answerAllowed = moment == Moment.AFTER ? Text.isValid(whoDecides) : whoDecides == null;
        if (parsed == null || !answerAllowed) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        requireMoment(exerciseId, username, moment);

        Map<Role, Long> participants = new EnumMap<>(Role.class);
        jdbc.query("select id, role from participant where exercise_id = ?",
                rs -> {
                    participants.put(Role.valueOf(rs.getString("role")), rs.getLong("id"));
                }, exerciseId);
        jdbc.update("""
                delete from survey_answer where moment = ?
                and participant_id in (select id from participant where exercise_id = ?)
                """, moment.name(), exerciseId);
        List<Object[]> rows = new ArrayList<>();
        parsed.forEach((role, answers) -> answers.forEach((question, score) ->
                rows.add(new Object[] {participants.get(role), moment.name(), question, score})));
        jdbc.batchUpdate("""
                insert into survey_answer (participant_id, moment, question_code, score) values (?, ?, ?, ?)
                """, rows);
        if (moment == Moment.AFTER) {
            String answer = whoDecides == null ? null : Text.trim(whoDecides);
            jdbc.update("update exercise set who_decides_answer = ? where id = ?",
                    answer == null || answer.isEmpty() ? null : answer, exerciseId);
        }
    }

    /** Debe haber exactamente los tres roles y las seis preguntas, con enteros de 1 a 5. Si no, null. */
    private static Map<Role, Map<String, Integer>> parse(JsonNode scores) {
        if (scores == null || !scores.isObject() || scores.size() != Role.values().length) {
            return null;
        }
        Map<Role, Map<String, Integer>> byRole = new EnumMap<>(Role.class);
        for (Role role : Role.values()) {
            JsonNode answers = scores.get(role.name());
            if (answers == null || !answers.isObject() || answers.size() != QUESTIONS.size()) {
                return null;
            }
            Map<String, Integer> perQuestion = new LinkedHashMap<>();
            for (String question : QUESTIONS) {
                JsonNode score = answers.get(question);
                if (score == null || !score.isInt() || score.intValue() < MIN_SCORE || score.intValue() > MAX_SCORE) {
                    return null;
                }
                perQuestion.put(question, score.intValue());
            }
            byRole.put(role, perQuestion);
        }
        return byRole;
    }

    private void requireMoment(long exerciseId, String username, Moment moment) {
        List<String> steps = jdbc.queryForList("""
                select current_step from exercise
                where id = ? and facilitator_id = (select id from facilitator where username = ?) for update
                """, String.class, exerciseId, username);
        if (steps.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String step = steps.get(0);
        boolean open = moment == Moment.AFTER
                ? step.equals(DecisionService.STEP_PLAN)
                : step.equals(SheetService.STEP_EVENTS) && decided(exerciseId) == 0;
        if (!open) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    private int decided(long exerciseId) {
        return jdbc.queryForObject("select count(*) from decision where exercise_id = ?", Integer.class, exerciseId);
    }
}
