package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.EnseignantPermanent;
import fr.smartcampus.domain.entity.EnseignantVacataire;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantPermanentRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantVacataireRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.GradeEnum;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final EnseignantPermanentRepository enseignantPermanentRepository;
    private final EnseignantVacataireRepository enseignantVacataireRepository;

    @CacheEvict(value = "enseignants", allEntries = true)
    public Enseignant createPermanent(String nom, String prenom, String email, GradeEnum grade) {
        if (grade == null) {
            throw new BadRequestException("Le grade est obligatoire pour un enseignant permanent.");
        }
        EnseignantPermanent enseignant = EnseignantPermanent.builder()
                .nom(nom).prenom(prenom).email(email).grade(grade).build();
        return enseignantPermanentRepository.save(enseignant);
    }

    @CacheEvict(value = "enseignants", allEntries = true)
    public Enseignant createVacataire(String nom, String prenom, String email, String codeCIN) {
        if (codeCIN == null || codeCIN.isBlank()) {
            throw new BadRequestException("Le code CIN est obligatoire pour un enseignant vacataire.");
        }
        EnseignantVacataire enseignant = EnseignantVacataire.builder()
                .nom(nom).prenom(prenom).email(email).codeCIN(codeCIN).build();
        return enseignantVacataireRepository.save(enseignant);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "enseignants", key = "#id")
    public Enseignant getById(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "enseignants", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Enseignant> getAll(Pageable pageable) {
        Page<Enseignant> page = enseignantRepository.findAll(pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "enseignants", key = "'perm_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Enseignant> getPermanents(Pageable pageable) {
        Page<EnseignantPermanent> page = enseignantPermanentRepository.findAll(pageable);
        return toPaginatedResponse(page.map(e -> (Enseignant) e));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "enseignants", key = "'vac_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Enseignant> getVacataires(Pageable pageable) {
        Page<EnseignantVacataire> page = enseignantVacataireRepository.findAll(pageable);
        return toPaginatedResponse(page.map(e -> (Enseignant) e));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Enseignant> search(String query, Pageable pageable) {
        Page<Enseignant> page = enseignantRepository
                .findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        query, query, query, pageable);
        return toPaginatedResponse(page);
    }

    @CacheEvict(value = "enseignants", allEntries = true)
    public Enseignant update(Long id, Enseignant updated) {
        Enseignant enseignant = getById(id);
        enseignant.setNom(updated.getNom());
        enseignant.setPrenom(updated.getPrenom());
        enseignant.setEmail(updated.getEmail());
        return enseignantRepository.save(enseignant);
    }

    @CacheEvict(value = "enseignants", allEntries = true)
    public void delete(Long id) {
        Enseignant enseignant = getById(id);
        enseignant.softDelete();
        enseignantRepository.save(enseignant);
    }

    public void restore(Long id) {
        Enseignant enseignant = enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
        enseignant.restore();
        enseignantRepository.save(enseignant);
    }

    private PaginatedResponse<Enseignant> toPaginatedResponse(Page<Enseignant> page) {
        return PaginatedResponse.of(page);
    }
}
