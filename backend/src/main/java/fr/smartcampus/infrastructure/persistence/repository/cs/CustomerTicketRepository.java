package fr.smartcampus.infrastructure.persistence.repository.cs;

import fr.smartcampus.domain.entity.cs.CustomerTicket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerTicketRepository extends JpaRepository<CustomerTicket, Long> {

    Optional<CustomerTicket> findByTicketNumber(String ticketNumber);

    Page<CustomerTicket> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId, Pageable pageable);

    List<CustomerTicket> findByAssignedTo(Long userId);

    List<CustomerTicket> findByStatus(String status);

    @Query("SELECT t FROM CustomerTicket t WHERE t.organizationId = :orgId AND t.status IN ('open', 'assigned', 'in_progress')")
    List<CustomerTicket> findOpenTicketsByOrganization(@Param("orgId") Long organizationId);

    @Query("SELECT t FROM CustomerTicket t WHERE t.assignedTo = :userId AND t.status NOT IN ('resolved', 'closed')")
    List<CustomerTicket> findOpenTicketsByAssignee(@Param("userId") Long userId);

    @Query("SELECT t FROM CustomerTicket t WHERE t.slaDueAt IS NOT NULL AND t.slaDueAt < :now AND t.status NOT IN ('resolved', 'closed')")
    List<CustomerTicket> findOverdueTickets(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(t) FROM CustomerTicket t WHERE t.organizationId = :orgId AND t.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") Long orgId, @Param("status") String status);

    @Query("SELECT AVG(TIMESTAMPDIFF(SECOND, t.createdAt, t.firstResponseAt)) FROM CustomerTicket t WHERE t.firstResponseAt IS NOT NULL AND t.organizationId = :orgId")
    Double getAverageResponseTime(@Param("orgId") Long orgId);

    @Query("SELECT AVG(t.satisfactionRating) FROM CustomerTicket t WHERE t.satisfactionRating IS NOT NULL AND t.organizationId = :orgId")
    Double getAverageSatisfaction(@Param("orgId") Long orgId);
}
