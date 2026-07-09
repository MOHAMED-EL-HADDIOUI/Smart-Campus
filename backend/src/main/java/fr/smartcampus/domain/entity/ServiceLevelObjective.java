package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;

@Entity
@Table(name = "service_level_objectives")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE service_level_objectives SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@Builder
public class ServiceLevelObjective extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 5, scale = 2)
    private Double target;

    @Column(nullable = false, length = 20)
    private String window;

    @Column(name = "indicator_type", nullable = false, length = 50)
    private String indicator;

    @Column(name = "error_budget", precision = 5, scale = 2)
    @Builder.Default
    private Double errorBudget = 100.0;

    @Column(name = "sli_id")
    private Long sliId;
}
