package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ExamAttendance;
import fr.smartcampus.infrastructure.persistence.repository.ExamAttendanceRepository;
import fr.smartcampus.shared.enums.AttendanceStatus;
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
public class ExamAttendanceService {

    private final ExamAttendanceRepository examAttendanceRepository;

    @CacheEvict(value = "examAttendances", allEntries = true)
    public ExamAttendance create(ExamAttendance examAttendance) {
        if (examAttendanceRepository.findByExamIdAndStudentId(
                examAttendance.getExamId(), examAttendance.getStudentId()).isPresent()) {
            throw new BadRequestException("L'étudiant est déjà inscrit à cet examen");
        }
        if (examAttendance.getArrivalTime() == null) {
            examAttendance.setArrivalTime(java.time.Instant.now());
        }
        return examAttendanceRepository.save(examAttendance);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "examAttendances", key = "#id")
    public ExamAttendance getById(Long id) {
        return examAttendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExamAttendance", id));
    }

    @Transactional(readOnly = true)
    public List<ExamAttendance> getByExamId(Long examId) {
        return examAttendanceRepository.findByExamId(examId);
    }

    @Transactional(readOnly = true)
    public List<ExamAttendance> getByStudentId(Long studentId) {
        return examAttendanceRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public ExamAttendance getByExamAndStudent(Long examId, Long studentId) {
        return examAttendanceRepository.findByExamIdAndStudentId(examId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("ExamAttendance", "examId+studentId",
                        examId + "+" + studentId));
    }

    @Transactional(readOnly = true)
    public List<ExamAttendance> getByExamAndStatus(Long examId, AttendanceStatus status) {
        return examAttendanceRepository.findByExamIdAndStatus(examId, status);
    }

    @Transactional(readOnly = true)
    public long countByExamAndStatus(Long examId, AttendanceStatus status) {
        return examAttendanceRepository.countByExamIdAndStatus(examId, status);
    }

    @CacheEvict(value = "examAttendances", allEntries = true)
    public ExamAttendance updateStatus(Long id, AttendanceStatus status, String remarks) {
        ExamAttendance attendance = getById(id);
        attendance.setStatus(status);
        if (remarks != null) {
            attendance.setRemarks(remarks);
        }
        if (status == AttendanceStatus.LATE && attendance.getArrivalTime() == null) {
            attendance.setArrivalTime(java.time.Instant.now());
        }
        return examAttendanceRepository.save(attendance);
    }

    @CacheEvict(value = "examAttendances", allEntries = true)
    public void delete(Long id) {
        ExamAttendance attendance = getById(id);
        attendance.softDelete();
        examAttendanceRepository.save(attendance);
    }

    @CacheEvict(value = "examAttendances", allEntries = true)
    public void restore(Long id) {
        ExamAttendance attendance = examAttendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExamAttendance", id));
        attendance.restore();
        examAttendanceRepository.save(attendance);
    }
}
