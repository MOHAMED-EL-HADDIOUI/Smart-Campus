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
public class EnseignantResponse {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String type;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
