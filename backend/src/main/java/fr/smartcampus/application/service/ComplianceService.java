package fr.smartcampus.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.ComplianceAssessment;
import fr.smartcampus.domain.entity.ComplianceControl;
import fr.smartcampus.domain.entity.ComplianceStandard;
import fr.smartcampus.infrastructure.compliance.standards.*;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceAssessmentRepository;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceControlRepository;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceStandardRepository;
import fr.smartcampus.shared.enums.AssessmentStatus;
import fr.smartcampus.shared.enums.ControlStatus;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ComplianceService {

    private final ComplianceStandardRepository standardRepository;
    private final ComplianceAssessmentRepository assessmentRepository;
    private final ComplianceControlRepository controlRepository;
    private final ObjectMapper objectMapper;

    private final GDPRStandard gdprStandard;
    private final FERPAStandard ferpaStandard;
    private final HIPAAStandard hipaaStandard;
    private final SOC2Standard soc2Standard;
    private final ISO27001Standard iso27001Standard;
    private final NISTStandard nistStandard;

    public List<ComplianceStandard> getAllStandards() {
        log.info("Fetching all compliance standards");
        return standardRepository.findAll();
    }

    public ComplianceStandard getStandardById(Long id) {
        return standardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compliance standard not found with id: " + id));
    }

    public List<ComplianceStandard> getStandardsByCategory(String category) {
        try {
            var standardCategory = fr.smartcampus.shared.enums.ComplianceStandardCategory.valueOf(category.toUpperCase());
            return standardRepository.findByCategory(standardCategory,
                    org.springframework.data.domain.PageRequest.of(0, 100)).getContent();
        } catch (IllegalArgumentException e) {
            return Collections.emptyList();
        }
    }

    public ComplianceAssessment assessCompliance(Long standardId, Long tenantId, String assessedBy) {
        log.info("Assessing compliance for standard {} and tenant {}", standardId, tenantId);
        ComplianceStandard standard = getStandardById(standardId);

        ComplianceAssessment assessment = ComplianceAssessment.builder()
                .standardId(standardId)
                .tenantId(tenantId)
                .status(AssessmentStatus.IN_PROGRESS)
                .assessedBy(assessedBy)
                .assessedAt(LocalDateTime.now())
                .build();

        assessment = assessmentRepository.save(assessment);

        // Create controls based on standard requirements
        List<ComplianceControl> controls = createControlsFromStandard(standard, tenantId, assessment.getId());
        controlRepository.saveAll(controls);

        // Calculate initial score
        double score = calculateComplianceScore(controls);
        Double completionPercentage = calculateCompletionPercentage(controls);

        assessment.setScore(score);
        assessment.setCompletionPercentage(completionPercentage);
        assessment.setStatus(AssessmentStatus.COMPLETED);
        assessment.setAssessedAt(LocalDateTime.now());

        try {
            Map<String, Object> findings = new LinkedHashMap<>();
            findings.put("totalControls", controls.size());
            findings.put("compliantControls", controls.stream()
                    .filter(c -> c.getStatus() == ControlStatus.COMPLIANT).count());
            findings.put("nonCompliantControls", controls.stream()
                    .filter(c -> c.getStatus() == ControlStatus.NON_COMPLIANT).count());
            findings.put("partialControls", controls.stream()
                    .filter(c -> c.getStatus() == ControlStatus.PARTIAL).count());
            assessment.setFindings(objectMapper.writeValueAsString(findings));
        } catch (Exception e) {
            log.error("Error serializing findings", e);
        }

        return assessmentRepository.save(assessment);
    }

    private List<ComplianceControl> createControlsFromStandard(ComplianceStandard standard,
                                                               Long tenantId, Long assessmentId) {
        List<ComplianceControl> controls = new ArrayList<>();
        Map<String, Object> requirements = getRequirementsForStandard(standard.getName());

        if (requirements != null) {
            for (Map.Entry<String, Object> entry : requirements.entrySet()) {
                if (entry.getValue() instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, String>> reqList = (List<Map<String, String>>) entry.getValue();
                    for (Map<String, String> req : reqList) {
                        ComplianceControl control = ComplianceControl.builder()
                                .standardId(standard.getId())
                                .controlId(req.get("id"))
                                .description(req.get("description"))
                                .status(ControlStatus.NOT_ASSESSED)
                                .tenantId(tenantId)
                                .assessmentId(assessmentId)
                                .build();
                        controls.add(control);
                    }
                }
            }
        }

        return controls;
    }

    private Map<String, Object> getRequirementsForStandard(String standardName) {
        return switch (standardName.toUpperCase()) {
            case "GDPR" -> gdprStandard.getRequirements();
            case "FERPA" -> ferpaStandard.getRequirements();
            case "HIPAA" -> hipaaStandard.getRequirements();
            case "SOC 2", "SOC2" -> soc2Standard.getRequirements();
            case "ISO 27001", "ISO27001" -> iso27001Standard.getRequirements();
            case "NIST CSF", "NIST" -> nistStandard.getRequirements();
            default -> null;
        };
    }

    private double calculateComplianceScore(List<ComplianceControl> controls) {
        if (controls.isEmpty()) return 0.0;

        long total = controls.size();
        long compliant = controls.stream().filter(c -> c.getStatus() == ControlStatus.COMPLIANT).count();
        long partial = controls.stream().filter(c -> c.getStatus() == ControlStatus.PARTIAL).count();

        return ((compliant * 1.0 + partial * 0.5) / total) * 100;
    }

    private Double calculateCompletionPercentage(List<ComplianceControl> controls) {
        if (controls.isEmpty()) return 0.0;

        long assessed = controls.stream()
                .filter(c -> c.getStatus() != ControlStatus.NOT_ASSESSED).count();

        return (double) assessed / controls.size() * 100;
    }

    public Map<String, Object> generateReport(Long assessmentId) {
        log.info("Generating compliance report for assessment {}", assessmentId);
        ComplianceAssessment assessment = assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found with id: " + assessmentId));

        List<ComplianceControl> controls = controlRepository.findByAssessmentId(assessmentId);
        ComplianceStandard standard = getStandardById(assessment.getStandardId());

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("assessmentId", assessment.getId());
        report.put("standard", standard.getName());
        report.put("status", assessment.getStatus());
        report.put("score", assessment.getScore());
        report.put("completionPercentage", assessment.getCompletionPercentage());
        report.put("assessedAt", assessment.getAssessedAt());
        report.put("assessedBy", assessment.getAssessedBy());

        // Control summary
        Map<String, Long> controlSummary = new LinkedHashMap<>();
        controlSummary.put("total", (long) controls.size());
        controlSummary.put("compliant", controls.stream().filter(c -> c.getStatus() == ControlStatus.COMPLIANT).count());
        controlSummary.put("nonCompliant", controls.stream().filter(c -> c.getStatus() == ControlStatus.NON_COMPLIANT).count());
        controlSummary.put("partial", controls.stream().filter(c -> c.getStatus() == ControlStatus.PARTIAL).count());
        controlSummary.put("notAssessed", controls.stream().filter(c -> c.getStatus() == ControlStatus.NOT_ASSESSED).count());
        report.put("controlSummary", controlSummary);

        // Detailed controls
        List<Map<String, Object>> controlDetails = new ArrayList<>();
        for (ComplianceControl control : controls) {
            Map<String, Object> controlDetail = new LinkedHashMap<>();
            controlDetail.put("controlId", control.getControlId());
            controlDetail.put("description", control.getDescription());
            controlDetail.put("status", control.getStatus());
            controlDetail.put("evidence", control.getEvidence());
            controlDetail.put("notes", control.getNotes());
            controlDetails.add(controlDetail);
        }
        report.put("controls", controlDetails);

        // Findings
        if (assessment.getFindings() != null) {
            try {
                report.put("findings", objectMapper.readValue(assessment.getFindings(), Map.class));
            } catch (Exception e) {
                report.put("findings", assessment.getFindings());
            }
        }

        return report;
    }

    public ComplianceControl trackControl(Long controlId) {
        return controlRepository.findById(controlId)
                .orElseThrow(() -> new ResourceNotFoundException("Control not found with id: " + controlId));
    }

    public List<ComplianceControl> trackControlsByStandard(Long standardId) {
        return controlRepository.findByStandardId(standardId);
    }

    public List<ComplianceControl> getControlsByTenant(Long tenantId) {
        log.info("Fetching controls for tenant {}", tenantId);
        long totalCount = controlRepository.countByTenantIdAndStatus(tenantId, ControlStatus.COMPLIANT)
                + controlRepository.countByTenantIdAndStatus(tenantId, ControlStatus.NON_COMPLIANT)
                + controlRepository.countByTenantIdAndStatus(tenantId, ControlStatus.PARTIAL)
                + controlRepository.countByTenantIdAndStatus(tenantId, ControlStatus.NOT_ASSESSED);

        int pageSize = Math.min((int) totalCount, 100);
        return controlRepository.findByTenantId(tenantId,
                org.springframework.data.domain.PageRequest.of(0, pageSize)).getContent();
    }

    public Map<String, Object> alertOnNonCompliance(Long tenantId) {
        List<ComplianceControl> nonCompliantControls = controlRepository.findNonCompliantControls(tenantId);

        Map<String, Object> alert = new LinkedHashMap<>();
        alert.put("tenantId", tenantId);
        alert.put("alertCount", nonCompliantControls.size());
        alert.put("timestamp", LocalDateTime.now());
        alert.put("severity", nonCompliantControls.size() > 10 ? "HIGH" : "MEDIUM");
        alert.put("nonCompliantControls", nonCompliantControls.stream()
                .map(c -> Map.of(
                        "controlId", c.getControlId(),
                        "description", c.getDescription(),
                        "standardId", c.getStandardId()
                ))
                .toList());

        if (!nonCompliantControls.isEmpty()) {
            log.warn("Non-compliance alert for tenant {}: {} non-compliant controls found",
                    tenantId, nonCompliantControls.size());
        }

        return alert;
    }

    public Map<String, Object> getComplianceDashboard(Long tenantId) {
        log.info("Fetching compliance dashboard for tenant {}", tenantId);
        Map<String, Object> dashboard = new LinkedHashMap<>();

        // Get all assessments for tenant
        long assessmentCount = assessmentRepository.countByTenantIdAndStatus(tenantId, AssessmentStatus.COMPLETED);
        long totalAssessments = assessmentRepository.countByTenantIdAndStatus(tenantId, AssessmentStatus.IN_PROGRESS)
                + assessmentCount;

        // Summary stats
        dashboard.put("totalAssessments", totalAssessments);
        dashboard.put("completedAssessments", assessmentCount);
        dashboard.put("averageScore", assessmentRepository.getAverageScoreByTenantId(tenantId));

        // Control statistics
        long compliantControls = controlRepository.countByTenantIdAndStatus(tenantId, ControlStatus.COMPLIANT);
        long nonCompliantControls = controlRepository.countByTenantIdAndStatus(tenantId, ControlStatus.NON_COMPLIANT);
        long partialControls = controlRepository.countByTenantIdAndStatus(tenantId, ControlStatus.PARTIAL);
        long notAssessedControls = controlRepository.countByTenantIdAndStatus(tenantId, ControlStatus.NOT_ASSESSED);
        long totalControls = compliantControls + nonCompliantControls + partialControls + notAssessedControls;

        dashboard.put("totalControls", totalControls);
        dashboard.put("compliantControls", compliantControls);
        dashboard.put("nonCompliantControls", nonCompliantControls);

        return dashboard;
    }
}
