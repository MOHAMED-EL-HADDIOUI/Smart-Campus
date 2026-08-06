package fr.smartcampus.domain.entity;

import fr.smartcampus.shared.enums.AttendanceStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Entity
@Table(name = "exam_attendance")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE exam_attendance SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class ExamAttendance extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    @Builder.Default
    private AttendanceStatus status = AttendanceStatus.PRESENT;

    @Column(name = "arrival_time")
    private Instant arrivalTime;

    @Column(columnDefinition = "TEXT")
    private String remarks;
}
