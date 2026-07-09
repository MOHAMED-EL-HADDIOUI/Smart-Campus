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
public class DepartementResponse {

    private Long id;
    private String nom;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
