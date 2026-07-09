package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AffectationDept;
import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.domain.entity.EnseignantPermanent;
import fr.smartcampus.infrastructure.persistence.repository.AffectationDeptRepository;
import fr.smartcampus.infrastructure.persistence.repository.DepartementRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantPermanentRepository;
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
public class AffectationDeptService {

    private final AffectationDeptRepository affectationDeptRepository;
    private final EnseignantPermanentRepository enseignantPermanentRepository;
    private final DepartementRepository departementRepository;

    public AffectationDept create(AffectationDept affectation) {
        EnseignantPermanent permanent = enseignantPermanentRepository
                .findById(affectation.getEnseignantPermanent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("EnseignantPermanent",
                        affectation.getEnseignantPermanent().getId()));
        Departement departement = departementRepository.findById(affectation.getDepartement().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Departement",
                        affectation.getDepartement().getId()));
        affectation.setEnseignantPermanent(permanent);
        affectation.setDepartement(departement);
        return affectationDeptRepository.save(affectation);
    }

    @Transactional(readOnly = true)
    public AffectationDept getById(Long id) {
        return affectationDeptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AffectationDept", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AffectationDept> getAll(Pageable pageable) {
        Page<AffectationDept> page = affectationDeptRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AffectationDept> getByEnseignant(Long enseignantId, Pageable pageable) {
        Page<AffectationDept> page = affectationDeptRepository.findByEnseignantPermanentId(enseignantId, pageable);
        return PaginatedResponse.of(page);
    }

    public AffectationDept update(Long id, AffectationDept updated) {
        AffectationDept affectation = getById(id);
        affectation.setDateDebut(updated.getDateDebut());
        affectation.setDateFin(updated.getDateFin());
        if (updated.getEnseignantPermanent() != null && updated.getEnseignantPermanent().getId() != null) {
            EnseignantPermanent permanent = enseignantPermanentRepository
                    .findById(updated.getEnseignantPermanent().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("EnseignantPermanent",
                            updated.getEnseignantPermanent().getId()));
            affectation.setEnseignantPermanent(permanent);
        }
        if (updated.getDepartement() != null && updated.getDepartement().getId() != null) {
            Departement departement = departementRepository.findById(updated.getDepartement().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Departement",
                            updated.getDepartement().getId()));
            affectation.setDepartement(departement);
        }
        return affectationDeptRepository.save(affectation);
    }

    public void delete(Long id) {
        AffectationDept affectation = getById(id);
        affectation.softDelete();
        affectationDeptRepository.save(affectation);
    }

    public void restore(Long id) {
        AffectationDept affectation = affectationDeptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AffectationDept", id));
        affectation.restore();
        affectationDeptRepository.save(affectation);
    }
}
