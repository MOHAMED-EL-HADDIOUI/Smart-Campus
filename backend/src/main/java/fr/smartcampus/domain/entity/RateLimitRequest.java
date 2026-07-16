package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rate_limit_requests", indexes = {
        @Index(name = "idx_rate_limit_key_window", columnList = "clientKey, windowStart")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateLimitRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_key", nullable = false, length = 255)
    private String clientKey;

    @Column(name = "window_start", nullable = false)
    private long windowStart;

    @Column(name = "request_count", nullable = false)
    private int requestCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private long createdAt;

    @Column(name = "expires_at", nullable = false)
    private long expiresAt;
}
