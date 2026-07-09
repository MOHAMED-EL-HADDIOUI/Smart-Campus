package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloudDeployRequest {

    @NotBlank(message = "Service name is required")
    private String serviceName;

    @NotBlank(message = "Provider is required")
    private String provider;

    @NotBlank(message = "Version is required")
    private String version;

    private String deploymentType;

    private Map<String, Object> config;
}
