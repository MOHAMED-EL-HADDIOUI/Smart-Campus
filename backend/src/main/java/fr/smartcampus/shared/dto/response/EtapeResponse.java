package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtapeResponse {

    private Long id;
    private String intitule;
    private String abreviation;
    private Long accreditationId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
