package fr.smartcampus.domain.entity.billing;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "billing_usage_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillingUsageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "subscription_id")
    private Long subscriptionId;

    @Column(nullable = false, length = 100)
    private String metric;

    @Column(nullable = false)
    @Builder.Default
    private Long quantity = 0L;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private String metadata = "{}";

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // Metric constants
    public static final String METRIC_API_CALLS = "api_calls";
    public static final String METRIC_AI_TOKENS = "ai_tokens";
    public static final String METRIC_STORAGE_BYTES = "storage_bytes";
    public static final String METRIC_USERS = "users";
    public static final String METRIC_ORGANIZATIONS = "organizations";
    public static final String METRIC_DOCUMENTS = "documents";
    public static final String METRIC_VECTOR_STORAGE = "vector_storage";
    public static final String METRIC_COMPUTE_SECONDS = "compute_seconds";
}
