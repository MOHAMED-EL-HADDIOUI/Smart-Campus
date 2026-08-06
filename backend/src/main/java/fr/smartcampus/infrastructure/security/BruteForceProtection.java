package fr.smartcampus.infrastructure.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Enterprise brute-force protection with progressive delays.
 * Implements account lockout, progressive delays, and abuse detection.
 */
@org.springframework.stereotype.Component
@Slf4j
public class BruteForceProtection {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION_MS = 15 * 60 * 1000; // 15 minutes
    private static final int PROGRESSIVE_DELAY_BASE = 1000; // 1 second
    private static final int MAX_PROGRESSIVE_DELAY = 30000; // 30 seconds

    private final Cache<String, FailedLoginAttempts> failedAttemptsCache;
    private final Cache<String, Boolean> blockedCache;

    public BruteForceProtection() {
        this.failedAttemptsCache = Caffeine.newBuilder()
                .maximumSize(100000)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .build();

        this.blockedCache = Caffeine.newBuilder()
                .maximumSize(10000)
                .expireAfterWrite(LOCKOUT_DURATION_MS, TimeUnit.MILLISECONDS)
                .build();
    }

    /**
     * Check if a login attempt is allowed.
     */
    public LoginAttemptResult checkLoginAllowed(String identifier) {
        // Check if blocked
        if (Boolean.TRUE.equals(blockedCache.getIfPresent(identifier))) {
            log.warn("Blocked login attempt for: {}", identifier);
            return LoginAttemptResult.blocked("Account temporarily locked due to too many failed attempts");
        }

        FailedLoginAttempts attempts = failedAttemptsCache.get(identifier, k -> new FailedLoginAttempts());

        // Check if locked
        if (attempts.isLocked()) {
            long remainingLockTime = attempts.getRemainingLockTime();
            log.warn("Login attempt for locked account: {} ({}ms remaining)", identifier, remainingLockTime);
            return LoginAttemptResult.locked(remainingLockTime);
        }

        // Calculate progressive delay
        int delay = calculateProgressiveDelay(attempts.count());

        return LoginAttemptResult.allowed(delay);
    }

    /**
     * Record a failed login attempt.
     */
    public void recordFailedAttempt(String identifier) {
        FailedLoginAttempts attempts = failedAttemptsCache.get(identifier, k -> new FailedLoginAttempts());
        attempts.increment();

        if (attempts.count() >= MAX_FAILED_ATTEMPTS) {
            attempts.lock();
            blockedCache.put(identifier, true);
            log.warn("Account locked due to {} failed attempts: {}", attempts.count(), identifier);
        }

        failedAttemptsCache.put(identifier, attempts);
    }

    /**
     * Reset failed attempts after successful login.
     */
    public void resetFailedAttempts(String identifier) {
        failedAttemptsCache.invalidate(identifier);
        log.debug("Reset failed attempts for: {}", identifier);
    }

    /**
     * Check if an identifier is currently blocked.
     */
    public boolean isBlocked(String identifier) {
        return Boolean.TRUE.equals(blockedCache.getIfPresent(identifier));
    }

    /**
     * Manually unblock an identifier.
     */
    public void unblock(String identifier) {
        blockedCache.invalidate(identifier);
        failedAttemptsCache.invalidate(identifier);
        log.info("Manually unblocked: {}", identifier);
    }

    private int calculateProgressiveDelay(int failedAttempts) {
        if (failedAttempts <= 1) return 0;
        return Math.min(PROGRESSIVE_DELAY_BASE * (int) Math.pow(2, failedAttempts - 1), MAX_PROGRESSIVE_DELAY);
    }

    private static class FailedLoginAttempts {
        private final AtomicInteger count = new AtomicInteger(0);
        private volatile Instant lockedAt;

        public int increment() {
            return count.incrementAndGet();
        }

        public int count() {
            return count.get();
        }

        public void lock() {
            this.lockedAt = Instant.now();
        }

        public boolean isLocked() {
            return lockedAt != null && Instant.now().toEpochMilli() - lockedAt.toEpochMilli() < LOCKOUT_DURATION_MS;
        }

        public long getRemainingLockTime() {
            if (!isLocked()) return 0;
            return LOCKOUT_DURATION_MS - (Instant.now().toEpochMilli() - lockedAt.toEpochMilli());
        }
    }

    public record LoginAttemptResult(boolean allowed, String reason, int delayMs) {
        public static LoginAttemptResult allowed(int delayMs) {
            return new LoginAttemptResult(true, null, delayMs);
        }

        public static LoginAttemptResult locked(long remainingMs) {
            return new LoginAttemptResult(false, "Account locked", (int) remainingMs);
        }

        public static LoginAttemptResult blocked(String reason) {
            return new LoginAttemptResult(false, reason, 0);
        }
    }
}
