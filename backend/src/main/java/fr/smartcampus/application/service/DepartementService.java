package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Departement;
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
public class DepartementService {

    private final DepartementRepository departementRepository;

    @CacheEvict(value = "departments", allEntries = true)
    public Departement create(Departement departement) {
        return departementRepository.save(departement);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "departments", key = "#id")
    public Departement getById(Long id) {
        return departementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Departement", id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "departments", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Departement> getAll(Pageable pageable) {
        Page<Departement> page = departementRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @CacheEvict(value = "departments", allEntries = true)
    public Departement update(Long id, Departement updated) {
        Departement departement = getById(id);
        departement.setNom(updated.getNom());
        return departementRepository.save(departement);
    }

    @CacheEvict(value = "departments", allEntries = true)
    public void delete(Long id) {
        Departement departement = getById(id);
        departement.softDelete();
        departementRepository.save(departement);
    }

    public void restore(Long id) {
        Departement departement = departementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Departement", id));
        departement.restore();
        departementRepository.save(departement);
    }
}
