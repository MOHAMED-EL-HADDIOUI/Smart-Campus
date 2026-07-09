package fr.smartcampus.shared.dto.request;

import fr.smartcampus.domain.entity.TypeDiplome;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Year;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiplomeRequest {

    @NotNull(message = "L'année d'obtention est obligatoire")
    private Year anneeObtention;

    @NotNull(message = "Le type de diplôme est obligatoire")
    private TypeDiplome type;

    @NotNull(message = "L'identifiant de l'enseignant vacataire est obligatoire")
    private Long enseignantVacataireId;
}
