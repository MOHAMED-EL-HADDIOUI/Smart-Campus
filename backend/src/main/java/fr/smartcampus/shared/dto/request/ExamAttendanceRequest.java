package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamAttendanceRequest {

    @NotNull(message = "L'identifiant de l'examen est obligatoire")
    private Long examId;

    @NotNull(message = "L'identifiant de l'étudiant est obligatoire")
    private Long studentId;

    private String status;

    private LocalDateTime arrivalTime;

    private String remarks;
}
