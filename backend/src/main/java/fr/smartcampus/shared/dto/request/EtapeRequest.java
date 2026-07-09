package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtapeRequest {

    @NotBlank(message = "L'intitulé est obligatoire")
    @Size(max = 150, message = "L'intitulé ne peut pas dépasser 150 caractères")
    private String intitule;

    @NotBlank(message = "L'abréviation est obligatoire")
    @Size(max = 20, message = "L'abréviation ne peut pas dépasser 20 caractères")
    private String abreviation;

    @NotNull(message = "L'identifiant de l'accréditation est obligatoire")
    private Long accreditationId;
}
