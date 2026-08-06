package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity(name = "CampusAlertRule")
@Table(name = "alert_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE alert_rules SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class AlertRule extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slo_id", nullable = false)
    private Long sloId;

    @Column(nullable = false)
    private Double threshold;

    @Column(name = "alert_type", nullable = false, length = 20)
    private String alertType;

    @Builder.Default
    private Boolean enabled = true;

    @Column(name = "last_triggered")
    private LocalDateTime lastTriggered;
}
