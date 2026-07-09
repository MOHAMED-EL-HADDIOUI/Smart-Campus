package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Exam;
import fr.smartcampus.infrastructure.persistence.repository.ExamRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.ExamType;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class ExamService {

    private final ExamRepository examRepository;

    @CacheEvict(value = "exams", allEntries = true)
    public Exam create(Exam exam) {
        log.info("Creating exam with code '{}'", exam.getExamCode());
        if (examRepository.findByExamCode(exam.getExamCode()).isPresent()) {
            throw new BadRequestException("Un examen avec le code '" + exam.getExamCode() + "' existe déjà");
        }
        if (exam.getRoomId() != null) {
            List<Exam> conflicts = examRepository.findConflictingExams(
                    exam.getRoomId(), exam.getDate(), exam.getStartTime(), exam.getEndTime());
            if (!conflicts.isEmpty()) {
                throw new BadRequestException("La salle est déjà occupée pour ce créneau horaire");
            }
        }
        Exam saved = examRepository.save(exam);
        log.info("Exam created with id {}", saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "exams", key = "#id")
    public Exam getById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", id));
    }

    @Transactional(readOnly = true)
    public Exam getByCode(String examCode) {
        return examRepository.findByExamCode(examCode)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "code", examCode));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "exams", key = "'all_' + #pageable.pageNumber + '_' + #pageable.pageSize")
    public PaginatedResponse<Exam> getAll(Pageable pageable) {
        Page<Exam> page = examRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Exam> getBySession(Long sessionId, Pageable pageable) {
        Page<Exam> page = examRepository.findByExamSessionId(sessionId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<Exam> getByModule(String module) {
        return examRepository.findByModule(module);
    }

    @Transactional(readOnly = true)
    public List<Exam> getByType(ExamType type) {
        return examRepository.findByType(type);
    }

    @Transactional(readOnly = true)
    public List<Exam> getByDate(LocalDate date) {
        return examRepository.findByDate(date);
    }

    @Transactional(readOnly = true)
    public List<Exam> getByDateRange(LocalDate start, LocalDate end) {
        return examRepository.findByDateBetween(start, end);
    }

    @Transactional(readOnly = true)
    public List<Exam> getByRoom(Long roomId) {
        return examRepository.findByRoomId(roomId);
    }

    @CacheEvict(value = "exams", allEntries = true)
    public Exam update(Long id, Exam updated) {
        log.info("Updating exam with id {}", id);
        Exam exam = getById(id);
        exam.setTitle(updated.getTitle());
        exam.setModule(updated.getModule());
        exam.setDate(updated.getDate());
        exam.setStartTime(updated.getStartTime());
        exam.setEndTime(updated.getEndTime());
        exam.setRoomId(updated.getRoomId());
        exam.setMaxMarks(updated.getMaxMarks());
        exam.setPassMarks(updated.getPassMarks());
        exam.setType(updated.getType());
        return examRepository.save(exam);
    }

    @CacheEvict(value = "exams", allEntries = true)
    public void delete(Long id) {
        log.info("Deleting exam with id {}", id);
        Exam exam = getById(id);
        exam.softDelete();
        examRepository.save(exam);
    }

    @CacheEvict(value = "exams", allEntries = true)
    public void restore(Long id) {
        log.info("Restoring exam with id {}", id);
        Exam exam = examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", id));
        exam.restore();
        examRepository.save(exam);
    }
}
