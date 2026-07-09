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
public class AffectationDeptResponse {

    private Long id;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Long enseignantPermanentId;
    private String enseignantNom;
    private String enseignantPrenom;
    private Long departementId;
    private String departementNom;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
