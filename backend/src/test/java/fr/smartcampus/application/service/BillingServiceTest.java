package fr.smartcampus.application.service.billing;

import fr.smartcampus.domain.entity.billing.BillingPlan;
import fr.smartcampus.domain.entity.billing.BillingSubscription;
import fr.smartcampus.infrastructure.persistence.repository.billing.BillingPlanRepository;
import fr.smartcampus.infrastructure.persistence.repository.billing.BillingSubscriptionRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock
    private BillingPlanRepository planRepository;

    @Mock
    private BillingSubscriptionRepository subscriptionRepository;

    @InjectMocks
    private BillingService billingService;

    private BillingPlan testPlan;
    private BillingSubscription testSubscription;

    @BeforeEach
    void setUp() {
        testPlan = BillingPlan.builder()
                .id(1L)
                .name("Professional")
                .slug("professional")
                .isActive(true)
                .build();

        testSubscription = BillingSubscription.builder()
                .id(1L)
                .organizationId(1L)
                .planId(1L)
                .status(BillingSubscription.STATUS_ACTIVE)
                .billingCycle("monthly")
                .build();
    }

    @Test
    void getPlanBySlug_shouldReturnPlanWhenFound() {
        when(planRepository.findBySlug("professional")).thenReturn(Optional.of(testPlan));

        BillingPlan result = billingService.getPlanBySlug("professional");

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Professional");
    }

    @Test
    void getPlanBySlug_shouldThrowWhenNotFound() {
        when(planRepository.findBySlug("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> billingService.getPlanBySlug("nonexistent"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Plan");
    }

    @Test
    void getSubscription_shouldReturnSubscription() {
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.of(testSubscription));

        BillingSubscription result = billingService.getSubscription(1L);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(BillingSubscription.STATUS_ACTIVE);
    }

    @Test
    void getSubscription_shouldThrowWhenNotFound() {
        when(subscriptionRepository.findByOrganizationId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> billingService.getSubscription(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Subscription");
    }

    @Test
    void validateLicense_shouldReturnTrueWhenActive() {
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.of(testSubscription));

        boolean result = billingService.validateLicense(1L);

        assertThat(result).isTrue();
    }

    @Test
    void validateLicense_shouldReturnFalseWhenCanceled() {
        testSubscription.setStatus(BillingSubscription.STATUS_CANCELED);
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.of(testSubscription));

        boolean result = billingService.validateLicense(1L);

        assertThat(result).isFalse();
    }

    @Test
    void cancelSubscription_shouldSetStatusCanceled() {
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.of(testSubscription));
        when(subscriptionRepository.save(any(BillingSubscription.class))).thenAnswer(inv -> inv.getArgument(0));

        BillingSubscription result = billingService.cancelSubscription(1L, true);

        assertThat(result.getStatus()).isEqualTo(BillingSubscription.STATUS_CANCELED);
        assertThat(result.getCanceledAt()).isNotNull();
    }

    @Test
    void cancelSubscription_shouldThrowWhenAlreadyCanceled() {
        testSubscription.setStatus(BillingSubscription.STATUS_CANCELED);
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.of(testSubscription));

        assertThatThrownBy(() -> billingService.cancelSubscription(1L, true))
                .isInstanceOf(fr.smartcampus.shared.exception.BadRequestException.class)
                .hasMessageContaining("already canceled");
    }
}
