package fr.smartcampus.domain.entity.billing;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "billing_invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE billing_invoices SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class BillingInvoice extends BaseEntity {

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "subscription_id")
    private Long subscriptionId;

    @Column(name = "invoice_number", nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "draft";

    @Column(nullable = false, length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "tax_amount", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "amount_paid", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Column(name = "amount_due", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal amountDue = BigDecimal.ZERO;

    @Column(name = "billing_reason", length = 50)
    private String billingReason;

    @Column(name = "period_start")
    private LocalDateTime periodStart;

    @Column(name = "period_end")
    private LocalDateTime periodEnd;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "stripe_invoice_id", length = 100)
    private String stripeInvoiceId;

    @Column(name = "stripe_payment_intent_id", length = 100)
    private String stripePaymentIntentId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    // Invoice status constants
    public static final String STATUS_DRAFT = "draft";
    public static final String STATUS_OPEN = "open";
    public static final String STATUS_PAID = "paid";
    public static final String STATUS_VOID = "void";
    public static final String STATUS_UNCOLLECTIBLE = "uncollectible";

    public boolean isPaid() {
        return STATUS_PAID.equals(status);
    }

    public boolean isOpen() {
        return STATUS_OPEN.equals(status);
    }

    public boolean isDraft() {
        return STATUS_DRAFT.equals(status);
    }

    public boolean isVoid() {
        return STATUS_VOID.equals(status);
    }

    public boolean isOverdue() {
        return isOpen() && dueDate != null && LocalDate.now().isAfter(dueDate);
    }

    public BigDecimal getAmountRemaining() {
        return total.subtract(amountPaid);
    }

    public void calculateTotals() {
        this.subtotal = items.stream()
                .map(BillingInvoiceItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.total = subtotal.add(taxAmount).subtract(discountAmount);
        this.amountDue = total.subtract(amountPaid);
    }

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private java.util.List<BillingInvoiceItem> items = new java.util.ArrayList<>();
}
