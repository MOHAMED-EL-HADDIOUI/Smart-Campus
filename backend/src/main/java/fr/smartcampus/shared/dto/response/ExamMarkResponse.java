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
public class ExamMarkResponse {

    private Long id;
    private Long examId;
    private Long studentId;
    private Double marksObtained;
    private String gradeLetter;
    private Boolean isPassed;
    private Long gradedBy;
    private Instant gradedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
