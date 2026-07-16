package fr.smartcampus.application.service.cs;

import fr.smartcampus.domain.entity.cs.CustomerTicket;
import fr.smartcampus.infrastructure.persistence.repository.cs.CustomerTicketRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TicketService {

    private final CustomerTicketRepository ticketRepository;
    private static final AtomicLong ticketCounter = new AtomicLong(1000);

    public CustomerTicket createTicket(Long organizationId, String subject, String description,
                                        String category, String priority, Long userId) {
        String ticketNumber = "TICKET-" + ticketCounter.incrementAndGet();

        CustomerTicket ticket = CustomerTicket.builder()
                .organizationId(organizationId)
                .ticketNumber(ticketNumber)
                .subject(subject)
                .description(description)
                .category(category)
                .priority(priority != null ? priority : CustomerTicket.PRIORITY_MEDIUM)
                .status(CustomerTicket.STATUS_OPEN)
                .createdBy(userId)
                .slaDueAt(calculateSlaDue(priority))
                .build();

        CustomerTicket saved = ticketRepository.save(ticket);
        log.info("Ticket {} created for organization {}", ticketNumber, organizationId);
        return saved;
    }

    @Transactional(readOnly = true)
    public CustomerTicket getTicket(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", id));
    }

    @Transactional(readOnly = true)
    public CustomerTicket getTicketByNumber(String ticketNumber) {
        return ticketRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "number", ticketNumber));
    }

    @Transactional(readOnly = true)
    public Page<CustomerTicket> getTicketsByOrganization(Long organizationId, Pageable pageable) {
        return ticketRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable);
    }

    @Transactional(readOnly = true)
    public List<CustomerTicket> getOpenTickets(Long organizationId) {
        return ticketRepository.findOpenTicketsByOrganization(organizationId);
    }

    @Transactional(readOnly = true)
    public List<CustomerTicket> getAssignedTickets(Long userId) {
        return ticketRepository.findOpenTicketsByAssignee(userId);
    }

    @Transactional(readOnly = true)
    public List<CustomerTicket> getOverdueTickets() {
        return ticketRepository.findOverdueTickets(LocalDateTime.now());
    }

    public CustomerTicket assignTicket(Long ticketId, Long userId) {
        CustomerTicket ticket = getTicket(ticketId);
        ticket.assign(userId);
        return ticketRepository.save(ticket);
    }

    public CustomerTicket updateStatus(Long ticketId, String status) {
        CustomerTicket ticket = getTicket(ticketId);
        ticket.setStatus(status);

        if (CustomerTicket.STATUS_RESOLVED.equals(status)) {
            ticket.resolve();
        } else if (CustomerTicket.STATUS_CLOSED.equals(status)) {
            ticket.close();
        }

        return ticketRepository.save(ticket);
    }

    public CustomerTicket addComment(Long ticketId, Long userId, String content, boolean isInternal) {
        // This would create a ticket comment
        CustomerTicket ticket = getTicket(ticketId);
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticketRepository.save(ticket);
    }

    public CustomerTicket rateSatisfaction(Long ticketId, int rating) {
        CustomerTicket ticket = getTicket(ticketId);
        ticket.setSatisfactionRating(rating);
        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTicketStats(Long organizationId) {
        long open = ticketRepository.countByOrganizationIdAndStatus(organizationId, CustomerTicket.STATUS_OPEN);
        long inProgress = ticketRepository.countByOrganizationIdAndStatus(organizationId, CustomerTicket.STATUS_IN_PROGRESS);
        long resolved = ticketRepository.countByOrganizationIdAndStatus(organizationId, CustomerTicket.STATUS_RESOLVED);
        Double avgResponseTime = ticketRepository.getAverageResponseTime(organizationId);
        Double avgSatisfaction = ticketRepository.getAverageSatisfaction(organizationId);

        return Map.of(
                "open", open,
                "inProgress", inProgress,
                "resolved", resolved,
                "averageResponseTimeHours", avgResponseTime != null ? avgResponseTime / 3600 : 0,
                "averageSatisfaction", avgSatisfaction != null ? avgSatisfaction : 0
        );
    }

    private LocalDateTime calculateSlaDue(String priority) {
        return switch (priority) {
            case "urgent" -> LocalDateTime.now().plusHours(4);
            case "high" -> LocalDateTime.now().plusHours(8);
            case "medium" -> LocalDateTime.now().plusDays(2);
            case "low" -> LocalDateTime.now().plusDays(5);
            default -> LocalDateTime.now().plusDays(2);
        };
    }
}
