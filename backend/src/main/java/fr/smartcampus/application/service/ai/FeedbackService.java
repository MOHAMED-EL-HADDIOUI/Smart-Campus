package fr.smartcampus.application.service.ai;

import fr.smartcampus.domain.entity.ai.AiFeedback;
import fr.smartcampus.infrastructure.persistence.repository.ai.AiFeedbackRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FeedbackService {

    private final AiFeedbackRepository feedbackRepository;

    public AiFeedback submitFeedback(Long messageId, Long organizationId, Long userId,
                                      Integer rating, String comment, Integer citationRating,
                                      boolean isHallucination) {
        // Check if feedback already exists
        Optional<AiFeedback> existing = feedbackRepository.findByMessageIdAndUserId(messageId, userId);
        if (existing.isPresent()) {
            throw new BadRequestException("Feedback already submitted for this message");
        }

        AiFeedback feedback = AiFeedback.builder()
                .messageId(messageId)
                .organizationId(organizationId)
                .userId(userId)
                .rating(rating)
                .comment(comment)
                .citationRating(citationRating)
                .isHallucination(isHallucination)
                .build();

        AiFeedback saved = feedbackRepository.save(feedback);
        log.info("Feedback submitted: message={}, rating={}", messageId, rating);
        return saved;
    }

    public AiFeedback updateFeedback(Long feedbackId, Integer rating, String comment) {
        AiFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new BadRequestException("Feedback not found"));

        if (rating != null) {
            feedback.setRating(rating);
        }
        if (comment != null) {
            feedback.setComment(comment);
        }

        return feedbackRepository.save(feedback);
    }

    @Transactional(readOnly = true)
    public List<AiFeedback> getMessageFeedback(Long messageId) {
        return feedbackRepository.findByMessageId(messageId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getFeedbackStats(Long organizationId) {
        Double averageRating = feedbackRepository.getAverageRating(organizationId);
        long totalFeedback = feedbackRepository.countByOrganizationId(organizationId);
        long hallucinations = feedbackRepository.countHallucinations(organizationId);

        return Map.of(
                "averageRating", averageRating != null ? averageRating : 0.0,
                "totalFeedback", totalFeedback,
                "hallucinations", hallucinations,
                "hallucinationRate", totalFeedback > 0 ? (double) hallucinations / totalFeedback : 0.0
        );
    }

    @Transactional(readOnly = true)
    public List<AiFeedback> getPositiveFeedback(Long organizationId) {
        return feedbackRepository.findPositiveByOrganization(organizationId);
    }

    @Transactional(readOnly = true)
    public List<AiFeedback> getNegativeFeedback(Long organizationId) {
        return feedbackRepository.findNegativeByOrganization(organizationId);
    }
}
