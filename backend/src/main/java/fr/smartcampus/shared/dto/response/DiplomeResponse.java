package fr.smartcampus.shared.dto.response;

import fr.smartcampus.domain.entity.TypeDiplome;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.Year;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiplomeResponse {

    private Long id;
    private Year anneeObtention;
    private TypeDiplome type;
    private Long enseignantVacataireId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
