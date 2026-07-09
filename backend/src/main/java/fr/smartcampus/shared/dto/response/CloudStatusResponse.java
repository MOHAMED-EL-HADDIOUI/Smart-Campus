package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloudStatusResponse {

    private String provider;
    private String serviceName;
    private String status;
    private Map<String, Object> metrics;
    private LocalDateTime timestamp;
}
