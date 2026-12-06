package com.eshoppingzone.profile.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Basic brute-force protection: after too many failed logins for an email the account is locked for a while.
 * State is kept in memory, which is enough for a single profile-service instance.
 */
@Service
public class LoginAttemptService {

    private static final class Attempts {
        int failures;
        Instant lockedUntil;
    }

    private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final int maxAttempts;
    private final Duration lockDuration;
    private final Clock clock;

    @Autowired
    public LoginAttemptService(@Value("${security.login.max-attempts:5}") int maxAttempts,
                               @Value("${security.login.lock-minutes:15}") long lockMinutes) {
        this(maxAttempts, Duration.ofMinutes(lockMinutes), Clock.systemUTC());
    }

    LoginAttemptService(int maxAttempts, Duration lockDuration, Clock clock) {
        this.maxAttempts = maxAttempts;
        this.lockDuration = lockDuration;
        this.clock = clock;
    }

    /** Minutes still to wait (rounded up), or 0 when the email may try to log in. */
    public long minutesLocked(String email) {
        Attempts a = attempts.get(key(email));
        if (a == null || a.lockedUntil == null) {
            return 0;
        }
        Instant now = clock.instant();
        if (!now.isBefore(a.lockedUntil)) {
            attempts.remove(key(email));
            return 0;
        }
        return Math.max(1, (Duration.between(now, a.lockedUntil).getSeconds() + 59) / 60);
    }

    public void recordFailure(String email) {
        attempts.compute(key(email), (k, a) -> {
            Attempts next = a == null ? new Attempts() : a;
            next.failures++;
            if (next.failures >= maxAttempts) {
                next.lockedUntil = clock.instant().plus(lockDuration);
                next.failures = 0;
            }
            return next;
        });
    }

    public void recordSuccess(String email) {
        attempts.remove(key(email));
    }

    private static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
