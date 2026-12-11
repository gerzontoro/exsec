package com.gerzontoro.backend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

/** Lógica pura, sin Spring ni base de datos. */
class LoginAttemptLimiterTest {

    /** Reloj que avanza solo cuando la prueba lo pide. */
    static class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-12-10T12:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    MutableClock clock;
    LoginAttemptLimiter limiter;

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        limiter = new LoginAttemptLimiter(clock, 5, Duration.ofMinutes(10), Duration.ofMinutes(15));
    }

    private void fail(String key, int times) {
        for (int i = 0; i < times; i++) {
            limiter.recordFailure(key);
        }
    }

    @Test
    void startsUnblocked() {
        assertThat(limiter.isBlocked("a")).isFalse();
        assertThat(limiter.retryAfterSeconds("a")).isZero();
    }

    @Test
    void fourFailuresDoNotBlock() {
        fail("a", 4);
        assertThat(limiter.isBlocked("a")).isFalse();
    }

    @Test
    void fifthFailureBlocks() {
        fail("a", 5);
        assertThat(limiter.isBlocked("a")).isTrue();
        assertThat(limiter.retryAfterSeconds("a")).isBetween(890L, 901L);
    }

    @Test
    void blockEndsAfterTheLockoutTime() {
        fail("a", 5);
        clock.advance(Duration.ofMinutes(15).plusSeconds(1));
        assertThat(limiter.isBlocked("a")).isFalse();
    }

    @Test
    void keysAreIndependent() {
        fail("a", 5);
        assertThat(limiter.isBlocked("b")).isFalse();
    }

    @Test
    void successClearsTheFailures() {
        fail("a", 4);
        limiter.recordSuccess("a");
        fail("a", 4);
        assertThat(limiter.isBlocked("a")).isFalse();
    }

    @Test
    void failuresOutsideTheWindowDoNotAccumulate() {
        fail("a", 4);
        clock.advance(Duration.ofMinutes(11));
        fail("a", 4);
        assertThat(limiter.isBlocked("a")).isFalse();
    }

    @Test
    void failuresWhileBlockedKeepItBlocked() {
        fail("a", 7);
        assertThat(limiter.isBlocked("a")).isTrue();
    }
}
