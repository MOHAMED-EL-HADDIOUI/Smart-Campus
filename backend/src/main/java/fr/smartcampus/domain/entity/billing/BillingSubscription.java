package fr.smartcampus.domain.entity.billing;

import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "billing_subscriptions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE billing_subscriptions SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class BillingSubscription extends BaseEntity {

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "trialing";

    @Column(name = "billing_cycle", nullable = false, length = 20)
    @Builder.Default
    private String billingCycle = "monthly";

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    @Column(name = "trial_start")
    private LocalDateTime trialStart;

    @Column(name = "trial_end")
    private LocalDateTime trialEnd;

    @Column(name = "current_period_start")
    private LocalDateTime currentPeriodStart;

    @Column(name = "current_period_end")
    private LocalDateTime currentPeriodEnd;

    @Column(name = "cancel_at")
    private LocalDateTime cancelAt;

    @Column(name = "canceled_at")
    private LocalDateTime canceledAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "stripe_subscription_id", length = 100)
    private String stripeSubscriptionId;

    @Column(name = "stripe_customer_id", length = 100)
    private String stripeCustomerId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    // Subscription status constants
    public static final String STATUS_TRIALING = "trialing";
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_PAST_DUE = "past_due";
    public static final String STATUS_CANCELED = "canceled";
    public static final String STATUS_INCOMPLETE = "incomplete";
    public static final String STATUS_UNPAID = "unpaid";

    public boolean isActive() {
        return STATUS_ACTIVE.equals(status);
    }

    public boolean isTrialing() {
        return STATUS_TRIALING.equals(status);
    }

    public boolean isCanceled() {
        return STATUS_CANCELED.equals(status);
    }

    public boolean isPastDue() {
        return STATUS_PAST_DUE.equals(status);
    }

    public boolean isInTrialPeriod() {
        if (!isTrialing() || trialEnd == null) {
            return false;
        }
        return LocalDateTime.now().isBefore(trialEnd);
    }

    public boolean isCurrentPeriodActive() {
        if (currentPeriodEnd == null) {
            return false;
        }
        return LocalDateTime.now().isBefore(currentPeriodEnd);
    }

    public boolean willCancelAtPeriodEnd() {
        return cancelAt != null && cancelAt.equals(currentPeriodEnd);
    }

    public void transitionTo(String newStatus) {
        String oldStatus = this.status;
        validateTransition(oldStatus, newStatus);
        this.status = newStatus;

        if (STATUS_CANCELED.equals(newStatus)) {
            this.canceledAt = LocalDateTime.now();
        }
    }

    private void validateTransition(String from, String to) {
        boolean valid = switch (from) {
            case STATUS_TRIALING -> 
                STATUS_ACTIVE.equals(to) || STATUS_CANCELED.equals(to) || STATUS_INCOMPLETE.equals(to);
            case STATUS_ACTIVE -> 
                STATUS_PAST_DUE.equals(to) || STATUS_CANCELED.equals(to) || STATUS_UNPAID.equals(to);
            case STATUS_PAST_DUE -> 
                STATUS_ACTIVE.equals(to) || STATUS_CANCELED.equals(to) || STATUS_UNPAID.equals(to);
            case STATUS_UNPAID -> 
                STATUS_ACTIVE.equals(to) || STATUS_CANCELED.equals(to) || STATUS_PAST_DUE.equals(to);
            case STATUS_INCOMPLETE -> 
                STATUS_ACTIVE.equals(to) || STATUS_CANCELED.equals(to);
            default -> false;
        };

        if (!valid) {
            throw new IllegalStateException(
                String.format("Invalid subscription status transition: %s -> %s", from, to));
        }
    }
}
