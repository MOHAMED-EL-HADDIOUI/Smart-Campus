package fr.smartcampus.application.service.enterprise;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.application.service.ComplianceService;
import fr.smartcampus.domain.entity.ComplianceAssessment;
import fr.smartcampus.domain.entity.ComplianceControl;
import fr.smartcampus.domain.entity.ComplianceStandard;
import fr.smartcampus.infrastructure.compliance.standards.*;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceAssessmentRepository;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceControlRepository;
import fr.smartcampus.infrastructure.persistence.repository.ComplianceStandardRepository;
import fr.smartcampus.shared.enums.AssessmentStatus;
import fr.smartcampus.shared.enums.ControlStatus;
import fr.smartcampus.shared.enums.ComplianceStatus;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ComplianceService Tests")
class ComplianceServiceTest {

    @Mock
    private ComplianceStandardRepository standardRepository;

    @Mock
    private ComplianceAssessmentRepository assessmentRepository;

    @Mock
    private ComplianceControlRepository controlRepository;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private GDPRStandard gdprStandard;

    @Mock
    private FERPAStandard ferpaStandard;

    @Mock
    private HIPAAStandard hipaaStandard;

    @Mock
    private SOC2Standard soc2Standard;

    @Mock
    private ISO27001Standard iso27001Standard;

    @Mock
    private NISTStandard nistStandard;

    @InjectMocks
    private ComplianceService complianceService;

    private ComplianceStandard createSampleStandard() {
        return ComplianceStandard.builder()
                .id(1L)
                .name("GDPR")
                .description("General Data Protection Regulation")
                .standardVersion("2024")
                .status(ComplianceStatus.ACTIVE)
                .tenantId(1L)
                .build();
    }

    private ComplianceAssessment createSampleAssessment() {
        return ComplianceAssessment.builder()
                .id(1L)
                .standardId(1L)
                .tenantId(1L)
                .status(AssessmentStatus.COMPLETED)
                .score(85.0)
                .completionPercentage(100.0)
                .assessedBy("admin@smartcampus.fr")
                .findings("{\"totalControls\": 10}")
                .build();
    }

    @Test
    @DisplayName("Should get all compliance standards")
    void getAllStandards_shouldReturnList() {
        ComplianceStandard std = createSampleStandard();
        when(standardRepository.findAll()).thenReturn(List.of(std));

        List<ComplianceStandard> result = complianceService.getAllStandards();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("GDPR");
    }

    @Test
    @DisplayName("Should get standard by ID")
    void getStandardById_shouldReturnStandard() {
        ComplianceStandard std = createSampleStandard();
        when(standardRepository.findById(1L)).thenReturn(Optional.of(std));

        ComplianceStandard result = complianceService.getStandardById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("GDPR");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when standard not found")
    void getStandardById_shouldThrowWhenNotFound() {
        when(standardRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> complianceService.getStandardById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Compliance standard not found");
    }

    @Test
    @DisplayName("Should generate compliance report")
    void generateReport_shouldReturnReportMap() {
        ComplianceAssessment assessment = createSampleAssessment();
        ComplianceStandard standard = createSampleStandard();
        ComplianceControl control = ComplianceControl.builder()
                .id(1L)
                .controlId("GDPR-001")
                .description("Data encryption at rest")
                .status(ControlStatus.COMPLIANT)
                .standardId(1L)
                .assessmentId(1L)
                .build();

        when(assessmentRepository.findById(1L)).thenReturn(Optional.of(assessment));
        when(controlRepository.findByAssessmentId(1L)).thenReturn(List.of(control));
        when(standardRepository.findById(1L)).thenReturn(Optional.of(standard));

        Map<String, Object> report = complianceService.generateReport(1L);

        assertThat(report).containsKey("assessmentId");
        assertThat(report).containsKey("standard");
        assertThat(report).containsKey("status");
        assertThat(report).containsKey("controlSummary");
        assertThat(report.get("standard")).isEqualTo("GDPR");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when generating report for non-existent assessment")
    void generateReport_shouldThrowWhenNotFound() {
        when(assessmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> complianceService.generateReport(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Assessment not found");
    }

    @Test
    @DisplayName("Should track control by ID")
    void trackControl_shouldReturnControl() {
        ComplianceControl control = ComplianceControl.builder()
                .id(1L)
                .controlId("GDPR-001")
                .status(ControlStatus.COMPLIANT)
                .standardId(1L)
                .build();

        when(controlRepository.findById(1L)).thenReturn(Optional.of(control));

        ComplianceControl result = complianceService.trackControl(1L);

        assertThat(result).isNotNull();
        assertThat(result.getControlId()).isEqualTo("GDPR-001");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when tracking non-existent control")
    void trackControl_shouldThrowWhenNotFound() {
        when(controlRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> complianceService.trackControl(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Control not found");
    }

    @Test
    @DisplayName("Should get controls by tenant")
    void getControlsByTenant_shouldReturnControls() {
        ComplianceControl control = ComplianceControl.builder()
                .id(1L)
                .controlId("GDPR-001")
                .status(ControlStatus.COMPLIANT)
                .tenantId(1L)
                .build();

        when(controlRepository.countByTenantIdAndStatus(1L, ControlStatus.COMPLIANT)).thenReturn(1L);
        when(controlRepository.countByTenantIdAndStatus(1L, ControlStatus.NON_COMPLIANT)).thenReturn(0L);
        when(controlRepository.countByTenantIdAndStatus(1L, ControlStatus.PARTIAL)).thenReturn(0L);
        when(controlRepository.countByTenantIdAndStatus(1L, ControlStatus.NOT_ASSESSED)).thenReturn(0L);
        when(controlRepository.findByTenantId(1L, PageRequest.of(0, 1)))
                .thenReturn(new PageImpl<>(List.of(control)));

        List<ComplianceControl> result = complianceService.getControlsByTenant(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTenantId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should alert on non-compliance")
    void alertOnNonCompliance_shouldReturnAlertMap() {
        ComplianceControl nonCompliant = ComplianceControl.builder()
                .controlId("GDPR-003")
                .description("Missing data retention policy")
                .standardId(1L)
                .status(ControlStatus.NON_COMPLIANT)
                .build();

        when(controlRepository.findNonCompliantControls(1L)).thenReturn(List.of(nonCompliant));

        Map<String, Object> alert = complianceService.alertOnNonCompliance(1L);

        assertThat(alert).containsKey("tenantId");
        assertThat(alert).containsKey("alertCount");
        assertThat(alert).containsKey("severity");
        assertThat(alert.get("alertCount")).isEqualTo(1);
        assertThat(alert.get("severity")).isEqualTo("MEDIUM");
    }

    @Test
    @DisplayName("Should return HIGH severity when many non-compliant controls")
    void alertOnNonCompliance_shouldReturnHighSeverityForManyControls() {
        List<ComplianceControl> manyNonCompliant = new java.util.ArrayList<>();
        for (int i = 0; i < 15; i++) {
            manyNonCompliant.add(ComplianceControl.builder()
                    .controlId("GDPR-" + i)
                    .description("Issue " + i)
                    .standardId(1L)
                    .status(ControlStatus.NON_COMPLIANT)
                    .build());
        }

        when(controlRepository.findNonCompliantControls(1L)).thenReturn(manyNonCompliant);

        Map<String, Object> alert = complianceService.alertOnNonCompliance(1L);

        assertThat(alert.get("severity")).isEqualTo("HIGH");
    }

    @Test
    @DisplayName("Should return compliance dashboard")
    void getComplianceDashboard_shouldReturnDashboardMap() {
        ComplianceAssessment assessment = createSampleAssessment();

        when(assessmentRepository.countByTenantIdAndStatus(1L, AssessmentStatus.COMPLETED)).thenReturn(1L);
        when(assessmentRepository.countByTenantIdAndStatus(1L, AssessmentStatus.IN_PROGRESS)).thenReturn(0L);
        when(assessmentRepository.getAverageScoreByTenantId(1L)).thenReturn(85.0);
        when(controlRepository.countByTenantIdAndStatus(1L, ControlStatus.COMPLIANT)).thenReturn(0L);
        when(controlRepository.countByTenantIdAndStatus(1L, ControlStatus.NON_COMPLIANT)).thenReturn(0L);
        when(controlRepository.countByTenantIdAndStatus(1L, ControlStatus.PARTIAL)).thenReturn(0L);
        when(controlRepository.countByTenantIdAndStatus(1L, ControlStatus.NOT_ASSESSED)).thenReturn(0L);

        Map<String, Object> dashboard = complianceService.getComplianceDashboard(1L);

        assertThat(dashboard).containsKey("totalAssessments");
        assertThat(dashboard).containsKey("completedAssessments");
        assertThat(dashboard).containsKey("averageScore");
        assertThat(dashboard.get("totalAssessments")).isEqualTo(1L);
    }
}
