package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.CloudProviderType;
import fr.smartcampus.shared.enums.RegionStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "cloud_regions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE cloud_regions SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class Region extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CloudProviderType provider;

    @Column(nullable = false, length = 500)
    private String endpoint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RegionStatus status = RegionStatus.ACTIVE;

    @Column(name = "is_primary")
    @Builder.Default
    private boolean isPrimary = false;

    @Column(length = 100)
    private String location;

    @Column(name = "avg_latency_ms")
    private Double avgLatencyMs;

    @Column(name = "capacity_percentage")
    @Builder.Default
    private Double capacityPercentage = 0.0;
}
