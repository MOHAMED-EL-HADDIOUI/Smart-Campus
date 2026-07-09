package fr.smartcampus.shared.dto.request;

import fr.smartcampus.shared.enums.AttendanceSessionType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceSessionRequest {

    @NotNull(message = "La date de la session est obligatoire")
    private LocalDate date;

    @NotNull(message = "L'heure de début est obligatoire")
    private LocalTime startTime;

    @NotNull(message = "L'heure de fin est obligatoire")
    private LocalTime endTime;

    @NotNull(message = "L'identifiant du module est obligatoire")
    private Long moduleId;

    @NotNull(message = "L'identifiant de l'enseignant est obligatoire")
    private Long teacherId;

    @NotNull(message = "Le type de session est obligatoire")
    private AttendanceSessionType type;
}
