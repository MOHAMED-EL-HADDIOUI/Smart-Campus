package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.domain.entity.Student;
import fr.smartcampus.infrastructure.persistence.repository.FiliereRepository;
import fr.smartcampus.infrastructure.persistence.repository.StudentRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.StudentStatus;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;
    private final FiliereRepository filiereRepository;

    public Student create(Student student) {
        log.info("Creating new student");
        student.setStudentCode(generateStudentCode());
        Student saved = studentRepository.save(student);
        log.info("Student created with code {}", saved.getStudentCode());
        return saved;
    }

    @Transactional(readOnly = true)
    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Student> getAll(Pageable pageable) {
        Page<Student> page = studentRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Student> getByFiliere(Long filiereId, Pageable pageable) {
        Page<Student> page = studentRepository.findByFiliereId(filiereId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Student> getByStatus(StudentStatus status, Pageable pageable) {
        Page<Student> page = studentRepository.findByStatus(status, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Student> search(String query, Pageable pageable) {
        Page<Student> page = studentRepository.searchByFirstNameOrLastNameOrEmail(query, pageable);
        return PaginatedResponse.of(page);
    }

    public Student update(Long id, Student updated) {
        log.info("Updating student with id {}", id);
        Student student = getById(id);
        student.setFirstName(updated.getFirstName());
        student.setLastName(updated.getLastName());
        student.setEmail(updated.getEmail());
        student.setDateOfBirth(updated.getDateOfBirth());
        student.setGender(updated.getGender());
        student.setNationality(updated.getNationality());
        student.setPhone(updated.getPhone());
        student.setAddress(updated.getAddress());
        student.setCity(updated.getCity());
        student.setCountry(updated.getCountry());
        student.setPhotoUrl(updated.getPhotoUrl());
        student.setEnrollmentDate(updated.getEnrollmentDate());
        student.setGraduationDate(updated.getGraduationDate());
        student.setCurrentLevel(updated.getCurrentLevel());
        student.setGpa(updated.getGpa());
        student.setEctsCredits(updated.getEctsCredits());
        if (updated.getFiliereId() != null) {
            filiereRepository.findById(updated.getFiliereId())
                    .orElseThrow(() -> new ResourceNotFoundException("Filiere", updated.getFiliereId()));
            student.setFiliereId(updated.getFiliereId());
        }
        return studentRepository.save(student);
    }

    public void delete(Long id) {
        log.info("Deleting student with id {}", id);
        Student student = getById(id);
        student.softDelete();
        studentRepository.save(student);
    }

    public void restore(Long id) {
        log.info("Restoring student with id {}", id);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        student.restore();
        studentRepository.save(student);
    }

    public Student transfer(Long studentId, Long newFiliereId) {
        log.info("Transferring student {} to filiere {}", studentId, newFiliereId);
        Student student = getById(studentId);
        filiereRepository.findById(newFiliereId)
                .orElseThrow(() -> new ResourceNotFoundException("Filiere", newFiliereId));
        student.setFiliereId(newFiliereId);
        student.setStatus(StudentStatus.TRANSFERRED);
        return studentRepository.save(student);
    }

    public Student updateStatus(Long id, StudentStatus status) {
        log.info("Updating student {} status to {}", id, status);
        Student student = getById(id);
        student.setStatus(status);
        if (status == StudentStatus.GRADUATED) {
            student.setGraduationDate(java.time.LocalDate.now());
        }
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStudentStats() {
        log.info("Fetching student statistics");
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", studentRepository.count());
        stats.put("activeStudents", studentRepository.countByStatus(StudentStatus.ACTIVE));
        stats.put("graduatedStudents", studentRepository.countByStatus(StudentStatus.GRADUATED));
        stats.put("inactiveStudents", studentRepository.countByStatus(StudentStatus.INACTIVE));
        stats.put("suspendedStudents", studentRepository.countByStatus(StudentStatus.SUSPENDED));
        stats.put("transferredStudents", studentRepository.countByStatus(StudentStatus.TRANSFERRED));
        stats.put("deferredStudents", studentRepository.countByStatus(StudentStatus.DEFERRED));

        List<Filiere> filieres = filiereRepository.findAll();
        Map<String, Long> byFiliere = new HashMap<>();
        for (Filiere f : filieres) {
            long count = studentRepository.countByFiliereId(f.getId());
            if (count > 0) {
                byFiliere.put(f.getTitre(), count);
            }
        }
        stats.put("studentsByFiliere", byFiliere);

        List<Object[]> byLevel = studentRepository.countActiveByLevel();
        Map<String, Long> byLevelMap = new HashMap<>();
        for (Object[] row : byLevel) {
            String level = (String) row[0];
            Long count = (Long) row[1];
            if (level != null) {
                byLevelMap.put(level, count);
            }
        }
        stats.put("studentsByLevel", byLevelMap);

        return stats;
    }

    private String generateStudentCode() {
        long count = studentRepository.count();
        String year = String.valueOf(Year.now().getValue());
        String seq = String.format("%04d", count + 1);
        return "STU" + year + seq;
    }
}
