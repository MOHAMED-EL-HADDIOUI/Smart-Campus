package fr.smartcampus.domain.entity.cs;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "cs_tickets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "ticket_number", nullable = false, unique = true, length = 20)
    private String ticketNumber;

    @Column(nullable = false, length = 500)
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String priority = "medium";

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "open";

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "sla_due_at")
    private LocalDateTime slaDueAt;

    @Column(name = "first_response_at")
    private LocalDateTime firstResponseAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "satisfaction_rating")
    private Integer satisfactionRating;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Status constants
    public static final String STATUS_OPEN = "open";
    public static final String STATUS_ASSIGNED = "assigned";
    public static final String STATUS_IN_PROGRESS = "in_progress";
    public static final String STATUS_WAITING_CUSTOMER = "waiting_customer";
    public static final String STATUS_RESOLVED = "resolved";
    public static final String STATUS_CLOSED = "closed";

    // Priority constants
    public static final String PRIORITY_LOW = "low";
    public static final String PRIORITY_MEDIUM = "medium";
    public static final String PRIORITY_HIGH = "high";
    public static final String PRIORITY_URGENT = "urgent";

    // Category constants
    public static final String CATEGORY_BUG = "bug";
    public static final String CATEGORY_FEATURE = "feature";
    public static final String CATEGORY_QUESTION = "question";
    public static final String CATEGORY_ACCOUNT = "account";
    public static final String CATEGORY_BILLING = "billing";
    public static final String CATEGORY_OTHER = "other";

    public boolean isOpen() {
        return !STATUS_RESOLVED.equals(status) && !STATUS_CLOSED.equals(status);
    }

    public boolean isOverdue() {
        return slaDueAt != null && LocalDateTime.now().isAfter(slaDueAt) && isOpen();
    }

    public void resolve() {
        this.status = STATUS_RESOLVED;
        this.resolvedAt = LocalDateTime.now();
    }

    public void close() {
        this.status = STATUS_CLOSED;
    }

    public void assign(Long userId) {
        this.assignedTo = userId;
        this.status = STATUS_ASSIGNED;
    }
}
