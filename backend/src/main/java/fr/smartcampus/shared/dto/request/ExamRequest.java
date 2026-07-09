package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class ExamRequest {

    @NotBlank(message = "Le code de l'examen est obligatoire")
    @Size(max = 30, message = "Le code ne peut pas dépasser 30 caractères")
    private String examCode;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères")
    private String title;

    @NotBlank(message = "Le module est obligatoire")
    @Size(max = 150, message = "Le module ne peut pas dépasser 150 caractères")
    private String module;

    @NotNull(message = "La date est obligatoire")
    private LocalDate date;

    @NotNull(message = "L'heure de début est obligatoire")
    private LocalTime startTime;

    @NotNull(message = "L'heure de fin est obligatoire")
    private LocalTime endTime;

    private Long roomId;

    @NotNull(message = "L'identifiant de la session est obligatoire")
    private Long examSessionId;

    @Min(value = 1, message = "La note maximale doit être au moins 1")
    private Double maxMarks;

    @Min(value = 0, message = "La note de passage ne peut pas être négative")
    private Double passMarks;

    private String type;
}
