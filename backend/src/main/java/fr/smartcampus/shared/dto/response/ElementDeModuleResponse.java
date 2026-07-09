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
public class ElementDeModuleResponse {

    private Long id;
    private String titre;
    private Long moduleId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
