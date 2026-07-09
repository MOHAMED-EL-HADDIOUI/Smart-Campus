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
public class GradeRequest {

    @NotNull(message = "L'identifiant de l'étudiant est obligatoire")
    private Long studentId;

    @NotNull(message = "L'identifiant de l'élément de module est obligatoire")
    private Long elementDeModuleId;

    private Long activitePedagogiqueId;

    @NotNull(message = "Le semestre est obligatoire")
    private Integer semester;

    @Min(value = 0, message = "La note continue ne peut pas être négative")
    @Builder.Default
    private Double continuousAssessment = 0.0;

    @Min(value = 0, message = "La note de devoir ne peut pas être négative")
    @Builder.Default
    private Double assignment = 0.0;

    @Min(value = 0, message = "La note de projet ne peut pas être négative")
    @Builder.Default
    private Double project = 0.0;

    @Min(value = 0, message = "La note de travaux pratiques ne peut pas être négative")
    @Builder.Default
    private Double practicalWork = 0.0;

    @Min(value = 0, message = "La note d'examen final ne peut pas être négative")
    @Builder.Default
    private Double finalExam = 0.0;

    @Min(value = 0, message = "Les crédits ECTS ne peuvent pas être négatifs")
    @Builder.Default
    private Integer ectsCredits = 0;

    private Long validatedBy;

    private String comments;
}
