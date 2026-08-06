package fr.smartcampus.application.service.billing;

import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.billing.BillingCoupon;
import fr.smartcampus.domain.entity.billing.BillingPlan;
import fr.smartcampus.domain.entity.billing.BillingSubscription;
import fr.smartcampus.infrastructure.billing.StripeService;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationRepository;
import fr.smartcampus.infrastructure.persistence.repository.billing.*;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock
    private StripeService stripeService;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private BillingPlanRepository planRepository;

    @Mock
    private BillingSubscriptionRepository subscriptionRepository;

    @Mock
    private BillingInvoiceRepository invoiceRepository;

    @Mock
    private BillingCouponRepository couponRepository;

    @Mock
    private BillingCreditBalanceRepository creditRepository;

    @InjectMocks
    private BillingService billingService;

    private Organization testOrg;
    private BillingPlan testPlan;
    private BillingSubscription testSubscription;

    @BeforeEach
    void setUp() {
        testOrg = Organization.builder()
                .id(1L)
                .name("Test University")
                .slug("test-university")
                .build();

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
                .currentPeriodStart(LocalDateTime.now().minusDays(1))
                .currentPeriodEnd(LocalDateTime.now().plusDays(29))
                .build();
    }

    @Test
    void getActivePlans_shouldReturnActivePlans() {
        when(planRepository.findPublicPlans()).thenReturn(java.util.List.of(testPlan));

        var plans = billingService.getActivePlans();

        assertThat(plans).hasSize(1);
        assertThat(plans.get(0).getSlug()).isEqualTo("professional");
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
    void createSubscription_shouldCreateNewSubscription() {
        when(organizationRepository.findById(1L)).thenReturn(Optional.of(testOrg));
        when(planRepository.findBySlug("professional")).thenReturn(Optional.of(testPlan));
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(BillingSubscription.class))).thenAnswer(inv -> inv.getArgument(0));
        when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> inv.getArgument(0));

        BillingSubscription result = billingService.createSubscription(1L, "professional", "monthly", "sub_123");

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(BillingSubscription.STATUS_TRIALING);
        assertThat(result.getStripeSubscriptionId()).isEqualTo("sub_123");
    }

    @Test
    void createSubscription_shouldThrowWhenAlreadyHasActive() {
        when(organizationRepository.findById(1L)).thenReturn(Optional.of(testOrg));
        when(planRepository.findBySlug("professional")).thenReturn(Optional.of(testPlan));
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.of(testSubscription));

        assertThatThrownBy(() -> billingService.createSubscription(1L, "professional", "monthly", "sub_123"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already has an active subscription");
    }

    @Test
    void cancelSubscription_shouldCancelImmediate() {
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.of(testSubscription));
        when(subscriptionRepository.save(any(BillingSubscription.class))).thenAnswer(inv -> inv.getArgument(0));
        when(organizationRepository.findById(1L)).thenReturn(Optional.of(testOrg));
        when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> inv.getArgument(0));

        BillingSubscription result = billingService.cancelSubscription(1L, true);

        assertThat(result.getStatus()).isEqualTo(BillingSubscription.STATUS_CANCELED);
        assertThat(result.getCanceledAt()).isNotNull();
    }

    @Test
    void cancelSubscription_shouldThrowWhenAlreadyCanceled() {
        testSubscription.setStatus(BillingSubscription.STATUS_CANCELED);
        when(subscriptionRepository.findByOrganizationId(1L)).thenReturn(Optional.of(testSubscription));

        assertThatThrownBy(() -> billingService.cancelSubscription(1L, true))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already canceled");
    }

    @Test
    void validateCoupon_shouldReturnValidCoupon() {
        BillingCoupon coupon = BillingCoupon.builder()
                .code("SAVE20")
                .type("percentage")
                .value(BigDecimal.valueOf(20))
                .isActive(true)
                .validFrom(LocalDateTime.now().minusDays(1))
                .validUntil(LocalDateTime.now().plusDays(30))
                .build();

        when(couponRepository.findByCode("SAVE20")).thenReturn(Optional.of(coupon));

        Optional<BillingCoupon> result = billingService.validateCoupon("SAVE20");

        assertThat(result).isPresent();
        assertThat(result.get().getCode()).isEqualTo("SAVE20");
    }

    @Test
    void validateCoupon_shouldReturnEmptyWhenInvalid() {
        BillingCoupon coupon = BillingCoupon.builder()
                .code("EXPIRED")
                .isActive(false)
                .build();

        when(couponRepository.findByCode("EXPIRED")).thenReturn(Optional.of(coupon));

        Optional<BillingCoupon> result = billingService.validateCoupon("EXPIRED");

        assertThat(result).isEmpty();
    }

    @Test
    void createCoupon_shouldCreateNewCoupon() {
        when(couponRepository.existsByCode("NEWCODE")).thenReturn(false);
        when(couponRepository.save(any(BillingCoupon.class))).thenAnswer(inv -> inv.getArgument(0));

        BillingCoupon result = billingService.createCoupon(
                "NEWCODE", "New Coupon", "percentage", BigDecimal.valueOf(10),
                100, LocalDateTime.now(), LocalDateTime.now().plusMonths(1));

        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("NEWCODE");
        verify(couponRepository).save(any(BillingCoupon.class));
    }

    @Test
    void createCoupon_shouldThrowWhenCodeExists() {
        when(couponRepository.existsByCode("EXISTING")).thenReturn(true);

        assertThatThrownBy(() -> billingService.createCoupon(
                "EXISTING", "Existing", "percentage", BigDecimal.valueOf(10),
                null, null, null))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already exists");
    }
}
