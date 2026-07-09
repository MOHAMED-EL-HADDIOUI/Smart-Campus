package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ServiceLevelObjective;
import fr.smartcampus.infrastructure.persistence.repository.ServiceLevelObjectiveRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class ErrorBudgetService {

    private final ServiceLevelObjectiveRepository sloRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> calculateErrorBudget(Long sloId) {
        ServiceLevelObjective slo = sloRepository.findById(sloId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceLevelObjective", sloId));

        double consumedPercentage = 100.0 - slo.getErrorBudget();
        double remainingBudget = slo.getErrorBudget();
        double burnRate = consumedPercentage / 100.0;

        Map<String, Object> result = new HashMap<>();
        result.put("sloId", slo.getId());
        result.put("sloName", slo.getName());
        result.put("target", slo.getTarget());
        result.put("errorBudget", remainingBudget);
        result.put("consumedPercentage", consumedPercentage);
        result.put("burnRate", burnRate);
        result.put("window", slo.getWindow());
        result.put("status", remainingBudget > 0 ? "HEALTHY" : "EXHAUSTED");

        return result;
    }

    public ServiceLevelObjective trackBudgetConsumption(Long sloId, double errorRate) {
        ServiceLevelObjective slo = sloRepository.findById(sloId)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceLevelObjective", sloId));

        double consumedBudget = errorRate * 100.0;
        double remaining = slo.getErrorBudget() - consumedBudget;

        slo.setErrorBudget(Math.max(0.0, remaining));
        return sloRepository.save(slo);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> alertOnBudgetExhaustion(double threshold) {
        List<ServiceLevelObjective> exhausted = sloRepository.findBudgetExhausted(threshold);

        return exhausted.stream()
                .map(slo -> {
                    Map<String, Object> alert = new HashMap<>();
                    alert.put("sloId", slo.getId());
                    alert.put("sloName", slo.getName());
                    alert.put("errorBudget", slo.getErrorBudget());
                    alert.put("threshold", threshold);
                    alert.put("alertType", slo.getErrorBudget() == 0 ? "CRITICAL" : "WARNING");
                    return alert;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getBudgetOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("totalSLOs", sloRepository.countActive());
        overview.put("exhaustedSLOs", sloRepository.findBudgetExhausted(0.0).size());
        overview.put("warningSLOs", sloRepository.findBudgetExhausted(20.0).size());
        return overview;
    }
}
