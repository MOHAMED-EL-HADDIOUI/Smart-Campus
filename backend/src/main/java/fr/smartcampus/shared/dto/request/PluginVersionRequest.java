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
public class PluginVersionRequest {

    @NotBlank(message = "Le plugin ID est obligatoire")
    private Long pluginId;

    @NotBlank(message = "La version est obligatoire")
    @Size(max = 50, message = "La version ne peut pas dépasser 50 caractères")
    private String version;

    @Size(max = 5000, message = "Le changelog ne peut pas dépasser 5000 caractères")
    private String changelog;

    @Size(max = 500, message = "L'URL de téléchargement ne peut pas dépasser 500 caractères")
    private String downloadUrl;
}
