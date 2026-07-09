package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import java.time.LocalDateTime;

/**
 * Tracks asynchronous export jobs for PDF/Excel/CSV generation.
 * Supports progress tracking and job status polling.
 */
@Entity
@Table(name = "export_jobs")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE export_jobs SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class ExportJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String jobId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ExportFormat format;

    @Column(nullable = false)
    private String resourceType;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ExportStatus status;

    @Column(nullable = false)
    private int totalRows;

    private int processedRows;

    private String filename;

    @Lob
    private byte[] result;

    private String errorMessage;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    @Column(nullable = false)
    private boolean deleted = false;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum ExportFormat {
        PDF, EXCEL, CSV
    }

    public enum ExportStatus {
        PENDING, RUNNING, COMPLETED, FAILED
    }

    public void markRunning() {
        this.status = ExportStatus.RUNNING;
        this.startedAt = LocalDateTime.now();
    }

    public void markCompleted(byte[] result, String filename) {
        this.status = ExportStatus.COMPLETED;
        this.result = result;
        this.filename = filename;
        this.processedRows = this.totalRows;
        this.completedAt = LocalDateTime.now();
    }

    public void markFailed(String errorMessage) {
        this.status = ExportStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }

    public void updateProgress(int processedRows) {
        this.processedRows = processedRows;
    }

    public void softDelete() {
        this.deleted = true;
    }
}
