package com.gerzontoro.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * EX-30: cambio de contraseña (ASVS V6.2.2 a V6.2.4). Pide la clave actual y limita los intentos
 * fallidos por cuenta, con el mismo límite que el ingreso. La clave se usa tal como llega, sin recortarla.
 */
@RestController
@RequestMapping("/api/auth")
class PasswordController {

    record PasswordRequest(String currentPassword, String newPassword) {}

    record Rejection(String reason) {}

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final LoginAttemptLimiter limiter;
    private final PasswordPolicy policy;

    PasswordController(JdbcTemplate jdbc, PasswordEncoder encoder, LoginAttemptLimiter limiter, PasswordPolicy policy) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.limiter = limiter;
        this.policy = policy;
    }

    @PutMapping("/password")
    ResponseEntity<?> change(@RequestBody PasswordRequest body, Authentication authentication,
                             HttpServletRequest request) {
        String username = authentication.getName();
        String limiterKey = "password:" + username;
        if (limiter.isBlocked(limiterKey)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(limiter.retryAfterSeconds(limiterKey)))
                    .build();
        }

        String current = body.currentPassword() == null ? "" : body.currentPassword();
        String next = body.newPassword() == null ? "" : body.newPassword();
        if (!currentMatches(username, current)) {
            limiter.recordFailure(limiterKey);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        limiter.recordSuccess(limiterKey);

        Optional<PasswordPolicy.Problem> problem = policy.problemWith(next, current);
        if (problem.isPresent()) {
            return ResponseEntity.badRequest().body(new Rejection(problem.get().name()));
        }

        jdbc.update("update facilitator set password_hash = ? where username = ?", encoder.encode(next), username);
        request.changeSessionId(); // la sesión sigue abierta, con un identificador nuevo
        return ResponseEntity.noContent().build();
    }

    private boolean currentMatches(String username, String current) {
        // Una clave de más de 72 bytes no puede ser la guardada: no se la pasa a bcrypt.
        if (current.getBytes(StandardCharsets.UTF_8).length > FacilitatorBootstrap.MAX_PASSWORD_BYTES) {
            return false;
        }
        List<String> hashes = jdbc.queryForList(
                "select password_hash from facilitator where username = ?", String.class, username);
        return !hashes.isEmpty() && encoder.matches(current, hashes.get(0));
    }
}
