package fr.smartcampus.application.service.cs;

import fr.smartcampus.domain.entity.cs.CustomerHealthScore;
import fr.smartcampus.infrastructure.persistence.repository.cs.CustomerHealthScoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class HealthScoreService {

    private final CustomerHealthScoreRepository healthScoreRepository;

    public CustomerHealthScore getOrCreateHealthScore(Long organizationId) {
        return healthScoreRepository.findByOrganizationId(organizationId)
                .orElseGet(() -> {
                    CustomerHealthScore score = CustomerHealthScore.builder()
                            .organizationId(organizationId)
                            .healthScore(50)
                            .riskLevel(CustomerHealthScore.RISK_MEDIUM)
                            .build();
                    return healthScoreRepository.save(score);
                });
    }

    @Transactional(readOnly = true)
    public CustomerHealthScore getHealthScore(Long organizationId) {
        return getOrCreateHealthScore(organizationId);
    }

    public CustomerHealthScore calculateHealthScore(Long organizationId, Map<String, Object> signals) {
        CustomerHealthScore score = getOrCreateHealthScore(organizationId);

        // Extract signals
        int technicalScore = calculateTechnicalScore(signals);
        int productScore = calculateProductScore(signals);
        int businessScore = calculateBusinessScore(signals);

        score.setTechnicalScore(technicalScore);
        score.setProductScore(productScore);
        score.setBusinessScore(businessScore);
        score.setSignals(signals);

        // Calculate overall score
        score.calculateHealthScore();

        // Generate recommendations
        score.setRecommendations(generateRecommendations(score));

        return healthScoreRepository.save(score);
    }

    private int calculateTechnicalScore(Map<String, Object> signals) {
        int score = 50;

        // API usage
        if (signals.containsKey("apiUsage")) {
            Long apiUsage = (Long) signals.get("apiUsage");
            if (apiUsage > 10000) score += 20;
            else if (apiUsage > 1000) score += 10;
            else if (apiUsage < 100) score -= 10;
        }

        // Error rate
        if (signals.containsKey("errorRate")) {
            Double errorRate = (Double) signals.get("errorRate");
            if (errorRate < 1.0) score += 15;
            else if (errorRate < 5.0) score += 5;
            else if (errorRate > 10.0) score -= 20;
        }

        return Math.max(0, Math.min(100, score));
    }

    private int calculateProductScore(Map<String, Object> signals) {
        int score = 50;

        // Active users
        if (signals.containsKey("activeUsers")) {
            Long activeUsers = (Long) signals.get("activeUsers");
            if (activeUsers > 100) score += 25;
            else if (activeUsers > 50) score += 15;
            else if (activeUsers < 10) score -= 15;
        }

        // Feature adoption
        if (signals.containsKey("featureAdoption")) {
            Double adoption = (Double) signals.get("featureAdoption");
            if (adoption > 0.7) score += 20;
            else if (adoption > 0.4) score += 10;
            else if (adoption < 0.2) score -= 10;
        }

        // AI usage
        if (signals.containsKey("aiUsage")) {
            Long aiUsage = (Long) signals.get("aiUsage");
            if (aiUsage > 100) score += 15;
            else if (aiUsage > 10) score += 5;
        }

        return Math.max(0, Math.min(100, score));
    }

    private int calculateBusinessScore(Map<String, Object> signals) {
        int score = 50;

        // Payment status
        if (signals.containsKey("paymentStatus")) {
            String status = (String) signals.get("paymentStatus");
            if ("active".equals(status)) score += 20;
            else if ("past_due".equals(status)) score -= 20;
            else if ("canceled".equals(status)) score -= 40;
        }

        // Subscription tier
        if (signals.containsKey("subscriptionTier")) {
            String tier = (String) signals.get("subscriptionTier");
            if ("enterprise".equals(tier)) score += 15;
            else if ("professional".equals(tier)) score += 10;
        }

        return Math.max(0, Math.min(100, score));
    }

    private List<Map<String, String>> generateRecommendations(CustomerHealthScore score) {
        java.util.List<Map<String, String>> recommendations = new java.util.ArrayList<>();

        if (score.getHealthScore() < 50) {
            recommendations.add(Map.of(
                    "type", "critical",
                    "message", "Schedule immediate outreach to this customer"
            ));
        }

        if (score.getTechnicalScore() < 40) {
            recommendations.add(Map.of(
                    "type", "technical",
                    "message", "Technical issues detected - offer support consultation"
            ));
        }

        if (score.getProductScore() < 40) {
            recommendations.add(Map.of(
                    "type", "adoption",
                    "message", "Low product adoption - schedule training session"
            ));
        }

        if (score.getBusinessScore() < 40) {
            recommendations.add(Map.of(
                    "type", "business",
                    "message", "Business risk detected - contact account manager"
            ));
        }

        return recommendations;
    }

    @Transactional(readOnly = true)
    public List<CustomerHealthScore> getAtRiskCustomers() {
        return healthScoreRepository.findBelowThreshold(50);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getHealthStats() {
        Double avgScore = healthScoreRepository.getAverageHealthScore();
        long lowRisk = healthScoreRepository.countByRiskLevel(CustomerHealthScore.RISK_LOW);
        long mediumRisk = healthScoreRepository.countByRiskLevel(CustomerHealthScore.RISK_MEDIUM);
        long highRisk = healthScoreRepository.countByRiskLevel(CustomerHealthScore.RISK_HIGH);
        long criticalRisk = healthScoreRepository.countByRiskLevel(CustomerHealthScore.RISK_CRITICAL);

        return Map.of(
                "averageScore", avgScore != null ? avgScore : 0.0,
                "lowRisk", lowRisk,
                "mediumRisk", mediumRisk,
                "highRisk", highRisk,
                "criticalRisk", criticalRisk
        );
    }

    @Scheduled(fixedRate = 86400000) // Daily
    public void recalculateAllScores() {
        List<CustomerHealthScore> scores = healthScoreRepository.findAll();
        for (CustomerHealthScore score : scores) {
            try {
                calculateHealthScore(score.getOrganizationId(), score.getSignals());
            } catch (Exception e) {
                log.error("Failed to recalculate health score for org {}: {}",
                        score.getOrganizationId(), e.getMessage());
            }
        }
        log.info("Recalculated health scores for {} organizations", scores.size());
    }
}
