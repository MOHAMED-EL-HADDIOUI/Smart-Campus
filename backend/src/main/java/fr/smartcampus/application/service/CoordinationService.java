package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.Coordination;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
import fr.smartcampus.infrastructure.persistence.repository.CoordinationRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
import fr.smartcampus.infrastructure.persistence.repository.ModuleRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CoordinationService {

    private final CoordinationRepository coordinationRepository;
    private final ModuleRepository moduleRepository;
    private final EnseignantRepository enseignantRepository;
    private final AnneeUniversitaireRepository anneeUniversitaireRepository;

    @CacheEvict(value = "coordinations", allEntries = true)
    public Coordination create(Coordination coordination) {
        Module module = moduleRepository.findById(coordination.getModule().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Module", coordination.getModule().getId()));
        Enseignant enseignant = enseignantRepository.findById(coordination.getEnseignant().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", coordination.getEnseignant().getId()));
        coordination.setModule(module);
        coordination.setEnseignant(enseignant);

        if (coordination.getAnneeUniversitaire() != null && coordination.getAnneeUniversitaire().getId() != null) {
            AnneeUniversitaire annee = anneeUniversitaireRepository
                    .findById(coordination.getAnneeUniversitaire().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire",
                            coordination.getAnneeUniversitaire().getId()));
            coordination.setAnneeUniversitaire(annee);
        }

        return coordinationRepository.save(coordination);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "coordinations", key = "#id")
    public Coordination getById(Long id) {
        return coordinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coordination", id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "coordinations", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort.toString()")
    public PaginatedResponse<Coordination> getAll(Pageable pageable) {
        Page<Coordination> page = coordinationRepository.findAll(pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Coordination> getByModule(Long moduleId, Pageable pageable) {
        Page<Coordination> page = coordinationRepository.findByModuleId(moduleId, pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Coordination> getByEnseignant(Long enseignantId, Pageable pageable) {
        Page<Coordination> page = coordinationRepository.findByEnseignantId(enseignantId, pageable);
        return toPaginatedResponse(page);
    }

    @CacheEvict(value = "coordinations", allEntries = true)
    public Coordination update(Long id, Coordination updated) {
        Coordination coordination = getById(id);
        coordination.setDateDebut(updated.getDateDebut());
        coordination.setDateFin(updated.getDateFin());

        if (updated.getModule() != null && updated.getModule().getId() != null) {
            Module module = moduleRepository.findById(updated.getModule().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Module", updated.getModule().getId()));
            coordination.setModule(module);
        }
        if (updated.getEnseignant() != null && updated.getEnseignant().getId() != null) {
            Enseignant enseignant = enseignantRepository.findById(updated.getEnseignant().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant", updated.getEnseignant().getId()));
            coordination.setEnseignant(enseignant);
        }
        if (updated.getAnneeUniversitaire() != null && updated.getAnneeUniversitaire().getId() != null) {
            AnneeUniversitaire annee = anneeUniversitaireRepository
                    .findById(updated.getAnneeUniversitaire().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire",
                            updated.getAnneeUniversitaire().getId()));
            coordination.setAnneeUniversitaire(annee);
        }

        return coordinationRepository.save(coordination);
    }

    @CacheEvict(value = "coordinations", allEntries = true)
    public void delete(Long id) {
        Coordination coordination = getById(id);
        coordination.softDelete();
        coordinationRepository.save(coordination);
    }

    @CacheEvict(value = "coordinations", allEntries = true)
    public void restore(Long id) {
        Coordination coordination = coordinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coordination", id));
        coordination.restore();
        coordinationRepository.save(coordination);
    }

    private PaginatedResponse<Coordination> toPaginatedResponse(Page<Coordination> page) {
        return PaginatedResponse.of(page);
    }
}
