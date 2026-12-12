package com.gerzontoro.backend.exercise;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Guarda la ficha de emergencia (EX-22). Un dato sin definir se guarda como null. */
@Service
class SheetService {

    static final String STEP_EVENTS = "EVENTS";
    static final int MAX_VALUE_LENGTH = 500;
    private static final String NOT_DEFINED = "NO DEFINIDO";

    /** Las 19 filas de docs/ficha-emergencia.md. La del CSIRT es fija y no se guarda. */
    static final List<String> FIELDS = List.of(
            "who_leads", "who_substitutes", "who_disconnects", "who_approves_spend",
            "contact_owner", "contact_it", "contact_billing", "contact_internet", "contact_bank",
            "backup_what", "backup_location", "backup_offline", "backup_frequency", "backup_last_check",
            "backup_restore_tested", "backup_who_restores",
            "continuity_critical", "continuity_manual", "continuity_channel");

    private final JdbcTemplate jdbc;

    SheetService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Solo campos conocidos, sin caracteres nulos (PostgreSQL no los admite) y de largo limitado. */
    static boolean isValid(Map<String, String> answers) {
        return answers.entrySet().stream().allMatch(answer -> FIELDS.contains(answer.getKey())
                && (answer.getValue() == null || (answer.getValue().indexOf('\0') < 0
                && trim(answer.getValue()).length() <= MAX_VALUE_LENGTH)));
    }

    /**
     * Reemplaza la ficha completa y deja el ejercicio listo para los eventos.
     * Devuelve los campos pendientes, o vacío si el ejercicio no existe o es de otro facilitador.
     */
    @Transactional
    public Optional<List<String>> save(long exerciseId, String username, Map<String, String> answers) {
        // Primero se actualiza el ejercicio: comprueba el dueño y ordena dos guardados simultáneos.
        int owned = jdbc.update("""
                update exercise set current_step = ?
                where id = ? and facilitator_id = (select id from facilitator where username = ?)
                """, STEP_EVENTS, exerciseId, username);
        if (owned == 0) {
            return Optional.empty();
        }

        List<String> pending = new ArrayList<>();
        for (String field : FIELDS) {
            String value = normalize(answers.get(field));
            if (value == null) {
                pending.add(field);
            }
            jdbc.update("""
                    insert into sheet_answer (exercise_id, field_key, value) values (?, ?, ?)
                    on conflict (exercise_id, field_key) do update set value = excluded.value
                    """, exerciseId, field, value);
        }
        return Optional.of(pending);
    }

    /** Recorta como la pantalla: también los espacios no separables, que strip() deja. */
    private static String trim(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && isBlank(value.charAt(start))) {
            start++;
        }
        while (end > start && isBlank(value.charAt(end - 1))) {
            end--;
        }
        return value.substring(start, end);
    }

    private static boolean isBlank(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '\uFEFF';
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String text = trim(value);
        return text.isEmpty() || text.equalsIgnoreCase(NOT_DEFINED) ? null : text;
    }
}
