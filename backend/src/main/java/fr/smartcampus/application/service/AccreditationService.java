package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.infrastructure.persistence.repository.AccreditationRepository;
import fr.smartcampus.infrastructure.persistence.repository.FiliereRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AccreditationService {

    private final AccreditationRepository accreditationRepository;
    private final FiliereRepository filiereRepository;

    public Accreditation create(Accreditation accreditation) {
        Filiere filiere = filiereRepository.findById(accreditation.getFiliere().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Filiere", accreditation.getFiliere().getId()));
        accreditation.setFiliere(filiere);
        validateDates(accreditation);
        return accreditationRepository.save(accreditation);
    }

    @Transactional(readOnly = true)
    public Accreditation getById(Long id) {
        return accreditationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accreditation", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Accreditation> getByFiliere(Long filiereId, Pageable pageable) {
        Page<Accreditation> page = accreditationRepository.findByFiliereId(filiereId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Accreditation> getAll(Pageable pageable) {
        Page<Accreditation> page = accreditationRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    public Accreditation update(Long id, Accreditation updated) {
        Accreditation accreditation = getById(id);
        accreditation.setDateDebut(updated.getDateDebut());
        accreditation.setDateFin(updated.getDateFin());
        if (updated.getFiliere() != null && updated.getFiliere().getId() != null) {
            Filiere filiere = filiereRepository.findById(updated.getFiliere().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Filiere", updated.getFiliere().getId()));
            accreditation.setFiliere(filiere);
        }
        validateDates(accreditation);
        return accreditationRepository.save(accreditation);
    }

    public void delete(Long id) {
        Accreditation accreditation = getById(id);
        accreditation.softDelete();
        accreditationRepository.save(accreditation);
    }

    public void restore(Long id) {
        Accreditation accreditation = accreditationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accreditation", id));
        accreditation.restore();
        accreditationRepository.save(accreditation);
    }

    private void validateDates(Accreditation accreditation) {
        if (accreditation.getDateFin().isBefore(accreditation.getDateDebut())
                || accreditation.getDateFin().isEqual(accreditation.getDateDebut())) {
            throw new BadRequestException("La date de fin doit etre strictement apres la date de debut.");
        }
    }
}
