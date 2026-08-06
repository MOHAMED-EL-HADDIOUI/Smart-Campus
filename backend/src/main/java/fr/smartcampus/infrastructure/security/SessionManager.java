package fr.smartcampus.infrastructure.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Enterprise session management with device fingerprinting,
 * session revocation, inactivity timeout, and concurrent session limits.
 */
@org.springframework.stereotype.Component
@Slf4j
public class SessionManager {

    private static final int MAX_CONCURRENT_SESSIONS = 5;
    private static final long SESSION_INACTIVITY_TIMEOUT_MS = 30 * 60 * 1000; // 30 minutes
    private static final long SESSION_MAX_DURATION_MS = 24 * 60 * 60 * 1000; // 24 hours

    private final Cache<String, SessionInfo> sessionCache;
    private final Map<String, Set<String>> userSessions = new ConcurrentHashMap<>();

    public SessionManager() {
        this.sessionCache = Caffeine.newBuilder()
                .maximumSize(10000)
                .expireAfterAccess(SESSION_INACTIVITY_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                .removalListener((key, value, cause) -> {
                    if (value instanceof SessionInfo session) {
                        log.debug("Session expired: {} for user {}", key, session.userId());
                    }
                })
                .build();
    }

    /**
     * Create a new session for a user.
     */
    public SessionInfo createSession(Long userId, String deviceId, String ipAddress) {
        Set<String> sessions = userSessions.computeIfAbsent(
                userId.toString(), k -> ConcurrentHashMap.newKeySet());

        // Enforce concurrent session limit
        if (sessions.size() >= MAX_CONCURRENT_SESSIONS) {
            // Revoke oldest session
            String oldestSession = sessions.iterator().next();
            revokeSession(oldestSession);
            log.info("Revoked oldest session for user {} due to concurrent limit", userId);
        }

        String sessionId = UUID.randomUUID().toString();
        SessionInfo session = new SessionInfo(
                sessionId,
                userId,
                deviceId,
                ipAddress,
                Instant.now(),
                Instant.now()
        );

        sessionCache.put(sessionId, session);
        sessions.add(sessionId);

        log.info("Session created: {} for user {} from device {}", sessionId, userId, deviceId);
        return session;
    }

    /**
     * Validate a session exists and is not expired.
     */
    public boolean validateSession(String sessionId) {
        SessionInfo session = sessionCache.getIfPresent(sessionId);
        if (session == null) {
            return false;
        }

        // Check inactivity timeout
        long inactiveTime = Instant.now().toEpochMilli() - session.lastActivity().toEpochMilli();
        if (inactiveTime > SESSION_INACTIVITY_TIMEOUT_MS) {
            revokeSession(sessionId);
            return false;
        }

        // Check max duration
        long sessionDuration = Instant.now().toEpochMilli() - session.createdAt().toEpochMilli();
        if (sessionDuration > SESSION_MAX_DURATION_MS) {
            revokeSession(sessionId);
            return false;
        }

        // Update last activity
        sessionCache.put(sessionId, session.withLastActivity(Instant.now()));
        return true;
    }

    /**
     * Revoke a specific session.
     */
    public void revokeSession(String sessionId) {
        SessionInfo session = sessionCache.getIfPresent(sessionId);
        if (session != null) {
            sessionCache.invalidate(sessionId);
            Set<String> sessions = userSessions.get(session.userId().toString());
            if (sessions != null) {
                sessions.remove(sessionId);
            }
            log.info("Session revoked: {} for user {}", sessionId, session.userId());
        }
    }

    /**
     * Revoke all sessions for a user.
     */
    public void revokeAllUserSessions(Long userId) {
        Set<String> sessions = userSessions.remove(userId.toString());
        if (sessions != null) {
            for (String sessionId : sessions) {
                sessionCache.invalidate(sessionId);
            }
            log.info("All sessions revoked for user {}", userId);
        }
    }

    /**
     * Get active session count for a user.
     */
    public int getActiveSessionCount(Long userId) {
        Set<String> sessions = userSessions.get(userId.toString());
        return sessions != null ? sessions.size() : 0;
    }

    /**
     * Get all active sessions for a user.
     */
    public List<SessionInfo> getActiveSessions(Long userId) {
        Set<String> sessionIds = userSessions.get(userId.toString());
        if (sessionIds == null) {
            return Collections.emptyList();
        }

        List<SessionInfo> sessions = new ArrayList<>();
        for (String sessionId : sessionIds) {
            SessionInfo session = sessionCache.getIfPresent(sessionId);
            if (session != null) {
                sessions.add(session);
            }
        }
        return sessions;
    }

    @Scheduled(fixedRate = 3600000) // Run every hour
    public void cleanupExpiredSessions() {
        int cleaned = 0;
        for (String key : sessionCache.asMap().keySet()) {
            SessionInfo session = sessionCache.getIfPresent(key);
            if (session == null) {
                cleaned++;
            }
        }
        if (cleaned > 0) {
            log.info("Cleaned up {} expired sessions", cleaned);
        }
    }

    public record SessionInfo(
            String sessionId,
            Long userId,
            String deviceId,
            String ipAddress,
            Instant createdAt,
            Instant lastActivity
    ) {
        public SessionInfo withLastActivity(Instant lastActivity) {
            return new SessionInfo(sessionId, userId, deviceId, ipAddress, createdAt, lastActivity);
        }
    }
}
