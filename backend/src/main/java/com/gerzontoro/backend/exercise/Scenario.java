package com.gerzontoro.backend.exercise;

import java.util.List;
import java.util.Set;

/** Escenario versionado (src/main/resources/scenario). Su texto de referencia es docs/escenario.md. */
record Scenario(String key, String version, List<Event> events, List<Task> tasks) {

    /** Tarea sugerida para el plan; {@code anciBasic} es null si no hay relación directa. */
    record Task(String id, int event, String action, Role responsible, String due, String anciBasic) {}

    record Event(int number, String time, String title, String situation, String question,
                 Variant variant, List<Option> options) {

        /** Situación según las marcas que dejaron las decisiones anteriores. */
        String situationFor(Set<String> flags) {
            if (variant == null) {
                return situation;
            }
            String extra = flags.contains(variant.flag()) ? variant.whenActive() : variant.whenInactive();
            return extra == null ? situation : situation + " " + extra;
        }

        Option option(String code) {
            return options.stream().filter(option -> option.code().equals(code)).findFirst().orElse(null);
        }
    }

    record Variant(String flag, String whenActive, String whenInactive) {}

    /** {@code sets} es la marca que activa la opción; puede ser null. */
    record Option(String code, String text, String consequence, String sets) {}

    Task task(String id) {
        return tasks.stream().filter(task -> task.id().equals(id)).findFirst().orElse(null);
    }

    Event event(int number) {
        return events.get(number - 1);
    }
}
