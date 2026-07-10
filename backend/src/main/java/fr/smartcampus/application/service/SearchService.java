package fr.smartcampus.application.service;

import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.shared.dto.response.*;
import fr.smartcampus.shared.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class SearchService {

    private static final int MAX_RESULTS = 50;

    private final DepartementRepository departementRepository;
    private final FiliereRepository filiereRepository;
    private final ModuleRepository moduleRepository;
    private final EnseignantRepository enseignantRepository;
    private final AccreditationRepository accreditationRepository;

    private final DepartementMapper departementMapper;
    private final FiliereMapper filiereMapper;
    private final ModuleMapper moduleMapper;
    private final EnseignantMapper enseignantMapper;
    private final AccreditationMapper accreditationMapper;

    public SearchResponse globalSearch(String query) {
        List<DepartementResponse> departments = searchDepartments(query);
        List<FiliereResponse> filieres = searchFilieres(query);
        List<ModuleResponse> modules = searchModules(query);
        List<EnseignantResponse> enseignants = searchEnseignants(query);
        List<AccreditationResponse> accreditations = searchAccreditations(query);

        int totalResults = departments.size() + filieres.size() + modules.size()
                + enseignants.size() + accreditations.size();

        return SearchResponse.builder()
                .departments(departments)
                .filieres(filieres)
                .modules(modules)
                .enseignants(enseignants)
                .accreditations(accreditations)
                .totalResults(totalResults)
                .build();
    }

    public List<DepartementResponse> searchDepartments(String query) {
        return departementRepository.findByNomContainingIgnoreCase(query)
                .stream()
                .map(departementMapper::toResponse)
                .limit(MAX_RESULTS)
                .toList();
    }

    public List<FiliereResponse> searchFilieres(String query) {
        return filiereRepository.findByTitreContainingIgnoreCase(query)
                .stream()
                .map(filiereMapper::toResponse)
                .limit(MAX_RESULTS)
                .toList();
    }

    public List<ModuleResponse> searchModules(String query) {
        return moduleRepository.findByTitreContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query)
                .stream()
                .map(moduleMapper::toResponse)
                .limit(MAX_RESULTS)
                .toList();
    }

    public List<EnseignantResponse> searchEnseignants(String query) {
        return enseignantRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        query, query, query)
                .stream()
                .map(enseignantMapper::toResponse)
                .limit(MAX_RESULTS)
                .toList();
    }

    public List<AccreditationResponse> searchAccreditations(String query) {
        try {
            LocalDate date = LocalDate.parse(query);
            return accreditationRepository.findByDateDebutBetween(date, date)
                    .stream()
                    .map(accreditationMapper::toResponse)
                    .limit(MAX_RESULTS)
                    .toList();
        } catch (Exception e) {
            log.debug("Accreditation search by date failed for query '{}': {}", query, e.getMessage());
            return List.of();
        }
    }
}
