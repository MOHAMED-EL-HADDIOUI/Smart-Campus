package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReunionAnnuelleRequest {

    @NotNull(message = "La date de réunion est obligatoire")
    private LocalDate dateReunion;

    private String lieu;

    @NotNull(message = "L'identifiant de l'année universitaire est obligatoire")
    private Long anneeUniversitaireId;

    private List<Long> enseignantIds;
}
