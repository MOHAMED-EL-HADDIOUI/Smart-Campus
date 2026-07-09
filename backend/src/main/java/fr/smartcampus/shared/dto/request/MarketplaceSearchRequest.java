package fr.smartcampus.shared.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketplaceSearchRequest {

    private String query;
    private String type;
    private String status;
    private String sortBy;
    private String sortDir;
    private int page;
    private int size;
}
