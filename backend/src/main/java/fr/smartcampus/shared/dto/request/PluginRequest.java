package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluginRequest {

    @NotBlank(message = "Le nom du plugin est obligatoire")
    @Size(max = 150, message = "Le nom ne peut pas dépasser 150 caractères")
    private String name;

    @NotBlank(message = "La version est obligatoire")
    @Size(max = 50, message = "La version ne peut pas dépasser 50 caractères")
    private String version;

    @Size(max = 2000, message = "La description ne peut pas dépasser 2000 caractères")
    private String description;

    @Size(max = 150, message = "L'auteur ne peut pas dépasser 150 caractères")
    private String author;

    @NotBlank(message = "Le type est obligatoire")
    private String type;

    private String config;

    private String permissions;

    private String manifest;

    @Size(max = 500, message = "L'URL de téléchargement ne peut pas dépasser 500 caractères")
    private String downloadUrl;
}
