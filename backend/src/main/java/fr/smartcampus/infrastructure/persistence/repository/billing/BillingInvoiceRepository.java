package fr.smartcampus.infrastructure.persistence.repository.billing;

import fr.smartcampus.domain.entity.billing.BillingInvoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillingInvoiceRepository extends JpaRepository<BillingInvoice, Long> {

    Optional<BillingInvoice> findByInvoiceNumber(String invoiceNumber);

    Optional<BillingInvoice> findByStripeInvoiceId(String stripeInvoiceId);

    List<BillingInvoice> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);

    Page<BillingInvoice> findByOrganizationId(Long organizationId, Pageable pageable);

    @Query("SELECT i FROM BillingInvoice i WHERE i.organizationId = :orgId AND i.status = :status")
    List<BillingInvoice> findByOrganizationIdAndStatus(@Param("orgId") Long organizationId, @Param("status") String status);

    @Query("SELECT i FROM BillingInvoice i WHERE i.status = 'open' AND i.dueDate < :dueDate")
    List<BillingInvoice> findOverdueInvoices(@Param("dueDate") LocalDate dueDate);

    @Query("SELECT i FROM BillingInvoice i WHERE i.status = 'open' AND i.dueDate = :dueDate")
    List<BillingInvoice> findDueToday(@Param("dueDate") LocalDate dueDate);

    @Query("SELECT i FROM BillingInvoice i WHERE i.status = 'open' AND i.dueDate BETWEEN :start AND :end")
    List<BillingInvoice> findDueBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT i FROM BillingInvoice i WHERE i.subscriptionId = :subscriptionId ORDER BY i.createdAt DESC")
    List<BillingInvoice> findBySubscriptionId(@Param("subscriptionId") Long subscriptionId);

    @Query("SELECT COUNT(i) FROM BillingInvoice i WHERE i.organizationId = :orgId AND i.status = :status")
    long countByOrganizationIdAndStatus(@Param("orgId") Long orgId, @Param("status") String status);
}
