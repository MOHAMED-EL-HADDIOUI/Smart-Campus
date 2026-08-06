package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Entity
@Table(name = "grade")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE grade SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class Grade extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "element_de_module_id", nullable = false)
    private Long elementDeModuleId;

    @Column(name = "activite_pedagogique_id")
    private Long activitePedagogiqueId;

    private Integer semester;

    @Column(name = "continuous_assessment")
    @Builder.Default
    private Double continuousAssessment = 0.0;

    @Column(name = "assignment")
    @Builder.Default
    private Double assignment = 0.0;

    @Column(name = "project")
    @Builder.Default
    private Double project = 0.0;

    @Column(name = "practical_work")
    @Builder.Default
    private Double practicalWork = 0.0;

    @Column(name = "final_exam")
    @Builder.Default
    private Double finalExam = 0.0;

    @Column(name = "overall_grade")
    @Builder.Default
    private Double overallGrade = 0.0;

    @Column(name = "grade_letter", length = 5)
    private String gradeLetter;

    @Column(name = "ects_credits")
    @Builder.Default
    private Integer ectsCredits = 0;

    @Column(nullable = false)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "validated_by")
    private Long validatedBy;

    @Column(name = "validated_at")
    private Instant validatedAt;

    @Column(columnDefinition = "TEXT")
    private String comments;
}
