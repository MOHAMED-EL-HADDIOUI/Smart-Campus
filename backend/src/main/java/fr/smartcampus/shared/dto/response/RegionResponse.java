package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegionResponse {

    private Long id;
    private String name;
    private String provider;
    private String endpoint;
    private String status;
    private boolean isPrimary;
    private String location;
    private Double avgLatencyMs;
    private Double capacityPercentage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
