package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.ExamType;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "exam")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE exam SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class Exam extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_code", nullable = false, unique = true)
    private String examCode;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String module;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "room_id")
    private Long roomId;

    @Column(name = "exam_session_id", nullable = false)
    private Long examSessionId;

    @Column(name = "max_marks", nullable = false)
    @Builder.Default
    private Double maxMarks = 20.0;

    @Column(name = "pass_marks", nullable = false)
    @Builder.Default
    private Double passMarks = 10.0;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Builder.Default
    private ExamType type = ExamType.FINAL;
}
