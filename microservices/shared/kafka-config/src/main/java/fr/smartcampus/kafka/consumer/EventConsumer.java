package fr.smartcampus.kafka.consumer;

import fr.smartcampus.kafka.event.BaseEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EventConsumer {

    @KafkaListener(topics = "student-events", groupId = "smartcampus-student")
    public void handleStudentEvent(ConsumerRecord<String, BaseEvent> record,
                                   Acknowledgment acknowledgment) {
        try {
            BaseEvent event = record.value();
            log.info("Received student event: {} at partition {} offset {}",
                    event.getEventType(), record.partition(), record.offset());

            // Process event based on type
            switch (event.getEventType()) {
                case "student.enrolled" -> processStudentEnrolled(event);
                case "student.updated" -> processStudentUpdated(event);
                case "student.deleted" -> processStudentDeleted(event);
                default -> log.warn("Unknown student event type: {}", event.getEventType());
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing student event: {}", e.getMessage(), e);
            // Don't acknowledge - will be retried
        }
    }

    @KafkaListener(topics = "grade-events", groupId = "smartcampus-grade")
    public void handleGradeEvent(ConsumerRecord<String, BaseEvent> record,
                                 Acknowledgment acknowledgment) {
        try {
            BaseEvent event = record.value();
            log.info("Received grade event: {} at partition {} offset {}",
                    event.getEventType(), record.partition(), record.offset());

            switch (event.getEventType()) {
                case "grade.published" -> processGradePublished(event);
                case "grade.updated" -> processGradeUpdated(event);
                default -> log.warn("Unknown grade event type: {}", event.getEventType());
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing grade event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "exam-events", groupId = "smartcampus-exam")
    public void handleExamEvent(ConsumerRecord<String, BaseEvent> record,
                                Acknowledgment acknowledgment) {
        try {
            BaseEvent event = record.value();
            log.info("Received exam event: {} at partition {} offset {}",
                    event.getEventType(), record.partition(), record.offset());

            switch (event.getEventType()) {
                case "exam.scheduled" -> processExamScheduled(event);
                case "exam.cancelled" -> processExamCancelled(event);
                default -> log.warn("Unknown exam event type: {}", event.getEventType());
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing exam event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "user-events", groupId = "smartcampus-user")
    public void handleUserEvent(ConsumerRecord<String, BaseEvent> record,
                                Acknowledgment acknowledgment) {
        try {
            BaseEvent event = record.value();
            log.info("Received user event: {} at partition {} offset {}",
                    event.getEventType(), record.partition(), record.offset());

            switch (event.getEventType()) {
                case "user.registered" -> processUserRegistered(event);
                case "user.updated" -> processUserUpdated(event);
                default -> log.warn("Unknown user event type: {}", event.getEventType());
            }

            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing user event: {}", e.getMessage(), e);
        }
    }

    // Event processing methods
    private void processStudentEnrolled(BaseEvent event) {
        log.info("Processing student enrolled event: {}", event.getEventId());
        // TODO: Send notification, update analytics, create timetable
    }

    private void processStudentUpdated(BaseEvent event) {
        log.info("Processing student updated event: {}", event.getEventId());
    }

    private void processStudentDeleted(BaseEvent event) {
        log.info("Processing student deleted event: {}", event.getEventId());
    }

    private void processGradePublished(BaseEvent event) {
        log.info("Processing grade published event: {}", event.getEventId());
        // TODO: Send notification to student, update analytics
    }

    private void processGradeUpdated(BaseEvent event) {
        log.info("Processing grade updated event: {}", event.getEventId());
    }

    private void processExamScheduled(BaseEvent event) {
        log.info("Processing exam scheduled event: {}", event.getEventId());
        // TODO: Send notification to students and teachers
    }

    private void processExamCancelled(BaseEvent event) {
        log.info("Processing exam cancelled event: {}", event.getEventId());
    }

    private void processUserRegistered(BaseEvent event) {
        log.info("Processing user registered event: {}", event.getEventId());
        // TODO: Send welcome notification, create analytics entry
    }

    private void processUserUpdated(BaseEvent event) {
        log.info("Processing user updated event: {}", event.getEventId());
    }
}
