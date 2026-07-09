package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ActivitePedagogique;
import fr.smartcampus.domain.entity.ElementDeModule;
import fr.smartcampus.infrastructure.persistence.repository.ActivitePedagogiqueRepository;
import fr.smartcampus.infrastructure.persistence.repository.ElementDeModuleRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ActivitePedagogiqueService {

    private final ActivitePedagogiqueRepository activitePedagogiqueRepository;
    private final ElementDeModuleRepository elementDeModuleRepository;

    public ActivitePedagogique create(ActivitePedagogique activitePedagogique) {
        ElementDeModule elementDeModule = elementDeModuleRepository.findById(
                        activitePedagogique.getElementDeModule().getId())
                .orElseThrow(() -> new ResourceNotFoundException("ElementDeModule",
                        activitePedagogique.getElementDeModule().getId()));
        activitePedagogique.setElementDeModule(elementDeModule);
        return activitePedagogiqueRepository.save(activitePedagogique);
    }

    @Transactional(readOnly = true)
    public ActivitePedagogique getById(Long id) {
        return activitePedagogiqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ActivitePedagogique", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ActivitePedagogique> getByElement(Long elementId, Pageable pageable) {
        Page<ActivitePedagogique> page = activitePedagogiqueRepository.findByElementDeModuleId(elementId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ActivitePedagogique> getAll(Pageable pageable) {
        Page<ActivitePedagogique> page = activitePedagogiqueRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    public ActivitePedagogique update(Long id, ActivitePedagogique updated) {
        ActivitePedagogique activite = getById(id);
        activite.setType(updated.getType());
        activite.setVolumeHoraire(updated.getVolumeHoraire());
        if (updated.getElementDeModule() != null && updated.getElementDeModule().getId() != null) {
            ElementDeModule elementDeModule = elementDeModuleRepository.findById(updated.getElementDeModule().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("ElementDeModule",
                            updated.getElementDeModule().getId()));
            activite.setElementDeModule(elementDeModule);
        }
        return activitePedagogiqueRepository.save(activite);
    }

    public void delete(Long id) {
        ActivitePedagogique activite = getById(id);
        activite.softDelete();
        activitePedagogiqueRepository.save(activite);
    }

    public void restore(Long id) {
        ActivitePedagogique activite = activitePedagogiqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ActivitePedagogique", id));
        activite.restore();
        activitePedagogiqueRepository.save(activite);
    }
}
