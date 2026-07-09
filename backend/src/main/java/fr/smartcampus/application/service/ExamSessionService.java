package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ExamSession;
import fr.smartcampus.infrastructure.persistence.repository.ExamSessionRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.ExamSessionStatus;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ExamSessionService {

    private final ExamSessionRepository examSessionRepository;

    @CacheEvict(value = "examSessions", allEntries = true)
    public ExamSession create(ExamSession examSession) {
        return examSessionRepository.save(examSession);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "examSessions", key = "#id")
    public ExamSession getById(Long id) {
        return examSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSession", id));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "examSessions", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<ExamSession> getAll(Pageable pageable) {
        Page<ExamSession> page = examSessionRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<ExamSession> getByStatus(ExamSessionStatus status) {
        return examSessionRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<ExamSession> getByAnneeUniversitaire(Long anneeUniversitaireId, Pageable pageable) {
        Page<ExamSession> page = examSessionRepository.findByAnneeUniversitaireId(anneeUniversitaireId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<ExamSession> getActiveSessions() {
        LocalDate today = LocalDate.now();
        return examSessionRepository.findByStartDateBetween(today.minusDays(1), today.plusDays(1));
    }

    @CacheEvict(value = "examSessions", allEntries = true)
    public ExamSession update(Long id, ExamSession updated) {
        ExamSession examSession = getById(id);
        examSession.setName(updated.getName());
        examSession.setStartDate(updated.getStartDate());
        examSession.setEndDate(updated.getEndDate());
        examSession.setStatus(updated.getStatus());
        if (updated.getAnneeUniversitaireId() != null) {
            examSession.setAnneeUniversitaireId(updated.getAnneeUniversitaireId());
        }
        return examSessionRepository.save(examSession);
    }

    @CacheEvict(value = "examSessions", allEntries = true)
    public ExamSession updateStatus(Long id, ExamSessionStatus status) {
        ExamSession examSession = getById(id);
        examSession.setStatus(status);
        return examSessionRepository.save(examSession);
    }

    @CacheEvict(value = "examSessions", allEntries = true)
    public void delete(Long id) {
        ExamSession examSession = getById(id);
        examSession.softDelete();
        examSessionRepository.save(examSession);
    }

    @CacheEvict(value = "examSessions", allEntries = true)
    public void restore(Long id) {
        ExamSession examSession = examSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExamSession", id));
        examSession.restore();
        examSessionRepository.save(examSession);
    }
}
