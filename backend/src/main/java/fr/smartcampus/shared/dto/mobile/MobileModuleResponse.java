package fr.smartcampus.shared.dto.mobile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MobileModuleResponse {

    private Long id;
    private String name;
    private String description;
    private Long accreditationId;
}
