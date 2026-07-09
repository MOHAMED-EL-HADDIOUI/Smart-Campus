package fr.smartcampus.shared.dto.response;

import fr.smartcampus.domain.entity.TypeActivite;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivitePedagogiqueResponse {

    private Long id;
    private TypeActivite type;
    private Integer volumeHoraire;
    private Long elementDeModuleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
