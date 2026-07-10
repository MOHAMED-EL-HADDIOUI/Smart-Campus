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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * JWT Token provider with dual-key rotation support.
 *
 * During rotation, the current secret signs new tokens while legacy secrets
 * remain available for validation until they expire. This enables zero-downtime
 * secret rotation.
 *
 * Rotation process:
 * 1. Set app.jwt.rotation.legacy-secrets to the old key(s) (comma-separated).
 * 2. Deploy with the new app.jwt.secret.
 * 3. All existing tokens signed by legacy keys remain valid.
 * 4. Once all tokens have expired (max refreshExpirationMs), remove legacy secrets.
 */
@Component
@Slf4j
public class JwtTokenProvider {

    private final TokenBlacklistRepository tokenBlacklistRepository;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private Long jwtExpirationMs;

    @Value("${app.jwt.refresh-expiration-ms}")
    private Long refreshExpirationMs;

    @Value("${app.jwt.rotation.legacy-secrets:}")
    private String legacySecretsConfig;

    private SecretKey primarySigningKey;
    private final List<SecretKey> legacySigningKeys = new ArrayList<>();

    public JwtTokenProvider(TokenBlacklistRepository tokenBlacklistRepository) {
        this.tokenBlacklistRepository = tokenBlacklistRepository;
    }

    @PostConstruct
    void initKeys() {
        this.primarySigningKey = buildKey(jwtSecret);
        this.legacySigningKeys.clear();
        if (legacySecretsConfig != null && !legacySecretsConfig.isBlank()) {
            for (String legacy : legacySecretsConfig.split(",")) {
                String trimmed = legacy.trim();
                if (!trimmed.isEmpty()) {
                    this.legacySigningKeys.add(buildKey(trimmed));
                    log.info("Loaded legacy JWT signing key for rotation validation");
                }
            }
        }
        log.info("JWT provider initialized with {} legacy key(s) for rotation", legacySigningKeys.size());
    }

    private SecretKey buildKey(String base64Secret) {
        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private SecretKey getSigningKey() {
        return primarySigningKey;
    }

    public String generateAccessToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + (jwtExpirationMs != null ? jwtExpirationMs : 0L)))
                .claim("tokenType", "access")
                .signWith(getSigningKey())
                .compact();
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + (refreshExpirationMs != null ? refreshExpirationMs : 0L)))
                .claim("tokenType", "refresh")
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
            parseClaims(token);

            if (tokenBlacklistRepository.existsByToken(token)) {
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
        return jwtExpirationMs != null ? jwtExpirationMs : 0L;
    }

    public long getRefreshExpirationMs() {
        return refreshExpirationMs != null ? refreshExpirationMs : 0L;
    }

    public int getLegacyKeyCount() {
        return legacySigningKeys.size();
    }
}
