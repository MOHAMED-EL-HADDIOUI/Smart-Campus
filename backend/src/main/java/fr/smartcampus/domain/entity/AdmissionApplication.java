package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "admission_application")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE admission_application SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
@SuperBuilder
public class AdmissionApplication extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_number", nullable = false, unique = true)
    private String applicationNumber;

    @Column(name = "candidate_first_name", nullable = false)
    private String candidateFirstName;

    @Column(name = "candidate_last_name", nullable = false)
    private String candidateLastName;

    @Column(name = "candidate_email", nullable = false)
    private String candidateEmail;

    @Column(name = "candidate_phone")
    private String candidatePhone;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(length = 10)
    private String gender;

    @Column(length = 50)
    private String nationality;

    @Column(name = "previous_school")
    private String previousSchool;

    @Column(name = "previous_degree")
    private String previousDegree;

    @Column(name = "previous_gpa")
    private Double previousGpa;

    @Column(name = "motivation_letter", columnDefinition = "TEXT")
    private String motivationLetter;

    @Column(name = "documents_url")
    private String documentsUrl;

    @Column(nullable = false)
    @Builder.Default
    private String status = "SUBMITTED";

    @Column(name = "applied_filiere_id")
    private Long appliedFiliereId;

    @Column(name = "applied_year_id")
    private Long appliedYearId;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    private String decision;

    @Column(name = "decision_notes")
    private String decisionNotes;

    @Column(name = "waiting_list_position")
    private Integer waitingListPosition;
}
