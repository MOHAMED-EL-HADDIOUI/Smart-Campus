package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AdmissionApplication;
import fr.smartcampus.domain.entity.Student;
import fr.smartcampus.infrastructure.persistence.repository.AdmissionApplicationRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.StudentStatus;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class AdmissionService {

    private final AdmissionApplicationRepository admissionApplicationRepository;
    private final StudentService studentService;

    public AdmissionApplication submitApplication(AdmissionApplication application) {
        application.setApplicationNumber(generateApplicationNumber());
        application.setStatus("SUBMITTED");
        application.setSubmittedAt(LocalDateTime.now());
        return admissionApplicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public AdmissionApplication getById(Long id) {
        return admissionApplicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AdmissionApplication", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AdmissionApplication> getAll(Pageable pageable) {
        Page<AdmissionApplication> page = admissionApplicationRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AdmissionApplication> getByStatus(String status, Pageable pageable) {
        Page<AdmissionApplication> page = admissionApplicationRepository.findByStatus(status, pageable);
        return PaginatedResponse.of(page);
    }

    public AdmissionApplication reviewApplication(Long id, String decision, String notes) {
        AdmissionApplication application = getById(id);
        application.setDecision(decision);
        application.setDecisionNotes(notes);
        application.setReviewedAt(LocalDateTime.now());
        if ("ACCEPTED".equalsIgnoreCase(decision)) {
            application.setStatus("ACCEPTED");
        } else if ("REJECTED".equalsIgnoreCase(decision)) {
            application.setStatus("REJECTED");
        } else if ("WAITLISTED".equalsIgnoreCase(decision)) {
            application.setStatus("WAITLISTED");
        }
        return admissionApplicationRepository.save(application);
    }

    public Student enrollStudent(Long id) {
        AdmissionApplication application = getById(id);
        if (!"ACCEPTED".equalsIgnoreCase(application.getStatus())) {
            throw new BadRequestException("Only accepted applications can be enrolled");
        }

        Student student = Student.builder()
                .firstName(application.getCandidateFirstName())
                .lastName(application.getCandidateLastName())
                .email(application.getCandidateEmail())
                .dateOfBirth(application.getDateOfBirth())
                .nationality(application.getNationality())
                .phone(application.getCandidatePhone())
                .enrollmentDate(LocalDate.now())
                .filiereId(application.getAppliedFiliereId())
                .status(StudentStatus.ACTIVE)
                .build();

        Student created = studentService.create(student);

        application.setStatus("ENROLLED");
        admissionApplicationRepository.save(application);

        return created;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAdmissionStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalApplications", admissionApplicationRepository.count());

        Map<String, Long> byStatus = new HashMap<>();
        for (Object[] row : admissionApplicationRepository.countByStatusGrouped()) {
            String status = (String) row[0];
            Long count = (Long) row[1];
            byStatus.put(status, count);
        }
        stats.put("applicationsByStatus", byStatus);

        return stats;
    }

    private String generateApplicationNumber() {
        long count = admissionApplicationRepository.count();
        String year = String.valueOf(Year.now().getValue());
        String seq = String.format("%03d", count + 1);
        return "ADM" + year + seq;
    }
}
