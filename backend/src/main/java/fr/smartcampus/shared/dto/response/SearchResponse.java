package fr.smartcampus.shared.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {

    @Builder.Default
    private List<DepartementResponse> departments = new ArrayList<>();

    @Builder.Default
    private List<FiliereResponse> filieres = new ArrayList<>();

    @Builder.Default
    private List<ModuleResponse> modules = new ArrayList<>();

    @Builder.Default
    private List<EnseignantResponse> enseignants = new ArrayList<>();

    @Builder.Default
    private List<AccreditationResponse> accreditations = new ArrayList<>();

    private int totalResults;
}
