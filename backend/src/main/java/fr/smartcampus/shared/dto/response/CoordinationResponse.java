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
public class CoordinationResponse {

    private Long id;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Long moduleId;
    private String moduleTitre;
    private Long enseignantId;
    private String enseignantNom;
    private String enseignantPrenom;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
