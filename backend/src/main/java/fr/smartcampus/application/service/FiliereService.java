package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.infrastructure.persistence.repository.FiliereRepository;
import fr.smartcampus.infrastructure.persistence.repository.DepartementRepository;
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
public class FiliereService {

    private final FiliereRepository filiereRepository;
    private final DepartementRepository departementRepository;

    @CacheEvict(value = "filieres", allEntries = true)
    public Filiere create(Filiere filiere) {
        Departement departement = departementRepository.findById(filiere.getDepartement().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Departement", filiere.getDepartement().getId()));
        filiere.setDepartement(departement);
        return filiereRepository.save(filiere);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "filieres", key = "#id")
    public Filiere getById(Long id) {
        return filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filiere", id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "filieres", key = "'dept_' + #departementId + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Filiere> getByDepartement(Long departementId, Pageable pageable) {
        Page<Filiere> page = filiereRepository.findByDepartementId(departementId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "filieres", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Filiere> getAll(Pageable pageable) {
        Page<Filiere> page = filiereRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @CacheEvict(value = "filieres", allEntries = true)
    public Filiere update(Long id, Filiere updated) {
        Filiere filiere = getById(id);
        filiere.setTitre(updated.getTitre());
        if (updated.getDepartement() != null && updated.getDepartement().getId() != null) {
            Departement departement = departementRepository.findById(updated.getDepartement().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Departement", updated.getDepartement().getId()));
            filiere.setDepartement(departement);
        }
        return filiereRepository.save(filiere);
    }

    @CacheEvict(value = "filieres", allEntries = true)
    public void delete(Long id) {
        Filiere filiere = getById(id);
        filiere.softDelete();
        filiereRepository.save(filiere);
    }

    @CacheEvict(value = "filieres", allEntries = true)
    public void restore(Long id) {
        Filiere filiere = filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filiere", id));
        filiere.restore();
        filiereRepository.save(filiere);
    }
}
