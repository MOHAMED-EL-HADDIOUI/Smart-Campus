package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "error_budget_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorBudgetRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slo_id", nullable = false)
    private Long sloId;

    @Column(name = "consumed_budget", nullable = false)
    private Double consumedBudget;

    @Column(name = "remaining_budget", nullable = false)
    private Double remainingBudget;

    @Column(name = "burn_rate")
    private Double burnRate;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @Column(nullable = false, length = 20)
    private String window;

    @PrePersist
    protected void onCreate() {
        if (recordedAt == null) {
            recordedAt = LocalDateTime.now();
        }
    }
}
