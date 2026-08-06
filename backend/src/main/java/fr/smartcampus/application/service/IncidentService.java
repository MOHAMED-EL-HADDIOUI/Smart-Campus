package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Incident;
import fr.smartcampus.domain.entity.IncidentTimeline;
import fr.smartcampus.infrastructure.persistence.repository.IncidentRepository;
import fr.smartcampus.infrastructure.persistence.repository.IncidentTimelineRepository;
import fr.smartcampus.shared.enums.IncidentSeverity;
import fr.smartcampus.shared.enums.IncidentStatus;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentTimelineRepository timelineRepository;

    public Incident createIncident(Incident incident) {
        incident.setStatus(IncidentStatus.OPEN);
        incident.setCreatedAt(Instant.now());
        Incident saved = incidentRepository.save(incident);

        addTimelineEntry(saved.getId(), "Incident created", "SYSTEM");
        return saved;
    }

    @Transactional(readOnly = true)
    public Incident getById(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", id));
    }

    @Transactional(readOnly = true)
    public Page<Incident> getAll(Pageable pageable) {
        return incidentRepository.findAllByDeletedFalseOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public List<Incident> getActiveIncidents() {
        return incidentRepository.findActiveIncidents();
    }

    @Transactional(readOnly = true)
    public Page<Incident> getByStatus(IncidentStatus status, Pageable pageable) {
        return incidentRepository.findByStatus(status, pageable);
    }

    public Incident updateStatus(Long id, IncidentStatus newStatus, String message) {
        Incident incident = getById(id);
        IncidentStatus oldStatus = incident.getStatus();
        incident.setStatus(newStatus);

        if (newStatus == IncidentStatus.RESOLVED) {
            incident.setResolvedAt(LocalDateTime.now());
        }

        Incident saved = incidentRepository.save(incident);
        addTimelineEntry(id, "Status changed from " + oldStatus + " to " + newStatus + ": " + message, "SYSTEM");
        return saved;
    }

    public Incident assignIncident(Long id, String assignee) {
        Incident incident = getById(id);
        incident.setAssignedTo(assignee);
        Incident saved = incidentRepository.save(incident);
        addTimelineEntry(id, "Assigned to " + assignee, "SYSTEM");
        return saved;
    }

    public IncidentTimeline addTimelineEntry(Long incidentId, String message, String author) {
        IncidentTimeline entry = IncidentTimeline.builder()
                .incidentId(incidentId)
                .message(message)
                .author(author)
                .timestamp(LocalDateTime.now())
                .build();
        return timelineRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<IncidentTimeline> getTimeline(Long incidentId) {
        return timelineRepository.findByIncidentIdOrderByTimestampDesc(incidentId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getIncidentStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalIncidents", incidentRepository.count());
        stats.put("openIncidents", incidentRepository.countByStatus(IncidentStatus.OPEN));
        stats.put("investigatingIncidents", incidentRepository.countByStatus(IncidentStatus.INVESTIGATING));
        stats.put("resolvedIncidents", incidentRepository.countByStatus(IncidentStatus.RESOLVED));

        Map<String, Long> bySeverity = new HashMap<>();
        for (Object[] row : incidentRepository.countBySeverityGrouped()) {
            IncidentSeverity severity = (IncidentSeverity) row[0];
            Long count = (Long) row[1];
            bySeverity.put(severity.name(), count);
        }
        stats.put("incidentsBySeverity", bySeverity);

        return stats;
    }
}
