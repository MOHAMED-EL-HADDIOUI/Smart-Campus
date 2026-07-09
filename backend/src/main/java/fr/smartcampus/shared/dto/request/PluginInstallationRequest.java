package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluginInstallationRequest {

    @NotNull(message = "Le plugin ID est obligatoire")
    private Long pluginId;

    @NotNull(message = "Le tenant ID est obligatoire")
    private Long tenantId;

    private boolean enabled;

    private String config;
}
