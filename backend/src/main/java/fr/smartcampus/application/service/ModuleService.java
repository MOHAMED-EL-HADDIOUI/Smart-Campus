package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.infrastructure.persistence.repository.AccreditationRepository;
import fr.smartcampus.infrastructure.persistence.repository.ModuleRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final AccreditationRepository accreditationRepository;

    @CacheEvict(value = "modules", allEntries = true)
    public Module create(Module module) {
        log.info("Creating new module '{}'", module.getTitre());
        Accreditation accreditation = accreditationRepository.findById(module.getAccreditation().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Accreditation", module.getAccreditation().getId()));
        module.setAccreditation(accreditation);
        Module saved = moduleRepository.save(module);
        log.info("Module created with id {}", saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "modules", key = "#id")
    public Module getById(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module", id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "modules", key = "'accred_' + #accreditationId + '_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Module> getByAccreditation(Long accreditationId, Pageable pageable) {
        Page<Module> page = moduleRepository.findByAccreditationId(accreditationId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "modules", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Module> getAll(Pageable pageable) {
        Page<Module> page = moduleRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @CacheEvict(value = "modules", allEntries = true)
    public Module update(Long id, Module updated) {
        log.info("Updating module with id {}", id);
        Module module = getById(id);
        module.setTitre(updated.getTitre());
        module.setDescription(updated.getDescription());
        if (updated.getAccreditation() != null && updated.getAccreditation().getId() != null) {
            Accreditation accreditation = accreditationRepository.findById(updated.getAccreditation().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Accreditation", updated.getAccreditation().getId()));
            module.setAccreditation(accreditation);
        }
        return moduleRepository.save(module);
    }

    @CacheEvict(value = "modules", allEntries = true)
    public void delete(Long id) {
        log.info("Deleting module with id {}", id);
        Module module = getById(id);
        module.softDelete();
        moduleRepository.save(module);
    }

    @CacheEvict(value = "modules", allEntries = true)
    public void restore(Long id) {
        log.info("Restoring module with id {}", id);
        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Module", id));
        module.restore();
        moduleRepository.save(module);
    }
}
