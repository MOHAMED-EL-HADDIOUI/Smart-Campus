package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ElementDeModule;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.infrastructure.persistence.repository.ElementDeModuleRepository;
import fr.smartcampus.infrastructure.persistence.repository.ModuleRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ElementDeModuleService {

    private final ElementDeModuleRepository elementDeModuleRepository;
    private final ModuleRepository moduleRepository;

    private static final int MIN_ELEMENTS = 2;
    private static final int MAX_ELEMENTS = 3;

    public ElementDeModule create(ElementDeModule elementDeModule) {
        Module module = moduleRepository.findById(elementDeModule.getModule().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Module", elementDeModule.getModule().getId()));
        elementDeModule.setModule(module);
        validateElementCount(module.getId());
        return elementDeModuleRepository.save(elementDeModule);
    }

    @Transactional(readOnly = true)
    public ElementDeModule getById(Long id) {
        return elementDeModuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ElementDeModule", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ElementDeModule> getByModule(Long moduleId, Pageable pageable) {
        Page<ElementDeModule> page = elementDeModuleRepository.findByModuleId(moduleId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ElementDeModule> getAll(Pageable pageable) {
        Page<ElementDeModule> page = elementDeModuleRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    public ElementDeModule update(Long id, ElementDeModule updated) {
        ElementDeModule elementDeModule = getById(id);
        elementDeModule.setTitre(updated.getTitre());
        if (updated.getModule() != null && updated.getModule().getId() != null) {
            Module module = moduleRepository.findById(updated.getModule().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Module", updated.getModule().getId()));
            elementDeModule.setModule(module);
        }
        return elementDeModuleRepository.save(elementDeModule);
    }

    public void delete(Long id) {
        ElementDeModule elementDeModule = getById(id);
        elementDeModule.softDelete();
        elementDeModuleRepository.save(elementDeModule);
    }

    public void restore(Long id) {
        ElementDeModule elementDeModule = elementDeModuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ElementDeModule", id));
        elementDeModule.restore();
        elementDeModuleRepository.save(elementDeModule);
    }

    private void validateElementCount(Long moduleId) {
        List<ElementDeModule> existing = elementDeModuleRepository.findByModuleId(moduleId);
        if (existing.size() >= MAX_ELEMENTS) {
            throw new BadRequestException(
                    "Un module ne peut pas avoir plus de " + MAX_ELEMENTS + " elements."
            );
        }
    }
}
