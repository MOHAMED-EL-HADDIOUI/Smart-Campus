package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Diplome;
import fr.smartcampus.domain.entity.EnseignantVacataire;
import fr.smartcampus.infrastructure.persistence.repository.DiplomeRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantVacataireRepository;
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
public class DiplomeService {

    private final DiplomeRepository diplomeRepository;
    private final EnseignantVacataireRepository enseignantVacataireRepository;

    public Diplome create(Diplome diplome) {
        EnseignantVacataire vacataire = enseignantVacataireRepository
                .findById(diplome.getEnseignantVacataire().getId())
                .orElseThrow(() -> new ResourceNotFoundException("EnseignantVacataire",
                        diplome.getEnseignantVacataire().getId()));
        diplome.setEnseignantVacataire(vacataire);
        return diplomeRepository.save(diplome);
    }

    @Transactional(readOnly = true)
    public Diplome getById(Long id) {
        return diplomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diplome", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Diplome> getByEnseignant(Long enseignantId, Pageable pageable) {
        Page<Diplome> page = diplomeRepository.findByEnseignantVacataireId(enseignantId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Diplome> getAll(Pageable pageable) {
        Page<Diplome> page = diplomeRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    public Diplome update(Long id, Diplome updated) {
        Diplome diplome = getById(id);
        diplome.setAnneeObtention(updated.getAnneeObtention());
        diplome.setType(updated.getType());
        if (updated.getEnseignantVacataire() != null && updated.getEnseignantVacataire().getId() != null) {
            EnseignantVacataire vacataire = enseignantVacataireRepository
                    .findById(updated.getEnseignantVacataire().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("EnseignantVacataire",
                            updated.getEnseignantVacataire().getId()));
            diplome.setEnseignantVacataire(vacataire);
        }
        return diplomeRepository.save(diplome);
    }

    public void delete(Long id) {
        Diplome diplome = getById(id);
        Long vacataireId = diplome.getEnseignantVacataire().getId();
        diplome.softDelete();
        diplomeRepository.save(diplome);
        validateVacataireHasDiplome(vacataireId);
    }

    public void restore(Long id) {
        Diplome diplome = diplomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Diplome", id));
        diplome.restore();
        diplomeRepository.save(diplome);
    }

    private void validateVacataireHasDiplome(Long vacataireId) {
        List<Diplome> diplomes = diplomeRepository.findByEnseignantVacataireId(vacataireId);
        if (diplomes.isEmpty()) {
            throw new BadRequestException(
                    "Un enseignant vacataire doit posseder au moins un diplome."
            );
        }
    }
}
