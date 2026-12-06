package com.eshoppingzone.profile.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {

    /** A clock the test can move forward. */
    private static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T10:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public java.time.ZoneId getZone() {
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

    @Test
    void locksAfterMaxFailuresThenUnlocksAfterTheLockPeriod() {
        MutableClock clock = new MutableClock();
        LoginAttemptService service = new LoginAttemptService(3, Duration.ofMinutes(15), clock);

        service.recordFailure("A@x.com");
        service.recordFailure("a@x.com");
        assertEquals(0, service.minutesLocked("a@x.com"), "not locked before the limit");

        service.recordFailure("a@x.com");
        assertEquals(15, service.minutesLocked("a@x.com"));

        clock.advance(Duration.ofMinutes(14));
        assertEquals(1, service.minutesLocked("a@x.com"));

        clock.advance(Duration.ofMinutes(2));
        assertEquals(0, service.minutesLocked("a@x.com"), "lock expires");
    }

    @Test
    void successResetsTheCounterAndOtherEmailsAreUnaffected() {
        LoginAttemptService service = new LoginAttemptService(2, Duration.ofMinutes(15), new MutableClock());

        service.recordFailure("a@x.com");
        service.recordSuccess("a@x.com");
        service.recordFailure("a@x.com");
        assertEquals(0, service.minutesLocked("a@x.com"), "counter was reset by the success");

        service.recordFailure("b@x.com");
        service.recordFailure("b@x.com");
        assertTrue(service.minutesLocked("b@x.com") > 0);
        assertEquals(0, service.minutesLocked("a@x.com"));
    }
}
