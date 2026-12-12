package com.gerzontoro.backend.exercise;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;

/** Carga el escenario al iniciar: si el archivo está mal, la aplicación no arranca. */
@Configuration
class ScenarioLoader {

    private static final String FILE = "scenario/distribuidora-v3.json";

    @Bean
    Scenario scenario(JsonMapper mapper) throws IOException {
        try (InputStream in = new ClassPathResource(FILE).getInputStream()) {
            Scenario scenario = mapper.readValue(in, Scenario.class);
            for (int i = 0; i < scenario.events().size(); i++) {
                if (scenario.events().get(i).number() != i + 1) {
                    throw new IllegalStateException("Los eventos de " + FILE + " deben ir numerados desde 1.");
                }
            }
            return scenario;
        }
    }
}
