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
 * Crea la cuenta del facilitador al iniciar, desde variables de entorno.
 * No hay registro de usuarios: la versión 1 tiene una sola cuenta. La clave se guarda con hash
 * y nunca se escribe en el registro. Si falta una de las dos variables, no se crea nada.
 * La clave de la variable se aplica solo cuando cambia respecto de la última aplicada (EX-30): así un
 * cambio hecho desde la aplicación sobrevive a los reinicios y, si se olvida, se recupera cambiando la variable.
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

        List<String> lastApplied = jdbc.queryForList(
                "select env_password_hash from facilitator where username = ?", String.class, username);
        if (lastApplied.isEmpty()) {
            String hash = encoder.encode(password);
            jdbc.update("insert into facilitator (username, password_hash, env_password_hash) values (?, ?, ?)",
                    username, hash, hash);
            log.info("Cuenta del facilitador creada.");
        } else if (lastApplied.get(0) == null || !encoder.matches(password, lastApplied.get(0))) {
            String hash = encoder.encode(password);
            jdbc.update("update facilitator set password_hash = ?, env_password_hash = ? where username = ?",
                    hash, hash, username);
            log.info("Clave del facilitador actualizada desde la variable de entorno.");
        }
    }
}
