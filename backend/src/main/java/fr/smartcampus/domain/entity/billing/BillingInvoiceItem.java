package fr.smartcampus.domain.entity.billing;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "billing_invoice_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillingInvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private BillingInvoice invoice;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "period_start")
    private LocalDateTime periodStart;

    @Column(name = "period_end")
    private LocalDateTime periodEnd;

    @Column(nullable = false)
    @Builder.Default
    private boolean proration = false;

    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private String metadata = "{}";

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public static BillingInvoiceItem create(BillingInvoice invoice, String description,
                                            int quantity, BigDecimal unitPrice,
                                            LocalDateTime periodStart, LocalDateTime periodEnd) {
        BigDecimal amount = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return BillingInvoiceItem.builder()
                .invoice(invoice)
                .description(description)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .amount(amount)
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .build();
    }

    public static BillingInvoiceItem createProration(BillingInvoice invoice, String description,
                                                      BigDecimal amount,
                                                      LocalDateTime periodStart, LocalDateTime periodEnd) {
        return BillingInvoiceItem.builder()
                .invoice(invoice)
                .description(description)
                .quantity(1)
                .unitPrice(amount)
                .amount(amount)
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .proration(true)
                .build();
    }
}
