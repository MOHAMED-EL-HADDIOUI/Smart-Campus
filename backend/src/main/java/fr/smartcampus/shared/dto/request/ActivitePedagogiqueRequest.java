package fr.smartcampus.shared.dto.request;

import fr.smartcampus.domain.entity.TypeActivite;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivitePedagogiqueRequest {

    @NotNull(message = "Le type d'activité est obligatoire")
    private TypeActivite type;

    @NotNull(message = "Le volume horaire est obligatoire")
    @Positive(message = "Le volume horaire doit être positif")
    private Integer volumeHoraire;

    @NotNull(message = "L'identifiant de l'élément de module est obligatoire")
    private Long elementDeModuleId;
}
