package com.gerzontoro.backend;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** EX-39: los contactos ya guardados pasan al campo del nombre. Usa un esquema aparte, que borra al terminar. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SheetContactsMigrationTest {

    private static final String SCHEMA = "migracion_contactos";

    @Autowired
    Flyway flyway;

    @Autowired
    JdbcTemplate jdbc;

    @AfterEach
    void dropSchema() {
        jdbc.execute("drop schema if exists " + SCHEMA + " cascade");
    }

    @Test
    void savedContactsMoveToTheNameField() {
        migrateUpTo("2");
        long facilitator = jdbc.queryForObject("insert into " + SCHEMA
                + ".facilitator (username, password_hash) values ('demo', 'x') returning id", Long.class);
        long exercise = jdbc.queryForObject("insert into " + SCHEMA
                + ".exercise (facilitator_id, scenario_key, scenario_version, status, current_step) "
                + "values (?, 'distribuidora', '3', 'IN_PROGRESS', 'EVENTS') returning id", Long.class, facilitator);
        for (String key : List.of("contact_owner", "contact_it", "contact_billing", "contact_internet",
                "contact_bank", "who_leads")) {
            jdbc.update("insert into " + SCHEMA + ".sheet_answer (exercise_id, field_key, value) values (?, ?, ?)",
                    exercise, key, "dato de " + key);
        }

        migrateUpTo("latest");

        assertThat(jdbc.queryForList("select field_key || '=' || value from " + SCHEMA + ".sheet_answer order by field_key",
                String.class)).containsExactly(
                "contact_bank_name=dato de contact_bank",
                "contact_billing_name=dato de contact_billing",
                "contact_internet_name=dato de contact_internet",
                "contact_it_name=dato de contact_it",
                "contact_owner_name=dato de contact_owner",
                "who_leads=dato de who_leads");
    }

    private void migrateUpTo(String version) {
        Flyway.configure().configuration(flyway.getConfiguration()).schemas(SCHEMA).target(version).load().migrate();
    }
}
