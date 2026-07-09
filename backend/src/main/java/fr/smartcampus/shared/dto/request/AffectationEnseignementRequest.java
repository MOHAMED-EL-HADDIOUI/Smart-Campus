package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffectationEnseignementRequest {

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    private LocalDate dateFin;

    @NotNull(message = "L'identifiant de l'activité pédagogique est obligatoire")
    private Long activitePedagogiqueId;

    @NotNull(message = "L'identifiant de l'enseignant est obligatoire")
    private Long enseignantId;

    @NotNull(message = "L'identifiant de l'année universitaire est obligatoire")
    private Long anneeUniversitaireId;
}
