package fr.smartcampus.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AIQueryRequest(
        @NotBlank(message = "Query is required")
        @Size(max = 5000, message = "Query must be at most 5000 characters")
        String query
) {}
