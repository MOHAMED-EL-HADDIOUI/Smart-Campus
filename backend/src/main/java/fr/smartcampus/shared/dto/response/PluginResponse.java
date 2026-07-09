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
public class PluginResponse {

    private Long id;
    private String name;
    private String version;
    private String description;
    private String author;
    private String type;
    private String status;
    private String config;
    private String permissions;
    private String manifest;
    private String downloadUrl;
    private Long installCount;
    private Double rating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
