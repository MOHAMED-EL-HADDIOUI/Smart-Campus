package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Exam;
import fr.smartcampus.domain.entity.ExamMark;
import fr.smartcampus.infrastructure.persistence.repository.ExamMarkRepository;
import fr.smartcampus.infrastructure.persistence.repository.ExamRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ExamMarkService {

    private final ExamMarkRepository examMarkRepository;
    private final ExamRepository examRepository;

    @CacheEvict(value = "examMarks", allEntries = true)
    public ExamMark create(ExamMark examMark) {
        if (examMarkRepository.findByExamIdAndStudentId(
                examMark.getExamId(), examMark.getStudentId()).isPresent()) {
            throw new BadRequestException("L'étudiant a déjà une note pour cet examen");
        }
        Exam exam = examRepository.findById(examMark.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examMark.getExamId()));
        examMark.setIsPassed(examMark.getMarksObtained() >= exam.getPassMarks());
        examMark.setGradedAt(java.time.Instant.now());
        return examMarkRepository.save(examMark);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "examMarks", key = "#id")
    public ExamMark getById(Long id) {
        return examMarkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExamMark", id));
    }

    @Transactional(readOnly = true)
    public List<ExamMark> getByExamId(Long examId) {
        return examMarkRepository.findByExamId(examId);
    }

    @Transactional(readOnly = true)
    public List<ExamMark> getByStudentId(Long studentId) {
        return examMarkRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public ExamMark getByExamAndStudent(Long examId, Long studentId) {
        return examMarkRepository.findByExamIdAndStudentId(examId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("ExamMark", "examId+studentId",
                        examId + "+" + studentId));
    }

    @Transactional(readOnly = true)
    public List<ExamMark> getByExamAndPassed(Long examId, Boolean passed) {
        return examMarkRepository.findByExamIdAndIsPassed(examId, passed);
    }

    @Transactional(readOnly = true)
    public Double getAverageByExam(Long examId) {
        return examMarkRepository.findAverageMarksByExamId(examId);
    }

    @Transactional(readOnly = true)
    public Double getMaxByExam(Long examId) {
        return examMarkRepository.findMaxMarksByExamId(examId);
    }

    @Transactional(readOnly = true)
    public Double getMinByExam(Long examId) {
        return examMarkRepository.findMinMarksByExamId(examId);
    }

    @Transactional(readOnly = true)
    public Double getAverageByStudent(Long studentId) {
        return examMarkRepository.findAverageMarksByStudentId(studentId);
    }

    @CacheEvict(value = "examMarks", allEntries = true)
    public ExamMark update(Long id, ExamMark updated) {
        ExamMark examMark = getById(id);
        Exam exam = examRepository.findById(examMark.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam", examMark.getExamId()));
        examMark.setMarksObtained(updated.getMarksObtained());
        examMark.setGradeLetter(updated.getGradeLetter());
        examMark.setIsPassed(updated.getMarksObtained() >= exam.getPassMarks());
        examMark.setGradedBy(updated.getGradedBy());
        examMark.setGradedAt(java.time.Instant.now());
        return examMarkRepository.save(examMark);
    }

    @CacheEvict(value = "examMarks", allEntries = true)
    public void delete(Long id) {
        ExamMark examMark = getById(id);
        examMark.softDelete();
        examMarkRepository.save(examMark);
    }

    @CacheEvict(value = "examMarks", allEntries = true)
    public void restore(Long id) {
        ExamMark examMark = examMarkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExamMark", id));
        examMark.restore();
        examMarkRepository.save(examMark);
    }
}
