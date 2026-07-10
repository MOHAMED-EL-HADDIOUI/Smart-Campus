package fr.smartcampus.infrastructure.streaming;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@Slf4j
public class StreamingService {

    private final Map<String, List<Map<String, Object>>> topicBuffers = new ConcurrentHashMap<>();
    private final Map<String, Long> consumerOffsets = new ConcurrentHashMap<>();
    private final List<Map<String, Object>> processedEvents = new CopyOnWriteArrayList<>();

    public Map<String, Object> produceEvent(String topic, String eventType, Map<String, Object> payload) {
        Map<String, Object> event = new HashMap<>();
        event.put("topic", topic);
        event.put("eventType", eventType);
        event.put("payload", payload);
        event.put("timestamp", LocalDateTime.now().toString());
        event.put("partition", Math.abs(topic.hashCode()) % 4);
        event.put("offset", System.nanoTime());

        topicBuffers.computeIfAbsent(topic, k -> new CopyOnWriteArrayList<>()).add(event);
        log.info("Produced event to topic '{}': type={}, partition={}", topic, eventType, event.get("partition"));

        return Map.of(
                "status", "SENT",
                "topic", topic,
                "partition", event.get("partition"),
                "offset", event.get("offset")
        );
    }

    public List<Map<String, Object>> consumeEvents(String topic, int maxEvents) {
        List<Map<String, Object>> events = topicBuffers.getOrDefault(topic, new CopyOnWriteArrayList<>());
        long offset = consumerOffsets.getOrDefault(topic, 0L);
        long end = Math.min(offset + maxEvents, events.size());

        if (offset >= events.size()) {
            return List.of();
        }

        List<Map<String, Object>> consumed = events.subList((int) offset, (int) end);
        consumerOffsets.put(topic, (long) end);
        log.info("Consumed {} events from topic '{}' starting at offset {}", consumed.size(), topic, offset);
        return consumed;
    }

    public Map<String, Object> getTopicStats(String topic) {
        List<Map<String, Object>> events = topicBuffers.getOrDefault(topic, new CopyOnWriteArrayList<>());
        long consumed = consumerOffsets.getOrDefault(topic, 0L);

        Map<String, Object> stats = new HashMap<>();
        stats.put("topic", topic);
        stats.put("totalEvents", events.size());
        stats.put("consumedEvents", consumed);
        stats.put("pendingEvents", events.size() - consumed);
        stats.put("partitions", 4);
        return stats;
    }

    public Map<String, Object> processEvent(String eventType, Map<String, Object> eventData) {
        Map<String, Object> result = new HashMap<>();
        result.put("eventType", eventType);
        result.put("processedAt", LocalDateTime.now());
        result.put("status", "PROCESSED");

        switch (eventType) {
            case "STUDENT_ENROLLED" -> result.put("action", "Updated enrollment counters");
            case "GRADE_POSTED" -> result.put("action", "Recalculated student averages");
            case "ATTENDANCE_RECORDED" -> result.put("action", "Updated attendance statistics");
            case "EXAM_SCHEDULED" -> result.put("action", "Notified affected students");
            default -> result.put("action", "No specific action for event type: " + eventType);
        }

        processedEvents.add(result);
        return result;
    }

    public List<Map<String, Object>> aggregateStream(String topic, String aggregationType, int windowMinutes) {
        List<Map<String, Object>> events = topicBuffers.getOrDefault(topic, new CopyOnWriteArrayList<>());
        List<Map<String, Object>> aggregated = new ArrayList<>();

        Map<String, Long> countsByType = new HashMap<>();
        for (Map<String, Object> event : events) {
            String type = (String) event.getOrDefault("eventType", "UNKNOWN");
            countsByType.merge(type, 1L, Long::sum);
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("topic", topic);
        summary.put("aggregationType", aggregationType);
        summary.put("windowMinutes", windowMinutes);
        summary.put("totalEvents", events.size());
        summary.put("eventsByType", countsByType);
        summary.put("aggregatedAt", LocalDateTime.now().toString());
        aggregated.add(summary);

        return aggregated;
    }

    public Map<String, Object> getAllTopicsStats() {
        Map<String, Object> stats = new HashMap<>();
        topicBuffers.forEach((topic, events) -> {
            long consumed = consumerOffsets.getOrDefault(topic, 0L);
            stats.put(topic, Map.of(
                    "totalEvents", events.size(),
                    "consumedEvents", consumed,
                    "pendingEvents", events.size() - consumed
            ));
        });
        return stats;
    }

    public List<Map<String, Object>> getProcessedEvents() {
        return new ArrayList<>(processedEvents);
    }

    public void resetTopic(String topic) {
        topicBuffers.remove(topic);
        consumerOffsets.remove(topic);
        log.info("Reset topic '{}'", topic);
    }
}
