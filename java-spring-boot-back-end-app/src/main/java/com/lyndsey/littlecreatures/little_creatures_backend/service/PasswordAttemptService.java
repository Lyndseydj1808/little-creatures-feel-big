package com.lyndsey.littlecreatures.little_creatures_backend.service;

import com.lyndsey.littlecreatures.little_creatures_backend.exceptions.TooManyAttemptsException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

// Counts wrong account passwords (at login and PIN reset) so nobody can keep guessing forever.
// The counts live in memory: they reset when the server restarts, and each server keeps its own.
@Service
public class PasswordAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_MILLIS = 15 * 60 * 1000L;
    // Once this many accounts are being tracked, old entries are cleared out before adding more
    private static final int CLEANUP_SIZE = 1000;

    private record Failures(int count, long lastFailedAt) {
        boolean isExpired(long now) {
            return now - lastFailedAt >= LOCK_MILLIS;
        }
    }

    private final Map<String, Failures> failuresByAccount = new HashMap<>();

    // Call before checking a password. Stops the request with a 429 if there were too many wrong tries.
    public synchronized void requireNotLocked(String account) {
        Failures failures = failuresByAccount.get(account);
        if (failures != null && failures.count() >= MAX_ATTEMPTS && !failures.isExpired(System.currentTimeMillis())) {
            throw new TooManyAttemptsException("Too many incorrect attempts. Try again later.");
        }
    }

    public synchronized void recordFailure(String account) {
        long now = System.currentTimeMillis();
        if (failuresByAccount.size() >= CLEANUP_SIZE) {
            failuresByAccount.values().removeIf(failures -> failures.isExpired(now));
        }

        Failures previous = failuresByAccount.get(account);
        int count = previous == null || previous.isExpired(now) ? 1 : previous.count() + 1;
        failuresByAccount.put(account, new Failures(count, now));
    }

    public synchronized void clear(String account) {
        failuresByAccount.remove(account);
    }
}
