package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffectationEnseignementResponse {

    private Long id;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Long activitePedagogiqueId;
    private Long enseignantId;
    private String enseignantNom;
    private String enseignantPrenom;
    private Long anneeUniversitaireId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
