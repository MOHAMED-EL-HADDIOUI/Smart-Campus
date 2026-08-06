package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeResponse {

    private Long id;
    private Long studentId;
    private Long elementDeModuleId;
    private Long activitePedagogiqueId;
    private Integer semester;
    private Double continuousAssessment;
    private Double assignment;
    private Double project;
    private Double practicalWork;
    private Double finalExam;
    private Double overallGrade;
    private String gradeLetter;
    private Integer ectsCredits;
    private String status;
    private Long validatedBy;
    private Instant validatedAt;
    private String comments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
