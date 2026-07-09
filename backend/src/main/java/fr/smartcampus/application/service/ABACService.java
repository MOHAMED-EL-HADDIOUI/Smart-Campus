package fr.smartcampus.application.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.AccessPolicy;
import fr.smartcampus.infrastructure.persistence.repository.AccessPolicyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ABACService {

    private final AccessPolicyRepository accessPolicyRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public boolean checkAccess(Map<String, Object> subject, Map<String, Object> resource,
                               Map<String, Object> action, Map<String, Object> environment) {
        List<AccessPolicy> policies = accessPolicyRepository.findAllActivePolicies();

        for (AccessPolicy policy : policies) {
            if (evaluatePolicy(subject, resource, action, environment, policy)) {
                log.debug("Access {} by policy: {}", policy.getEffect(), policy.getName());
                return policy.getEffect() == AccessPolicy.Effect.ALLOW;
            }
        }

        // Default deny if no policy matches
        log.debug("No matching policy found, default deny");
        return false;
    }

    @Transactional(readOnly = true)
    public boolean evaluatePolicy(Map<String, Object> subject, Map<String, Object> resource,
                                  Map<String, Object> action, Map<String, Object> environment,
                                  AccessPolicy policy) {
        try {
            JsonNode conditions = objectMapper.readTree(policy.getConditions());

            boolean subjectMatch = evaluateSubject(conditions.get("subject"), subject);
            boolean resourceMatch = evaluateResource(conditions.get("resource"), resource);
            boolean actionMatch = evaluateAction(conditions.get("action"), action);
            boolean environmentMatch = evaluateEnvironment(conditions.get("environment"), environment);

            return subjectMatch && resourceMatch && actionMatch && environmentMatch;
        } catch (Exception e) {
            log.error("Failed to evaluate policy: {}", policy.getName(), e);
            return false;
        }
    }

    private boolean evaluateSubject(JsonNode conditions, Map<String, Object> subject) {
        if (conditions == null || conditions.isNull()) return true;

        if (conditions.has("roles")) {
            String requiredRole = conditions.get("roles").asText();
            String userRole = (String) subject.get("role");
            if (userRole == null || !userRole.equals(requiredRole)) {
                return false;
            }
        }

        if (conditions.has("groups")) {
            String requiredGroup = conditions.get("groups").asText();
            @SuppressWarnings("unchecked")
            List<String> userGroups = (List<String>) subject.get("groups");
            if (userGroups == null || !userGroups.contains(requiredGroup)) {
                return false;
            }
        }

        if (conditions.has("department")) {
            String requiredDept = conditions.get("department").asText();
            String userDept = (String) subject.get("department");
            if (userDept == null || !userDept.equals(requiredDept)) {
                return false;
            }
        }

        return true;
    }

    private boolean evaluateResource(JsonNode conditions, Map<String, Object> resource) {
        if (conditions == null || conditions.isNull()) return true;

        if (conditions.has("type")) {
            String requiredType = conditions.get("type").asText();
            String resourceType = (String) resource.get("type");
            if (resourceType == null || !resourceType.equals(requiredType)) {
                return false;
            }
        }

        if (conditions.has("owner")) {
            boolean isOwner = conditions.get("owner").asBoolean();
            Boolean resourceOwner = (Boolean) resource.get("isOwner");
            if (isOwner && (resourceOwner == null || !resourceOwner)) {
                return false;
            }
        }

        return true;
    }

    private boolean evaluateAction(JsonNode conditions, Map<String, Object> action) {
        if (conditions == null || conditions.isNull()) return true;

        if (conditions.has("method")) {
            String requiredMethod = conditions.get("method").asText();
            String actionMethod = (String) action.get("method");
            if (actionMethod == null || !actionMethod.equals(requiredMethod)) {
                return false;
            }
        }

        if (conditions.has("resource")) {
            String requiredResource = conditions.get("resource").asText();
            String actionResource = (String) action.get("resource");
            if (actionResource == null || !actionResource.equals(requiredResource)) {
                return false;
            }
        }

        return true;
    }

    private boolean evaluateEnvironment(JsonNode conditions, Map<String, Object> environment) {
        if (conditions == null || conditions.isNull()) return true;

        if (conditions.has("timeOfDay")) {
            String timeRange = conditions.get("timeOfDay").asText();
            String currentTime = (String) environment.get("timeOfDay");
            if (!isWithinTimeRange(currentTime, timeRange)) {
                return false;
            }
        }

        if (conditions.has("ipRange")) {
            String requiredIpRange = conditions.get("ipRange").asText();
            String clientIp = (String) environment.get("ipAddress");
            if (!isIpInRange(clientIp, requiredIpRange)) {
                return false;
            }
        }

        return true;
    }

    private boolean isWithinTimeRange(String currentTime, String timeRange) {
        // Simple implementation - can be extended
        if (currentTime == null || timeRange == null) return true;
        return currentTime.compareTo(timeRange.split("-")[0]) >= 0
                && currentTime.compareTo(timeRange.split("-")[1]) <= 0;
    }

    private boolean isIpInRange(String ip, String range) {
        // Simple implementation - can be extended with CIDR support
        if (ip == null || range == null) return true;
        return ip.startsWith(range.split("/")[0].substring(0, range.lastIndexOf('.')));
    }
}
