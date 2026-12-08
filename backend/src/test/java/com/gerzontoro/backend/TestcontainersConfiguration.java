package com.gerzontoro.backend;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Levanta un PostgreSQL vacío en Docker para las pruebas.
 * Usa la misma versión mayor que Neon asigna a proyectos nuevos (18).
 * {@code @ServiceConnection} entrega la URL, usuario y clave a Spring,
 * así las pruebas no dependen de variables de entorno ni de una base externa.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:18-alpine"));
    }
}
