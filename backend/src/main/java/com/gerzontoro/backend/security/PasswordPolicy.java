package com.gerzontoro.backend.security;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reglas para una contraseña nueva (ASVS V6.2): largo mínimo, sin reglas de composición y sin estar
 * entre las contraseñas más comunes. La lista (5.000 de 12 o más caracteres) y su licencia están en
 * src/main/resources/security.
 */
@Component
class PasswordPolicy {

    enum Problem { LENGTH, SAME, COMMON }

    private static final String COMMON_PASSWORDS = "security/contrasenas-comunes.txt";

    private final Set<String> common = loadCommonPasswords();

    /** Primer problema de {@code candidate}, o vacío si sirve. {@code current} es la clave que se reemplaza. */
    Optional<Problem> problemWith(String candidate, String current) {
        if (candidate.length() < FacilitatorBootstrap.MIN_PASSWORD_LENGTH
                || candidate.getBytes(StandardCharsets.UTF_8).length > FacilitatorBootstrap.MAX_PASSWORD_BYTES) {
            return Optional.of(Problem.LENGTH);
        }
        if (candidate.equals(current)) {
            return Optional.of(Problem.SAME);
        }
        if (common.contains(candidate.toLowerCase(Locale.ROOT))) {
            return Optional.of(Problem.COMMON);
        }
        return Optional.empty();
    }

    private static Set<String> loadCommonPasswords() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new ClassPathResource(COMMON_PASSWORDS).getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines()
                    .map(String::strip)
                    .filter(line -> !line.isEmpty())
                    .map(line -> line.toLowerCase(Locale.ROOT))
                    .collect(Collectors.toUnmodifiableSet());
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo leer " + COMMON_PASSWORDS, ex);
        }
    }
}
