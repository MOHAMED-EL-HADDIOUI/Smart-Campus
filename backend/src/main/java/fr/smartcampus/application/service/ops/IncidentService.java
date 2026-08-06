package fr.smartcampus.application.service.ops;

import fr.smartcampus.domain.entity.ops.Incident;
import fr.smartcampus.infrastructure.persistence.repository.ops.OpsIncidentRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service("opsIncidentService")
@RequiredArgsConstructor
@Slf4j
@Transactional
public class IncidentService {

    private final OpsIncidentRepository incidentRepository;
    private static final AtomicLong incidentCounter = new AtomicLong(1000);

    public Incident createIncident(String title, String description, String severity,
                                    String service, String source) {
        String incidentNumber = "INC-" + incidentCounter.incrementAndGet();

        Incident incident = Incident.builder()
                .incidentNumber(incidentNumber)
                .title(title)
                .description(description)
                .severity(severity)
                .status(Incident.STATUS_OPEN)
                .service(service)
                .source(source)
                .detectedAt(LocalDateTime.now())
                .build();

        Incident saved = incidentRepository.save(incident);
        log.warn("Incident created: {} - {} [{}]", incidentNumber, title, severity);
        return saved;
    }

    @Transactional(readOnly = true)
    public Incident getIncident(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", id));
    }

    @Transactional(readOnly = true)
    public Incident getIncidentByNumber(String incidentNumber) {
        return incidentRepository.findByIncidentNumber(incidentNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", "number", incidentNumber));
    }

    @Transactional(readOnly = true)
    public List<Incident> getActiveIncidents() {
        return incidentRepository.findActiveIncidents();
    }

    @Transactional(readOnly = true)
    public Page<Incident> getAllIncidents(Pageable pageable) {
        return incidentRepository.findByOrderByDetectedAtDesc(pageable);
    }

    public Incident acknowledge(Long incidentId, Long userId) {
        Incident incident = getIncident(incidentId);
        incident.acknowledge(userId);
        return incidentRepository.save(incident);
    }

    public Incident updateStatus(Long incidentId, String status) {
        Incident incident = getIncident(incidentId);
        incident.setStatus(status);
        return incidentRepository.save(incident);
    }

    public Incident mitigate(Long incidentId) {
        Incident incident = getIncident(incidentId);
        incident.mitigate();
        return incidentRepository.save(incident);
    }

    public Incident resolve(Long incidentId, String resolution) {
        Incident incident = getIncident(incidentId);
        incident.resolve(resolution);
        return incidentRepository.save(incident);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getIncidentStats() {
        long open = incidentRepository.countByStatus(Incident.STATUS_OPEN);
        long investigating = incidentRepository.countByStatus(Incident.STATUS_INVESTIGATING);
        long resolved = incidentRepository.countByStatus(Incident.STATUS_RESOLVED);
        long thisWeek = incidentRepository.countSince(LocalDateTime.now().minusWeeks(1));
        Double avgResolutionTime = incidentRepository.getAverageResolutionTime(
                LocalDateTime.now().minusDays(30));

        return Map.of(
                "open", open,
                "investigating", investigating,
                "resolved", resolved,
                "thisWeek", thisWeek,
                "averageResolutionTimeHours", avgResolutionTime != null ? avgResolutionTime / 3600 : 0
        );
    }

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void checkSlaBreaches() {
        List<Incident> activeIncidents = incidentRepository.findActiveIncidents();
        for (Incident incident : activeIncidents) {
            if (incident.getSlaBreachAt() != null && LocalDateTime.now().isAfter(incident.getSlaBreachAt())) {
                log.warn("SLA breach for incident {}", incident.getIncidentNumber());
            }
        }
    }
}
