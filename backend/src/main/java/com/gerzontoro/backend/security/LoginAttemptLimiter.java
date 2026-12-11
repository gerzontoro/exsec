package com.gerzontoro.backend.security;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Bloquea temporalmente a quien falla muchas veces al iniciar sesión (amenaza A1).
 * Después de {@code maxFailures} fallos dentro de {@code window} se bloquea durante {@code lockout}.
 * Guarda todo en memoria: sirve para un solo contenedor, como en la versión 1.
 * Límite conocido: no frena un ataque repartido entre muchas direcciones.
 */
@Component
class LoginAttemptLimiter {

    private static final int MAX_TRACKED_KEYS = 10_000;

    private record Entry(int failures, Instant windowStart, Instant blockedUntil) {}

    private final Clock clock;
    private final int maxFailures;
    private final Duration window;
    private final Duration lockout;
    private final Map<String, Entry> entries = new HashMap<>();

    LoginAttemptLimiter() {
        this(Clock.systemUTC(), 5, Duration.ofMinutes(15), Duration.ofMinutes(15));
    }

    LoginAttemptLimiter(Clock clock, int maxFailures, Duration window, Duration lockout) {
        this.clock = clock;
        this.maxFailures = maxFailures;
        this.window = window;
        this.lockout = lockout;
    }

    synchronized boolean isBlocked(String key) {
        return retryAfterSeconds(key) > 0;
    }

    /** Segundos que faltan para poder reintentar; 0 si no está bloqueado. */
    synchronized long retryAfterSeconds(String key) {
        Entry entry = entries.get(key);
        if (entry == null || entry.blockedUntil() == null) {
            return 0;
        }
        Instant now = clock.instant();
        if (!now.isBefore(entry.blockedUntil())) {
            entries.remove(key);
            return 0;
        }
        return Duration.between(now, entry.blockedUntil()).toSeconds() + 1;
    }

    synchronized void recordFailure(String key) {
        Instant now = clock.instant();
        Entry entry = entries.get(key);
        if (entry == null || !now.isBefore(entry.windowStart().plus(window))) {
            if (entry == null && entries.size() >= MAX_TRACKED_KEYS) {
                removeExpired(now);
                if (entries.size() >= MAX_TRACKED_KEYS) {
                    return; // no se sigue la pista de claves nuevas para no agotar la memoria
                }
            }
            entry = new Entry(0, now, null);
        }
        int failures = entry.failures() + 1;
        Instant blockedUntil = failures >= maxFailures ? now.plus(lockout) : null;
        entries.put(key, new Entry(failures, entry.windowStart(), blockedUntil));
    }

    synchronized void recordSuccess(String key) {
        entries.remove(key);
    }

    private void removeExpired(Instant now) {
        entries.values().removeIf(e -> e.blockedUntil() != null
                ? !now.isBefore(e.blockedUntil())
                : !now.isBefore(e.windowStart().plus(window)));
    }
}
