package fr.smartcampus.shared.dto.request;

import fr.smartcampus.shared.enums.AttendanceMethod;
import fr.smartcampus.shared.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRecordRequest {

    @NotNull(message = "L'identifiant de la session est obligatoire")
    private Long attendanceSessionId;

    @NotNull(message = "L'identifiant de l'étudiant est obligatoire")
    private Long studentId;

    @NotNull(message = "Le statut de présence est obligatoire")
    private AttendanceStatus status;

    @NotNull(message = "La méthode de pointage est obligatoire")
    private AttendanceMethod method;

    private Boolean isLate;

    private Integer lateMinutes;

    private Boolean justified;

    private String justification;
}
