package fr.smartcampus.application.service.cs;

import fr.smartcampus.domain.entity.cs.CustomerOnboarding;
import fr.smartcampus.infrastructure.persistence.repository.cs.CustomerOnboardingRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OnboardingService {

    private final CustomerOnboardingRepository onboardingRepository;

    public CustomerOnboarding createOnboarding(Long organizationId) {
        CustomerOnboarding onboarding = CustomerOnboarding.builder()
                .organizationId(organizationId)
                .status(CustomerOnboarding.STATUS_REGISTERED)
                .currentStep(0)
                .totalSteps(8)
                .checklist(Map.of(
                        "account_setup", false,
                        "institution_profile", false,
                        "academic_config", false,
                        "user_import", false,
                        "integration_setup", false,
                        "training", false,
                        "data_validation", false,
                        "go_live", false
                ))
                .build();

        CustomerOnboarding saved = onboardingRepository.save(onboarding);
        log.info("Onboarding created for organization {}", organizationId);
        return saved;
    }

    @Transactional(readOnly = true)
    public CustomerOnboarding getOnboarding(Long organizationId) {
        return onboardingRepository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Onboarding", "organizationId", organizationId));
    }

    @Transactional(readOnly = true)
    public List<CustomerOnboarding> getIncompleteOnboardings() {
        return onboardingRepository.findIncompleteByStatus(CustomerOnboarding.STATUS_CONFIGURING);
    }

    @Transactional(readOnly = true)
    public List<CustomerOnboarding> getAllOnboardings() {
        return onboardingRepository.findAll();
    }

    public CustomerOnboarding updateStep(Long organizationId, String stepName, boolean completed) {
        CustomerOnboarding onboarding = getOnboarding(organizationId);

        @SuppressWarnings("unchecked")
        Map<String, Object> checklist = onboarding.getChecklist();
        checklist.put(stepName, completed);

        if (completed) {
            onboarding.advanceStep();
        }

        // Update status based on progress
        if (onboarding.getProgressPercent() >= 100) {
            onboarding.setStatus(CustomerOnboarding.STATUS_COMPLETED);
        } else if (onboarding.getCurrentStep() > 0) {
            onboarding.setStatus(CustomerOnboarding.STATUS_CONFIGURING);
        }

        return onboardingRepository.save(onboarding);
    }

    public CustomerOnboarding updateProfile(Long organizationId, Map<String, Object> profile) {
        CustomerOnboarding onboarding = getOnboarding(organizationId);
        onboarding.setInstitutionProfile(profile);
        return onboardingRepository.save(onboarding);
    }

    public CustomerOnboarding updateAcademicConfig(Long organizationId, Map<String, Object> config) {
        CustomerOnboarding onboarding = getOnboarding(organizationId);
        onboarding.setAcademicConfig(config);
        return onboardingRepository.save(onboarding);
    }

    public CustomerOnboarding assignOnboarding(Long organizationId, Long userId) {
        CustomerOnboarding onboarding = getOnboarding(organizationId);
        onboarding.setAssignedTo(userId);
        return onboardingRepository.save(onboarding);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getOnboardingStats() {
        long registered = onboardingRepository.countByStatus(CustomerOnboarding.STATUS_REGISTERED);
        long configuring = onboardingRepository.countByStatus(CustomerOnboarding.STATUS_CONFIGURING);
        long completed = onboardingRepository.countByStatus(CustomerOnboarding.STATUS_COMPLETED);
        Double avgProgress = onboardingRepository.getAverageProgress();

        return Map.of(
                "registered", registered,
                "configuring", configuring,
                "completed", completed,
                "averageProgress", avgProgress != null ? avgProgress : 0.0
        );
    }
}
