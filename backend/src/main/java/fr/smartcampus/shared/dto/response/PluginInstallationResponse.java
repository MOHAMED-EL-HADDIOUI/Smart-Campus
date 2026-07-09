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
public class PluginInstallationResponse {

    private Long id;
    private Long pluginId;
    private String pluginName;
    private Long tenantId;
    private String tenantName;
    private LocalDateTime installedAt;
    private boolean enabled;
    private String config;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
