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
public class ExamAttendanceResponse {

    private Long id;
    private Long examId;
    private Long studentId;
    private String status;
    private Instant arrivalTime;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
