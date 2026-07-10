package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@SuperBuilder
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
