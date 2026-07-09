package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.infrastructure.persistence.repository.AnneeUniversitaireRepository;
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
public class AnneeUniversitaireService {

    private final AnneeUniversitaireRepository anneeUniversitaireRepository;

    @CacheEvict(value = "anneesUniversitaires", allEntries = true)
    public AnneeUniversitaire create(AnneeUniversitaire anneeUniversitaire) {
        return anneeUniversitaireRepository.save(anneeUniversitaire);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "anneesUniversitaires", key = "#id")
    public AnneeUniversitaire getById(Long id) {
        return anneeUniversitaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire", id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "anneesUniversitaires", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<AnneeUniversitaire> getAll(Pageable pageable) {
        Page<AnneeUniversitaire> page = anneeUniversitaireRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @CacheEvict(value = "anneesUniversitaires", allEntries = true)
    public AnneeUniversitaire update(Long id, AnneeUniversitaire updated) {
        AnneeUniversitaire annee = getById(id);
        annee.setLibelle(updated.getLibelle());
        annee.setDateDebut(updated.getDateDebut());
        annee.setDateFin(updated.getDateFin());
        return anneeUniversitaireRepository.save(annee);
    }

    @CacheEvict(value = "anneesUniversitaires", allEntries = true)
    public void delete(Long id) {
        AnneeUniversitaire annee = getById(id);
        annee.softDelete();
        anneeUniversitaireRepository.save(annee);
    }

    @CacheEvict(value = "anneesUniversitaires", allEntries = true)
    public void restore(Long id) {
        AnneeUniversitaire annee = anneeUniversitaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AnneeUniversitaire", id));
        annee.restore();
        anneeUniversitaireRepository.save(annee);
    }
}
