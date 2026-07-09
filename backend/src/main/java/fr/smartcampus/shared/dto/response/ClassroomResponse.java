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
public class ClassroomResponse {

    private Long id;
    private String code;
    private String name;
    private Integer capacity;
    private String building;
    private String floor;
    private Boolean hasProjector;
    private Boolean hasWhiteboard;
    private String type;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
