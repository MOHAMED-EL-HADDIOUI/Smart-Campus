package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.domain.entity.Etape;
import fr.smartcampus.infrastructure.persistence.repository.AccreditationRepository;
import fr.smartcampus.infrastructure.persistence.repository.EtapeRepository;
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
public class EtapeService {

    private final EtapeRepository etapeRepository;
    private final AccreditationRepository accreditationRepository;

    private static final int MAX_ETAPES_PAR_ACCREDITATION = 3;

    public Etape create(Etape etape) {
        Accreditation accreditation = accreditationRepository.findById(etape.getAccreditation().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Accreditation", etape.getAccreditation().getId()));
        etape.setAccreditation(accreditation);
        validateMaxEtapes(accreditation.getId());
        return etapeRepository.save(etape);
    }

    @Transactional(readOnly = true)
    public Etape getById(Long id) {
        return etapeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etape", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Etape> getByAccreditation(Long accreditationId, Pageable pageable) {
        Page<Etape> page = etapeRepository.findByAccreditationId(accreditationId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Etape> getAll(Pageable pageable) {
        Page<Etape> page = etapeRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    public Etape update(Long id, Etape updated) {
        Etape etape = getById(id);
        etape.setIntitule(updated.getIntitule());
        etape.setAbreviation(updated.getAbreviation());
        if (updated.getAccreditation() != null && updated.getAccreditation().getId() != null) {
            Accreditation accreditation = accreditationRepository.findById(updated.getAccreditation().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Accreditation", updated.getAccreditation().getId()));
            etape.setAccreditation(accreditation);
        }
        return etapeRepository.save(etape);
    }

    public void delete(Long id) {
        Etape etape = getById(id);
        etape.softDelete();
        etapeRepository.save(etape);
    }

    public void restore(Long id) {
        Etape etape = etapeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etape", id));
        etape.restore();
        etapeRepository.save(etape);
    }

    private void validateMaxEtapes(Long accreditationId) {
        List<Etape> existingEtapes = etapeRepository.findByAccreditationId(accreditationId);
        if (existingEtapes.size() >= MAX_ETAPES_PAR_ACCREDITATION) {
            throw new BadRequestException(
                    "Une accreditation ne peut pas avoir plus de " + MAX_ETAPES_PAR_ACCREDITATION + " etapes."
            );
        }
    }
}
