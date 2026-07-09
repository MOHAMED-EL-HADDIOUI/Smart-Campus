package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamMarkRequest {

    @NotNull(message = "L'identifiant de l'examen est obligatoire")
    private Long examId;

    @NotNull(message = "L'identifiant de l'étudiant est obligatoire")
    private Long studentId;

    @NotNull(message = "La note obtenue est obligatoire")
    @Min(value = 0, message = "La note ne peut pas être négative")
    private Double marksObtained;

    private String gradeLetter;

    private Long gradedBy;
}
