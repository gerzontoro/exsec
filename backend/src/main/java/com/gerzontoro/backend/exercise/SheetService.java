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
    private static final String NOT_DEFINED = "NO DEFINIDO";

    /**
     * Los datos de docs/ficha-emergencia.md; cada contacto son dos, nombre y teléfono (EX-39).
     * La fila del CSIRT es fija y no se guarda.
     */
    static final List<String> FIELDS = List.of(
            "who_leads", "who_substitutes", "who_disconnects", "who_approves_spend",
            "contact_owner_name", "contact_owner_phone", "contact_it_name", "contact_it_phone",
            "contact_billing_name", "contact_billing_phone", "contact_internet_name", "contact_internet_phone",
            "contact_bank_name", "contact_bank_phone",
            "backup_what", "backup_location", "backup_offline", "backup_frequency", "backup_last_check",
            "backup_restore_tested", "backup_who_restores",
            "continuity_critical", "continuity_manual", "continuity_channel");

    /** Sin estos no se avanza (EX-39). "NO DEFINIDO" cuenta como respuesta, aunque quede pendiente. */
    static final List<String> REQUIRED = List.of("who_leads", "contact_it_name", "contact_it_phone", "backup_location");

    private static final String YES = "Sí";
    private static final String NO = "No";

    private final JdbcTemplate jdbc;

    SheetService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Solo campos conocidos con texto válido, los obligatorios respondidos y las opciones previstas. */
    static boolean isValid(Map<String, String> answers) {
        return answers.entrySet().stream()
                .allMatch(answer -> FIELDS.contains(answer.getKey()) && Text.isValid(answer.getValue()))
                && REQUIRED.stream().noneMatch(field -> isBlank(answers.get(field)))
                && isChoice(answers.get("backup_offline"), false)
                && isChoice(answers.get("backup_restore_tested"), true);
    }

    private static boolean isBlank(String value) {
        return value == null || Text.trim(value).isEmpty();
    }

    /** Sí, No o sin definir. Con "withDetail" se admite además cuándo: "Sí, en marzo". */
    private static boolean isChoice(String value, boolean withDetail) {
        String text = normalize(value);
        return text == null || text.equals(YES) || text.equals(NO) || (withDetail && text.startsWith(YES + ", "));
    }

    /**
     * Reemplaza la ficha completa. La primera vez deja el ejercicio listo para los eventos.
     * Devuelve los campos pendientes, o vacío si el ejercicio no existe o es de otro facilitador.
     */
    @Transactional
    public Optional<List<String>> save(long exerciseId, String username, Map<String, String> answers) {
        // Primero se actualiza el ejercicio: comprueba el dueño y ordena dos guardados simultáneos.
        int owned = jdbc.update("""
                update exercise set current_step = case when current_step = 'SHEET' then ? else current_step end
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

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String text = Text.trim(value);
        return text.isEmpty() || text.equalsIgnoreCase(NOT_DEFINED) ? null : text;
    }
}
