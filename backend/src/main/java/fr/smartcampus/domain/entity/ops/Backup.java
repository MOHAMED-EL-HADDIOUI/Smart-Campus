package fr.smartcampus.domain.entity.ops;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "ops_backups")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Backup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "backup_type", nullable = false, length = 50)
    private String backupType;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "pending";

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "size_bytes")
    private Long sizeBytes;

    @Column(name = "storage_path", length = 1000)
    private String storagePath;

    @Column(length = 100)
    private String checksum;

    @Column(name = "retention_days")
    @Builder.Default
    private Integer retentionDays = 30;

    @Column(name = "is_verified")
    @Builder.Default
    private boolean isVerified = false;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // Backup type constants
    public static final String TYPE_DATABASE = "database";
    public static final String TYPE_STORAGE = "storage";
    public static final String TYPE_CONFIG = "config";

    // Status constants
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_RUNNING = "running";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_FAILED = "failed";

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(status);
    }

    public void start() {
        this.status = STATUS_RUNNING;
        this.startedAt = LocalDateTime.now();
    }

    public void complete(Long sizeBytes, String storagePath, String checksum) {
        this.status = STATUS_COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.sizeBytes = sizeBytes;
        this.storagePath = storagePath;
        this.checksum = checksum;
    }

    public void fail(String errorMessage) {
        this.status = STATUS_FAILED;
        this.completedAt = LocalDateTime.now();
    }

    public void verify() {
        this.isVerified = true;
        this.verifiedAt = LocalDateTime.now();
    }

    public long getDurationSeconds() {
        if (startedAt == null || completedAt == null) return 0;
        return java.time.Duration.between(startedAt, completedAt).getSeconds();
    }
}
