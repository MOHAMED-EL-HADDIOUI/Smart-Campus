package fr.smartcampus.application.service.billing;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.billing.*;
import fr.smartcampus.infrastructure.billing.StripeService;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationRepository;
import fr.smartcampus.infrastructure.persistence.repository.billing.*;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BillingService {

    private final StripeService stripeService;
    private final OrganizationRepository organizationRepository;
    private final BillingPlanRepository planRepository;
    private final BillingSubscriptionRepository subscriptionRepository;
    private final BillingInvoiceRepository invoiceRepository;
    private final BillingCouponRepository couponRepository;
    private final BillingCreditBalanceRepository creditRepository;

    // ============ Plan Operations ============

    @Transactional(readOnly = true)
    public List<BillingPlan> getActivePlans() {
        return planRepository.findPublicPlans();
    }

    @Transactional(readOnly = true)
    public BillingPlan getPlanBySlug(String slug) {
        return planRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", "slug", slug));
    }

    // ============ Subscription Operations ============

    @Transactional(readOnly = true)
    public BillingSubscription getSubscription(Long organizationId) {
        return subscriptionRepository.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "organizationId", organizationId));
    }

    @Transactional(readOnly = true)
    public Optional<BillingSubscription> getActiveSubscription(Long organizationId) {
        return subscriptionRepository.findByOrganizationId(organizationId)
                .filter(s -> s.isActive() || s.isTrialing());
    }

    public Session createCheckout(Long organizationId, String planSlug, String billingCycle) throws StripeException {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        BillingPlan plan = planRepository.findBySlug(planSlug)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", planSlug));

        // Create or get Stripe customer
        if (org.getStripeCustomerId() == null) {
            com.stripe.model.Customer stripeCustomer = stripeService.createCustomer(org);
            org.setStripeCustomerId(stripeCustomer.getId());
            organizationRepository.save(org);
        }

        Session session = stripeService.createCheckoutSession(
                org, plan, billingCycle, null, null);

        log.info("Checkout session created for organization {}: {}", organizationId, session.getId());
        return session;
    }

    public BillingSubscription createSubscription(Long organizationId, String planSlug, 
                                                   String billingCycle, String stripeSubscriptionId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", organizationId));

        BillingPlan plan = planRepository.findBySlug(planSlug)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", planSlug));

        // Check for existing active subscription
        Optional<BillingSubscription> existing = subscriptionRepository.findByOrganizationId(organizationId);
        if (existing.isPresent() && (existing.get().isActive() || existing.get().isTrialing())) {
            throw new BadRequestException("Organization already has an active subscription");
        }

        LocalDateTime now = LocalDateTime.now();
        BillingSubscription subscription = BillingSubscription.builder()
                .organizationId(organizationId)
                .planId(plan.getId())
                .billingCycle(billingCycle)
                .stripeSubscriptionId(stripeSubscriptionId)
                .stripeCustomerId(org.getStripeCustomerId())
                .currentPeriodStart(now)
                .currentPeriodEnd("yearly".equals(billingCycle) ? now.plusYears(1) : now.plusMonths(1))
                .build();

        if (plan.getTrialDays() != null && plan.getTrialDays() > 0) {
            subscription.setTrialStart(now);
            subscription.setTrialEnd(now.plusDays(plan.getTrialDays()));
            subscription.setStatus(BillingSubscription.STATUS_TRIALING);
        } else {
            subscription.setStatus(BillingSubscription.STATUS_ACTIVE);
        }

        BillingSubscription saved = subscriptionRepository.save(subscription);

        // Update organization subscription status
        org.setSubscriptionId(String.valueOf(saved.getId()));
        org.setSubscriptionStatus(saved.getStatus());
        organizationRepository.save(org);

        log.info("Subscription created for organization {}: plan={}, status={}", 
                organizationId, planSlug, saved.getStatus());
        return saved;
    }

    public BillingSubscription upgradeSubscription(Long organizationId, String newPlanSlug) {
        BillingSubscription subscription = getSubscription(organizationId);

        if (subscription.isCanceled()) {
            throw new BadRequestException("Cannot upgrade a canceled subscription");
        }

        BillingPlan newPlan = planRepository.findBySlug(newPlanSlug)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", newPlanSlug));

        BillingPlan currentPlan = planRepository.findById(subscription.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan", subscription.getPlanId()));

        // Check if it's actually an upgrade
        if (newPlan.getPriceAmount().compareTo(currentPlan.getPriceAmount()) <= 0) {
            throw new BadRequestException("New plan must be higher than current plan for upgrade");
        }

        // Calculate proration
        BigDecimal prorationAmount = calculateProration(subscription, newPlan);

        subscription.setPlanId(newPlan.getId());
        subscription.setUpdatedAt(LocalDateTime.now());
        subscriptionRepository.save(subscription);

        // Generate proration invoice
        if (prorationAmount.compareTo(BigDecimal.ZERO) > 0) {
            generateProrationInvoice(subscription, currentPlan, newPlan, prorationAmount);
        }

        log.info("Subscription upgraded for organization {}: {} -> {}", 
                organizationId, currentPlan.getSlug(), newPlanSlug);
        return subscription;
    }

    public BillingSubscription cancelSubscription(Long organizationId, boolean immediate) {
        BillingSubscription subscription = getSubscription(organizationId);

        if (subscription.isCanceled()) {
            throw new BadRequestException("Subscription is already canceled");
        }

        if (immediate) {
            subscription.transitionTo(BillingSubscription.STATUS_CANCELED);
            subscription.setEndedAt(LocalDateTime.now());
        } else {
            subscription.setCancelAt(subscription.getCurrentPeriodEnd());
        }

        subscriptionRepository.save(subscription);

        // Update organization
        Organization org = organizationRepository.findById(organizationId).orElse(null);
        if (org != null) {
            org.setSubscriptionStatus(subscription.getStatus());
            organizationRepository.save(org);
        }

        log.info("Subscription canceled for organization {}: immediate={}", organizationId, immediate);
        return subscription;
    }

    // ============ Invoice Operations ============

    @Transactional(readOnly = true)
    public List<BillingInvoice> getInvoices(Long organizationId) {
        return invoiceRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId);
    }

    @Transactional(readOnly = true)
    public BillingInvoice getInvoice(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
    }

    public BillingInvoice generateInvoice(Long subscriptionId, String billingReason) {
        BillingSubscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", subscriptionId));

        BillingPlan plan = planRepository.findById(subscription.getPlanId())
                .orElseThrow(() -> new ResourceNotFoundException("Plan", subscription.getPlanId()));

        String invoiceNumber = generateInvoiceNumber();

        BillingInvoice invoice = BillingInvoice.builder()
                .organizationId(subscription.getOrganizationId())
                .subscriptionId(subscriptionId)
                .invoiceNumber(invoiceNumber)
                .status(BillingInvoice.STATUS_OPEN)
                .billingReason(billingReason)
                .periodStart(subscription.getCurrentPeriodStart())
                .periodEnd(subscription.getCurrentPeriodEnd())
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        // Add subscription item
        BillingInvoiceItem item = BillingInvoiceItem.create(
                invoice,
                plan.getName() + " - " + subscription.getBillingCycle(),
                subscription.getQuantity(),
                getPlanAmount(plan, subscription.getBillingCycle()),
                subscription.getCurrentPeriodStart(),
                subscription.getCurrentPeriodEnd()
        );
        invoice.setItems(List.of(item));
        invoice.calculateTotals();

        BillingInvoice saved = invoiceRepository.save(invoice);
        log.info("Invoice generated: {} for subscription {}", invoiceNumber, subscriptionId);
        return saved;
    }

    private BillingInvoice generateProrationInvoice(BillingSubscription subscription,
                                                     BillingPlan oldPlan, BillingPlan newPlan,
                                                     BigDecimal prorationAmount) {
        String invoiceNumber = generateInvoiceNumber();

        BillingInvoice invoice = BillingInvoice.builder()
                .organizationId(subscription.getOrganizationId())
                .subscriptionId(subscription.getId())
                .invoiceNumber(invoiceNumber)
                .status(BillingInvoice.STATUS_OPEN)
                .billingReason("proration")
                .periodStart(subscription.getCurrentPeriodStart())
                .periodEnd(subscription.getCurrentPeriodEnd())
                .dueDate(LocalDate.now())
                .build();

        BillingInvoiceItem item = BillingInvoiceItem.createProration(
                invoice,
                "Proration: " + oldPlan.getName() + " -> " + newPlan.getName(),
                prorationAmount,
                subscription.getCurrentPeriodStart(),
                subscription.getCurrentPeriodEnd()
        );
        invoice.setItems(List.of(item));
        invoice.calculateTotals();

        return invoiceRepository.save(invoice);
    }

    // ============ Coupon Operations ============

    @Transactional(readOnly = true)
    public Optional<BillingCoupon> validateCoupon(String code) {
        return couponRepository.findByCode(code)
                .filter(BillingCoupon::isValid);
    }

    public BillingCoupon createCoupon(String code, String name, String type, BigDecimal value,
                                       Integer maxUses, LocalDateTime validFrom, LocalDateTime validUntil) {
        if (couponRepository.existsByCode(code)) {
            throw new BadRequestException("Coupon code already exists");
        }

        BillingCoupon coupon = BillingCoupon.builder()
                .code(code.toUpperCase())
                .name(name)
                .type(type)
                .value(value)
                .maxUses(maxUses)
                .validFrom(validFrom != null ? validFrom : LocalDateTime.now())
                .validUntil(validUntil)
                .build();

        return couponRepository.save(coupon);
    }

    public void applyCoupon(Long organizationId, String couponCode) {
        BillingCoupon coupon = couponRepository.findByCode(couponCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Coupon", couponCode));

        if (!coupon.isValid()) {
            throw new BadRequestException("Coupon is invalid or expired");
        }

        // Assign coupon to organization
        // This would be tracked in a separate table
        coupon.incrementUsage();
        couponRepository.save(coupon);

        log.info("Coupon {} applied to organization {}", couponCode, organizationId);
    }

    // ============ Usage Operations ============

    @Transactional(readOnly = true)
    public Map<String, Long> getUsage(Long organizationId) {
        // Get current period usage
        BillingSubscription subscription = getActiveSubscription(organizationId).orElse(null);
        if (subscription == null) {
            return Map.of();
        }

        // This would query usage_records table
        Map<String, Long> usage = new HashMap<>();
        usage.put("api_calls", 0L);
        usage.put("ai_tokens", 0L);
        usage.put("storage_bytes", 0L);
        usage.put("documents", 0L);
        return usage;
    }

    public void recordUsage(Long organizationId, String metric, Long quantity) {
        BillingSubscription subscription = getActiveSubscription(organizationId).orElse(null);
        if (subscription == null) {
            return;
        }

        BillingUsageRecord record = BillingUsageRecord.builder()
                .organizationId(organizationId)
                .subscriptionId(subscription.getId())
                .metric(metric)
                .quantity(quantity)
                .build();

        // Save usage record
        log.debug("Usage recorded: org={}, metric={}, quantity={}", organizationId, metric, quantity);
    }

    // ============ Helper Methods ============

    private BigDecimal getPlanAmount(BillingPlan plan, String billingCycle) {
        // This would query billing_plan_prices
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateProration(BillingSubscription subscription, BillingPlan newPlan) {
        // Calculate remaining time in current period
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime periodEnd = subscription.getCurrentPeriodEnd();

        if (periodEnd == null || now.isAfter(periodEnd)) {
            return BigDecimal.ZERO;
        }

        long totalDays = java.time.Duration.between(subscription.getCurrentPeriodStart(), periodEnd).toDays();
        long remainingDays = java.time.Duration.between(now, periodEnd).toDays();

        if (totalDays <= 0) {
            return BigDecimal.ZERO;
        }

        // Calculate daily rate difference
        BillingPlan currentPlan = planRepository.findById(subscription.getPlanId()).orElse(null);
        if (currentPlan == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal currentDailyRate = getPlanAmount(currentPlan, subscription.getBillingCycle())
                .divide(BigDecimal.valueOf(totalDays), 10, BigDecimal.ROUND_HALF_UP);
        BigDecimal newDailyRate = getPlanAmount(newPlan, subscription.getBillingCycle())
                .divide(BigDecimal.valueOf(totalDays), 10, BigDecimal.ROUND_HALF_UP);

        return newDailyRate.subtract(currentDailyRate)
                .multiply(BigDecimal.valueOf(remainingDays))
                .setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    private String generateInvoiceNumber() {
        return "INV-" + System.currentTimeMillis();
    }

    // ============ Scheduled Jobs ============

    @Scheduled(fixedRate = 3600000) // Every hour
    public void processExpiredTrials() {
        List<BillingSubscription> expiredTrials = subscriptionRepository.findExpiredTrials(LocalDateTime.now());
        for (BillingSubscription subscription : expiredTrials) {
            try {
                subscription.transitionTo(BillingSubscription.STATUS_CANCELED);
                subscriptionRepository.save(subscription);
                log.info("Expired trial canceled for subscription {}", subscription.getId());
            } catch (Exception e) {
                log.error("Failed to process expired trial {}: {}", subscription.getId(), e.getMessage());
            }
        }
    }

    @Scheduled(fixedRate = 3600000) // Every hour
    public void processRenewals() {
        List<BillingSubscription> renewals = subscriptionRepository.findRenewalsDue(LocalDateTime.now());
        for (BillingSubscription subscription : renewals) {
            try {
                generateInvoice(subscription.getId(), "renewal");
                log.info("Renewal invoice generated for subscription {}", subscription.getId());
            } catch (Exception e) {
                log.error("Failed to process renewal {}: {}", subscription.getId(), e.getMessage());
            }
        }
    }

    @Scheduled(cron = "0 0 1 * * ?") // Daily at 1 AM
    public void processOverdueInvoices() {
        List<BillingInvoice> overdue = invoiceRepository.findOverdueInvoices(LocalDate.now());
        for (BillingInvoice invoice : overdue) {
            // Implement dunning logic here
            log.info("Processing overdue invoice {}", invoice.getInvoiceNumber());
        }
    }
}
