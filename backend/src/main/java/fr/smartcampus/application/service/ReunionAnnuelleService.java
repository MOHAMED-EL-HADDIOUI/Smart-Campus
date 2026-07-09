package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.ReunionAnnuelle;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
import fr.smartcampus.infrastructure.persistence.repository.ReunionAnnuelleRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReunionAnnuelleService {

    private final ReunionAnnuelleRepository reunionAnnuelleRepository;
    private final AnneeUniversitaireRepository anneeUniversitaireRepository;
    private final EnseignantRepository enseignantRepository;

    @CacheEvict(value = "reunionsAnnuelles", allEntries = true)
    public ReunionAnnuelle create(ReunionAnnuelle reunion, List<Long> enseignantIds) {
        AnneeUniversitaire annee = anneeUniversitaireRepository.findById(reunion.getAnneeUniversitaire().getId())
                .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire",
                        reunion.getAnneeUniversitaire().getId()));
        reunion.setAnneeUniversitaire(annee);

        if (enseignantIds != null && !enseignantIds.isEmpty()) {
            List<Enseignant> enseignants = enseignantRepository.findAllById(enseignantIds);
            reunion.setEnseignants(new ArrayList<>(enseignants));
        }

        return reunionAnnuelleRepository.save(reunion);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "reunionsAnnuelles", key = "#id")
    public ReunionAnnuelle getById(Long id) {
        return reunionAnnuelleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReunionAnnuelle", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ReunionAnnuelle> getAll(Pageable pageable) {
        Page<ReunionAnnuelle> page = reunionAnnuelleRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @CacheEvict(value = "reunionsAnnuelles", allEntries = true)
    public ReunionAnnuelle update(Long id, ReunionAnnuelle updated, List<Long> enseignantIds) {
        ReunionAnnuelle reunion = getById(id);
        reunion.setDateReunion(updated.getDateReunion());
        reunion.setLieu(updated.getLieu());

        if (updated.getAnneeUniversitaire() != null && updated.getAnneeUniversitaire().getId() != null) {
            AnneeUniversitaire annee = anneeUniversitaireRepository
                    .findById(updated.getAnneeUniversitaire().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire",
                            updated.getAnneeUniversitaire().getId()));
            reunion.setAnneeUniversitaire(annee);
        }

        if (enseignantIds != null) {
            List<Enseignant> enseignants = enseignantRepository.findAllById(enseignantIds);
            reunion.setEnseignants(new ArrayList<>(enseignants));
        }

        return reunionAnnuelleRepository.save(reunion);
    }

    @CacheEvict(value = "reunionsAnnuelles", allEntries = true)
    public void delete(Long id) {
        ReunionAnnuelle reunion = getById(id);
        reunion.softDelete();
        reunionAnnuelleRepository.save(reunion);
    }

    @CacheEvict(value = "reunionsAnnuelles", allEntries = true)
    public void restore(Long id) {
        ReunionAnnuelle reunion = reunionAnnuelleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReunionAnnuelle", id));
        reunion.restore();
        reunionAnnuelleRepository.save(reunion);
    }

    public ReunionAnnuelle addParticipant(Long reunionId, Long enseignantId) {
        ReunionAnnuelle reunion = getById(reunionId);
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", enseignantId));
        if (!reunion.getEnseignants().contains(enseignant)) {
            reunion.getEnseignants().add(enseignant);
        }
        return reunionAnnuelleRepository.save(reunion);
    }

    public void removeParticipant(Long reunionId, Long enseignantId) {
        ReunionAnnuelle reunion = getById(reunionId);
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", enseignantId));
        reunion.getEnseignants().remove(enseignant);
        reunionAnnuelleRepository.save(reunion);
    }
}
