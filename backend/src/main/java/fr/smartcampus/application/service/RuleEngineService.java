package fr.smartcampus.application.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.BusinessRule;
import fr.smartcampus.infrastructure.persistence.repository.BusinessRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RuleEngineService {

    private final BusinessRuleRepository businessRuleRepository;
    private final ObjectMapper objectMapper;

    public List<BusinessRule> evaluateRules(Map<String, Object> context) {
        List<BusinessRule> activeRules = businessRuleRepository.findByEnabledTrueOrderByPriorityDesc();
        List<BusinessRule> matchedRules = new ArrayList<>();

        for (BusinessRule rule : activeRules) {
            if (matchesConditions(rule, context)) {
                matchedRules.add(rule);
            }
        }

        return matchedRules;
    }

    @Transactional
    public List<Map<String, Object>> executeActions(List<BusinessRule> rules, Map<String, Object> context) {
        List<Map<String, Object>> results = new ArrayList<>();

        for (BusinessRule rule : rules) {
            try {
                Map<String, Object> result = executeRuleActions(rule, context);
                result.put("ruleId", rule.getId());
                result.put("ruleName", rule.getName());
                result.put("success", true);
                results.add(result);
            } catch (Exception e) {
                log.error("Failed to execute rule {}: {}", rule.getName(), e.getMessage());
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("ruleId", rule.getId());
                errorResult.put("ruleName", rule.getName());
                errorResult.put("success", false);
                errorResult.put("error", e.getMessage());
                results.add(errorResult);
            }
        }

        return results;
    }

    private boolean matchesConditions(BusinessRule rule, Map<String, Object> context) {
        try {
            Map<String, Object> conditions = objectMapper.readValue(
                    rule.getConditions(), new TypeReference<>() {});
            return evaluateConditionGroup(conditions, context);
        } catch (Exception e) {
            log.warn("Failed to parse conditions for rule {}: {}", rule.getName(), e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private boolean evaluateConditionGroup(Map<String, Object> conditions, Map<String, Object> context) {
        if (conditions.containsKey("operator")) {
            String operator = (String) conditions.get("operator");
            List<Map<String, Object>> subConditions = (List<Map<String, Object>>) conditions.get("conditions");

            if (subConditions == null || subConditions.isEmpty()) {
                return "AND".equals(operator);
            }

            if ("AND".equals(operator)) {
                return subConditions.stream().allMatch(c -> evaluateConditionGroup(c, context));
            } else if ("OR".equals(operator)) {
                return subConditions.stream().anyMatch(c -> evaluateConditionGroup(c, context));
            }
            return false;
        }

        String field = (String) conditions.get("field");
        String operation = (String) conditions.get("operation");
        Object expected = conditions.get("value");
        Object actual = context.get(field);

        if (actual == null) return false;

        return switch (operation) {
            case "equals" -> actual.toString().equals(expected.toString());
            case "not_equals" -> !actual.toString().equals(expected.toString());
            case "greater_than" -> Double.parseDouble(actual.toString()) > Double.parseDouble(expected.toString());
            case "less_than" -> Double.parseDouble(actual.toString()) < Double.parseDouble(expected.toString());
            case "contains" -> actual.toString().contains(expected.toString());
            case "starts_with" -> actual.toString().startsWith(expected.toString());
            case "ends_with" -> actual.toString().endsWith(expected.toString());
            default -> false;
        };
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> executeRuleActions(BusinessRule rule, Map<String, Object> context) throws Exception {
        Map<String, Object> actions = objectMapper.readValue(
                rule.getActions(), new TypeReference<>() {});
        Map<String, Object> result = new HashMap<>();

        String type = (String) actions.get("type");
        if (type != null) {
            result.put("actionType", type);
            result.put("executedAt", new Date().toString());
        }

        return result;
    }
}
