package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AffectationEnseignement;
import fr.smartcampus.domain.entity.ActivitePedagogique;
import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.infrastructure.persistence.repository.AffectationEnseignementRepository;
import fr.smartcampus.infrastructure.persistence.repository.ActivitePedagogiqueRepository;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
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
public class AffectationEnseignementService {

    private final AffectationEnseignementRepository affectationEnseignementRepository;
    private final ActivitePedagogiqueRepository activitePedagogiqueRepository;
    private final EnseignantRepository enseignantRepository;
    private final AnneeUniversitaireRepository anneeUniversitaireRepository;

    public AffectationEnseignement create(AffectationEnseignement affectation) {
        ActivitePedagogique activite = activitePedagogiqueRepository
                .findById(affectation.getActivitePedagogique().getId())
                .orElseThrow(() -> new ResourceNotFoundException("ActivitePedagogique",
                        affectation.getActivitePedagogique().getId()));
        Enseignant enseignant = enseignantRepository.findById(affectation.getEnseignant().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant",
                        affectation.getEnseignant().getId()));
        AnneeUniversitaire annee = anneeUniversitaireRepository
                .findById(affectation.getAnneeUniversitaire().getId())
                .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire",
                        affectation.getAnneeUniversitaire().getId()));

        affectation.setActivitePedagogique(activite);
        affectation.setEnseignant(enseignant);
        affectation.setAnneeUniversitaire(annee);
        return affectationEnseignementRepository.save(affectation);
    }

    @Transactional(readOnly = true)
    public AffectationEnseignement getById(Long id) {
        return affectationEnseignementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AffectationEnseignement", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AffectationEnseignement> getAll(Pageable pageable) {
        Page<AffectationEnseignement> page = affectationEnseignementRepository.findAll(pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AffectationEnseignement> getByActivite(Long activiteId, Pageable pageable) {
        Page<AffectationEnseignement> page = affectationEnseignementRepository
                .findByActivitePedagogiqueId(activiteId, pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AffectationEnseignement> getByEnseignant(Long enseignantId, Pageable pageable) {
        Page<AffectationEnseignement> page = affectationEnseignementRepository
                .findByEnseignantId(enseignantId, pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AffectationEnseignement> getByAnnee(Long anneeId, Pageable pageable) {
        Page<AffectationEnseignement> page = affectationEnseignementRepository
                .findByAnneeUniversitaireId(anneeId, pageable);
        return toPaginatedResponse(page);
    }

    public AffectationEnseignement update(Long id, AffectationEnseignement updated) {
        AffectationEnseignement affectation = getById(id);
        affectation.setDateDebut(updated.getDateDebut());
        affectation.setDateFin(updated.getDateFin());

        if (updated.getActivitePedagogique() != null && updated.getActivitePedagogique().getId() != null) {
            ActivitePedagogique activite = activitePedagogiqueRepository
                    .findById(updated.getActivitePedagogique().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("ActivitePedagogique",
                            updated.getActivitePedagogique().getId()));
            affectation.setActivitePedagogique(activite);
        }
        if (updated.getEnseignant() != null && updated.getEnseignant().getId() != null) {
            Enseignant enseignant = enseignantRepository.findById(updated.getEnseignant().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Enseignant",
                            updated.getEnseignant().getId()));
            affectation.setEnseignant(enseignant);
        }
        if (updated.getAnneeUniversitaire() != null && updated.getAnneeUniversitaire().getId() != null) {
            AnneeUniversitaire annee = anneeUniversitaireRepository
                    .findById(updated.getAnneeUniversitaire().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire",
                            updated.getAnneeUniversitaire().getId()));
            affectation.setAnneeUniversitaire(annee);
        }
        return affectationEnseignementRepository.save(affectation);
    }

    public void delete(Long id) {
        AffectationEnseignement affectation = getById(id);
        affectation.softDelete();
        affectationEnseignementRepository.save(affectation);
    }

    public void restore(Long id) {
        AffectationEnseignement affectation = affectationEnseignementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AffectationEnseignement", id));
        affectation.restore();
        affectationEnseignementRepository.save(affectation);
    }

    private PaginatedResponse<AffectationEnseignement> toPaginatedResponse(Page<AffectationEnseignement> page) {
        return PaginatedResponse.of(page);
    }
}
