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
public class AccreditationResponse {

    private Long id;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Long filiereId;
    private String filiereTitre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
