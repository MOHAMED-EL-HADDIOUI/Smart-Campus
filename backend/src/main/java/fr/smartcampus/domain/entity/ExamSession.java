package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.ExamSessionStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "exam_session")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE exam_session SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class ExamSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Builder.Default
    private ExamSessionStatus status = ExamSessionStatus.UPCOMING;

    @Column(name = "annee_universitaire_id", nullable = false)
    private Long anneeUniversitaireId;
}
