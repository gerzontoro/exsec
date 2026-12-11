package com.gerzontoro.backend.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Crea (o actualiza) la cuenta del facilitador al iniciar, desde variables de entorno.
 * No hay registro de usuarios: la versión 1 tiene una sola cuenta. La clave se guarda con hash
 * y nunca se escribe en el registro. Si falta una de las dos variables, no se crea nada.
 */
@Component
class FacilitatorBootstrap implements ApplicationRunner {

    static final int MIN_PASSWORD_LENGTH = 12;
    /** bcrypt solo considera los primeros 72 bytes. */
    static final int MAX_PASSWORD_BYTES = 72;

    private static final Logger log = LoggerFactory.getLogger(FacilitatorBootstrap.class);

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    FacilitatorBootstrap(JdbcTemplate jdbc, PasswordEncoder encoder,
                         @Value("${exsec.facilitator.username:}") String username,
                         @Value("${exsec.facilitator.password:}") String password) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        ensureAccount();
    }

    void ensureAccount() {
        if (username.isBlank() && password.isEmpty()) {
            log.info("No se configuró la cuenta del facilitador: nadie podrá iniciar sesión.");
            return;
        }
        if (username.isBlank()) {
            throw new IllegalStateException("Falta EXSEC_FACILITATOR_USERNAME.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH
                || password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new IllegalStateException("EXSEC_FACILITATOR_PASSWORD debe tener al menos "
                    + MIN_PASSWORD_LENGTH + " caracteres y como máximo " + MAX_PASSWORD_BYTES + " bytes.");
        }

        List<String> hashes = jdbc.queryForList(
                "select password_hash from facilitator where username = ?", String.class, username);
        if (hashes.isEmpty()) {
            jdbc.update("insert into facilitator (username, password_hash) values (?, ?)",
                    username, encoder.encode(password));
            log.info("Cuenta del facilitador creada.");
        } else if (!encoder.matches(password, hashes.get(0))) {
            jdbc.update("update facilitator set password_hash = ? where username = ?",
                    encoder.encode(password), username);
            log.info("Clave del facilitador actualizada.");
        }
    }
}
