package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkRequest {

    @NotEmpty(message = "IDs list must not be empty")
    private List<Long> ids;

    private Map<String, Object> updates;
}
