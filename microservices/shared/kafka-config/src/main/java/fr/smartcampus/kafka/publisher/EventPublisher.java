package fr.smartcampus.kafka.publisher;

import fr.smartcampus.kafka.event.BaseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public <T extends BaseEvent> CompletableFuture<SendResult<String, Object>> publish(T event) {
        String topic = resolveTopic(event.getEventType());
        String key = event.getEventId();

        log.info("Publishing event: {} to topic: {}", event.getEventType(), topic);

        return kafkaTemplate.send(topic, key, event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish event {} to topic {}: {}",
                                event.getEventType(), topic, ex.getMessage());
                    } else {
                        log.debug("Event {} published to topic {} at partition {} offset {}",
                                event.getEventType(), topic,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }

    private String resolveTopic(String eventType) {
        return switch (eventType) {
            case "student.enrolled", "student.updated", "student.deleted" -> "student-events";
            case "grade.published", "grade.updated" -> "grade-events";
            case "exam.scheduled", "exam.cancelled" -> "exam-events";
            case "attendance.recorded" -> "attendance-events";
            case "user.registered", "user.updated" -> "user-events";
            case "notification.sent" -> "notification-events";
            case "ai.workflow.completed" -> "ai-events";
            default -> "default-events";
        };
    }
}
