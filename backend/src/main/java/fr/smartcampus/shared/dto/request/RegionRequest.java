package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegionRequest {

    @NotBlank(message = "Region name is required")
    private String name;

    @NotBlank(message = "Provider is required")
    private String provider;

    @NotBlank(message = "Endpoint is required")
    private String endpoint;

    private String status;

    private Boolean isPrimary;

    private String location;

    private Double avgLatencyMs;

    private Double capacityPercentage;
}
