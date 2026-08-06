package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.Instant;

@Entity
@Table(name = "organizations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@SQLDelete(sql = "UPDATE organizations SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")
public class Organization extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(length = 200)
    private String domain;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "primary_color", length = 7)
    @Builder.Default
    private String primaryColor = "#1976d2";

    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;

    @Column(name = "subscription_status", length = 20)
    @Builder.Default
    private String subscriptionStatus = "trialing";

    @Column(name = "subscription_id", length = 100)
    private String subscriptionId;

    @Column(name = "stripe_customer_id", length = 100)
    private String stripeCustomerId;

    @Column(name = "trial_ends_at")
    private Instant trialEndsAt;

    public boolean isTrialExpired() {
        return trialEndsAt != null && Instant.now().isAfter(trialEndsAt);
    }

    public boolean isActiveSubscription() {
        return "active".equals(subscriptionStatus);
    }
}
