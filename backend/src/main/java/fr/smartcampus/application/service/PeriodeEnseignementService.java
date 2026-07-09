package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.PeriodeEnseignement;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
import fr.smartcampus.infrastructure.persistence.repository.PeriodeEnseignementRepository;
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
public class PeriodeEnseignementService {

    private final PeriodeEnseignementRepository periodeEnseignementRepository;
    private final AnneeUniversitaireRepository anneeUniversitaireRepository;

    @CacheEvict(value = "periodesEnseignement", allEntries = true)
    public PeriodeEnseignement create(PeriodeEnseignement periode) {
        AnneeUniversitaire annee = anneeUniversitaireRepository.findById(periode.getAnneeUniversitaire().getId())
                .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire",
                        periode.getAnneeUniversitaire().getId()));
        periode.setAnneeUniversitaire(annee);
        return periodeEnseignementRepository.save(periode);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "periodesEnseignement", key = "#id")
    public PeriodeEnseignement getById(Long id) {
        return periodeEnseignementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PeriodeEnseignement", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<PeriodeEnseignement> getByAnnee(Long anneeId, Pageable pageable) {
        Page<PeriodeEnseignement> page = periodeEnseignementRepository.findByAnneeUniversitaireId(anneeId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<PeriodeEnseignement> getAll(Pageable pageable) {
        Page<PeriodeEnseignement> page = periodeEnseignementRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "periodesEnseignement", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize + '_' + #pageable.sort.toString()")
    public PaginatedResponse<PeriodeEnseignement> getAllCached(Pageable pageable) {
        Page<PeriodeEnseignement> page = periodeEnseignementRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @CacheEvict(value = "periodesEnseignement", allEntries = true)
    public PeriodeEnseignement update(Long id, PeriodeEnseignement updated) {
        PeriodeEnseignement periode = getById(id);
        periode.setLibelle(updated.getLibelle());
        periode.setDateDebut(updated.getDateDebut());
        periode.setDateFin(updated.getDateFin());
        if (updated.getAnneeUniversitaire() != null && updated.getAnneeUniversitaire().getId() != null) {
            AnneeUniversitaire annee = anneeUniversitaireRepository
                    .findById(updated.getAnneeUniversitaire().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire",
                            updated.getAnneeUniversitaire().getId()));
            periode.setAnneeUniversitaire(annee);
        }
        return periodeEnseignementRepository.save(periode);
    }

    @CacheEvict(value = "periodesEnseignement", allEntries = true)
    public void delete(Long id) {
        PeriodeEnseignement periode = getById(id);
        periode.softDelete();
        periodeEnseignementRepository.save(periode);
    }

    @CacheEvict(value = "periodesEnseignement", allEntries = true)
    public void restore(Long id) {
        PeriodeEnseignement periode = periodeEnseignementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PeriodeEnseignement", id));
        periode.restore();
        periodeEnseignementRepository.save(periode);
    }
}
