package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReunionAnnuelleResponse {

    private Long id;
    private LocalDate dateReunion;
    private String lieu;
    private Long anneeUniversitaireId;
    private List<Long> enseignantIds;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
