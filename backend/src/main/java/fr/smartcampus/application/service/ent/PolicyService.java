package fr.smartcampus.application.service.ent;

import fr.smartcampus.domain.entity.ent.Policy;
import fr.smartcampus.infrastructure.persistence.repository.ent.PolicyRepository;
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
public class PolicyService {

    private final PolicyRepository policyRepository;

    public Policy createPolicy(Long organizationId, String policyType, String name,
                                String description, Map<String, Object> rules, int priority) {
        Policy policy = Policy.builder()
                .organizationId(organizationId)
                .policyType(policyType)
                .name(name)
                .description(description)
                .rules(rules)
                .priority(priority)
                .build();

        return policyRepository.save(policy);
    }

    @Transactional(readOnly = true)
    public Policy getPolicy(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", id));
    }

    @Transactional(readOnly = true)
    public List<Policy> getPoliciesByType(String policyType) {
        return policyRepository.findByPolicyType(policyType);
    }

    @Transactional(readOnly = true)
    public List<Policy> getActivePolicies(Long organizationId) {
        return policyRepository.findActivePolicies(organizationId);
    }

    @Transactional(readOnly = true)
    public Policy getEffectivePolicy(Long organizationId, String policyType) {
        // Get tenant-specific policy first, fallback to global
        return policyRepository.findByOrganizationIdAndPolicyType(organizationId, policyType)
                .orElseGet(() -> policyRepository.findGlobalPolicies().stream()
                        .filter(p -> p.getPolicyType().equals(policyType))
                        .findFirst()
                        .orElse(null));
    }

    public Policy updatePolicy(Long policyId, Map<String, Object> updates) {
        Policy policy = getPolicy(policyId);

        if (updates.containsKey("rules")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> rules = (Map<String, Object>) updates.get("rules");
            policy.setRules(rules);
        }
        if (updates.containsKey("isEnabled")) {
            policy.setEnabled((Boolean) updates.get("isEnabled"));
        }
        if (updates.containsKey("priority")) {
            policy.setPriority((Integer) updates.get("priority"));
        }

        return policyRepository.save(policy);
    }

    public void deletePolicy(Long policyId) {
        Policy policy = getPolicy(policyId);
        policyRepository.delete(policy);
        log.info("Policy {} deleted", policyId);
    }

    @Transactional(readOnly = true)
    public boolean checkPasswordPolicy(Long organizationId, String password) {
        Policy policy = getEffectivePolicy(organizationId, Policy.TYPE_PASSWORD);
        if (policy == null) return true;

        int minLength = policy.getIntRule("min_length", 8);
        boolean requireUppercase = policy.getBooleanRule("require_uppercase", true);
        boolean requireLowercase = policy.getBooleanRule("require_lowercase", true);
        boolean requireDigit = policy.getBooleanRule("require_digit", true);
        boolean requireSpecial = policy.getBooleanRule("require_special", true);

        if (password.length() < minLength) return false;
        if (requireUppercase && !password.matches(".*[A-Z].*")) return false;
        if (requireLowercase && !password.matches(".*[a-z].*")) return false;
        if (requireDigit && !password.matches(".*\\d.*")) return false;
        if (requireSpecial && !password.matches(".*[!@#$%^&*()].*")) return false;

        return true;
    }

    @Transactional(readOnly = true)
    public boolean checkUploadPolicy(Long organizationId, String fileName, long fileSize) {
        Policy policy = getEffectivePolicy(organizationId, Policy.TYPE_UPLOAD);
        if (policy == null) return true;

        int maxFileSizeMb = policy.getIntRule("max_file_size_mb", 50);
        if (fileSize > maxFileSizeMb * 1024 * 1024) return false;

        @SuppressWarnings("unchecked")
        List<String> allowedTypes = (List<String>) policy.getRule("allowed_types");
        if (allowedTypes != null && !allowedTypes.isEmpty()) {
            String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
            return allowedTypes.contains(extension);
        }

        return true;
    }
}
