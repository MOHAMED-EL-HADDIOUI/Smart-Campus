package fr.smartcampus.infrastructure.security;

import fr.smartcampus.infrastructure.persistence.repository.TokenBlacklistRepository;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * JWT Token provider with secure configuration.
 * Implements dual-key rotation, minimum key length, and algorithm validation.
 */
@Component
@Slf4j
public class JwtTokenProvider {

    private final TokenBlacklistRepository tokenBlacklistRepository;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms:86400000}")
    private Long jwtExpirationMs;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private Long refreshExpirationMs;

    @Value("${app.jwt.rotation.legacy-secrets:}")
    private String legacySecretsConfig;

    private SecretKey primarySigningKey;
    private final List<SecretKey> legacySigningKeys = new ArrayList<>();

    private static final int MIN_SECRET_LENGTH = 32;
    private static final String REQUIRED_ALGORITHM = "HS256";

    public JwtTokenProvider(TokenBlacklistRepository tokenBlacklistRepository) {
        this.tokenBlacklistRepository = tokenBlacklistRepository;
    }

    @PostConstruct
    void initKeys() {
        // Validate secret length
        if (jwtSecret == null || jwtSecret.length() < MIN_SECRET_LENGTH) {
            throw new IllegalStateException(
                    "JWT_SECRET must be at least " + MIN_SECRET_LENGTH + " characters. " +
                    "Current length: " + (jwtSecret != null ? jwtSecret.length() : 0));
        }

        this.primarySigningKey = buildKey(jwtSecret);
        this.legacySigningKeys.clear();

        if (legacySecretsConfig != null && !legacySecretsConfig.isBlank()) {
            for (String legacy : legacySecretsConfig.split(",")) {
                String trimmed = legacy.trim();
                if (!trimmed.isEmpty() && trimmed.length() >= MIN_SECRET_LENGTH) {
                    this.legacySigningKeys.add(buildKey(trimmed));
                    log.info("Loaded legacy JWT signing key for rotation validation");
                }
            }
        }

        log.info("JWT provider initialized with {} legacy key(s) for rotation", legacySigningKeys.size());
    }

    private SecretKey buildKey(String base64Secret) {
        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT key must be at least 256 bits (32 bytes)");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private SecretKey getSigningKey() {
        return primarySigningKey;
    }

    public String generateAccessToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .claim("tokenType", "access")
                .claim("algorithm", REQUIRED_ALGORITHM)
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpirationMs))
                .claim("tokenType", "refresh")
                .claim("algorithm", REQUIRED_ALGORITHM)
                .signWith(getSigningKey())
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Validates a token against the primary key and all legacy keys.
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);

            // Validate algorithm
            String algorithm = claims.get("algorithm", String.class);
            if (algorithm != null && !REQUIRED_ALGORITHM.equals(algorithm)) {
                log.warn("Token has invalid algorithm: {}", algorithm);
                return false;
            }

            // Check blacklist
            if (tokenBlacklistRepository.existsByToken(hashToken(token))) {
                return false;
            }

            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isRefreshToken(String token) {
        try {
            Claims claims = parseClaims(token);
            return "refresh".equals(claims.get("tokenType", String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Parses token claims, trying the primary key first, then legacy keys.
     */
    private Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            for (SecretKey legacyKey : legacySigningKeys) {
                try {
                    return Jwts.parser()
                            .verifyWith(legacyKey)
                            .build()
                            .parseSignedClaims(token)
                            .getPayload();
                } catch (JwtException ignored) {
                }
            }
            throw e;
        }
    }

    public long getJwtExpirationMs() {
        return jwtExpirationMs;
    }

    /**
     * Returns a SHA-256 hex digest of the given token. Blacklisted token
     * values are stored hashed so that a database leak does not expose
     * usable tokens.
     */
    public static String hashToken(String token) {
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public long getRefreshExpirationMs() {
        return refreshExpirationMs;
    }

    public int getLegacyKeyCount() {
        return legacySigningKeys.size();
    }
}
