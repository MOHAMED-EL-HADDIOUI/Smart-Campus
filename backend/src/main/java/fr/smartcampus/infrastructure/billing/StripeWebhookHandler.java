package fr.smartcampus.infrastructure.billing;

import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.exception.SignatureVerificationException;
import fr.smartcampus.application.service.billing.BillingService;
import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.billing.BillingSubscription;
import fr.smartcampus.infrastructure.persistence.repository.OrganizationRepository;
import fr.smartcampus.infrastructure.persistence.repository.billing.BillingSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class StripeWebhookHandler {

    private final BillingService billingService;
    private final OrganizationRepository organizationRepository;
    private final BillingSubscriptionRepository subscriptionRepository;

    @Value("${stripe.webhook-secret:}")
    private String webhookSecret;

    @Transactional
    public void handleWebhook(String payload, String sigHeader) {
        try {
            Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);

            String eventType = event.getType();
            log.info("Processing Stripe event: {}", eventType);

            switch (eventType) {
                case "checkout.session.completed" -> handleCheckoutCompleted(event);
                case "customer.subscription.created" -> handleSubscriptionCreated(event);
                case "customer.subscription.updated" -> handleSubscriptionUpdated(event);
                case "customer.subscription.deleted" -> handleSubscriptionDeleted(event);
                case "invoice.paid" -> handleInvoicePaid(event);
                case "invoice.payment_failed" -> handleInvoicePaymentFailed(event);
                case "invoice.created" -> handleInvoiceCreated(event);
                case "payment_intent.succeeded" -> handlePaymentIntentSucceeded(event);
                case "payment_intent.payment_failed" -> handlePaymentIntentFailed(event);
                default -> log.debug("Unhandled Stripe event type: {}", eventType);
            }
        } catch (SignatureVerificationException e) {
            log.error("Invalid webhook signature: {}", e.getMessage());
            throw new RuntimeException("Invalid webhook signature", e);
        } catch (Exception e) {
            log.error("Error processing webhook: {}", e.getMessage(), e);
            throw new RuntimeException("Webhook processing failed", e);
        }
    }

    private void handleCheckoutCompleted(Event event) {
        Session session = (Session) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize checkout session"));

        String customerId = session.getCustomer();
        String subscriptionId = session.getSubscription();
        Map<String, String> metadata = session.getMetadata();

        if (metadata == null || !metadata.containsKey("organization_id")) {
            log.error("No organization_id in checkout session metadata");
            return;
        }

        Long organizationId = Long.parseLong(metadata.get("organization_id"));
        String planSlug = metadata.get("plan_slug");
        String billingCycle = metadata.get("billing_cycle");

        // Create subscription in our system
        billingService.createSubscription(organizationId, planSlug, billingCycle, subscriptionId);

        log.info("Checkout completed for organization {}: subscription={}", organizationId, subscriptionId);
    }

    private void handleSubscriptionCreated(Event event) {
        Subscription subscription = (Subscription) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize subscription"));

        updateSubscriptionFromStripe(subscription);
    }

    private void handleSubscriptionUpdated(Event event) {
        Subscription subscription = (Subscription) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize subscription"));

        updateSubscriptionFromStripe(subscription);
    }

    private void handleSubscriptionDeleted(Event event) {
        Subscription subscription = (Subscription) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize subscription"));

        BillingSubscription billingSubscription = subscriptionRepository
                .findByStripeSubscriptionId(subscription.getId())
                .orElse(null);

        if (billingSubscription != null) {
            billingSubscription.transitionTo(BillingSubscription.STATUS_CANCELED);
            subscriptionRepository.save(billingSubscription);

            // Update organization
            Organization org = organizationRepository.findById(billingSubscription.getOrganizationId()).orElse(null);
            if (org != null) {
                org.setSubscriptionStatus(BillingSubscription.STATUS_CANCELED);
                organizationRepository.save(org);
            }

            log.info("Subscription canceled: {}", subscription.getId());
        }
    }

    private void handleInvoicePaid(Event event) {
        Invoice invoice = (Invoice) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize invoice"));

        log.info("Invoice paid: {}", invoice.getId());

        // Update invoice status in our system
        // This would update the billing_invoices table
    }

    private void handleInvoicePaymentFailed(Event event) {
        Invoice invoice = (Invoice) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize invoice"));

        log.warn("Invoice payment failed: {}", invoice.getId());

        // Handle failed payment - send notification, update subscription status
    }

    private void handleInvoiceCreated(Event event) {
        Invoice invoice = (Invoice) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize invoice"));

        log.debug("Invoice created: {}", invoice.getId());
    }

    private void handlePaymentIntentSucceeded(Event event) {
        PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize payment intent"));

        log.info("Payment succeeded: {}", paymentIntent.getId());
    }

    private void handlePaymentIntentFailed(Event event) {
        PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new RuntimeException("Failed to deserialize payment intent"));

        log.warn("Payment failed: {}", paymentIntent.getId());
    }

    private void updateSubscriptionFromStripe(Subscription subscription) {
        BillingSubscription billingSubscription = subscriptionRepository
                .findByStripeSubscriptionId(subscription.getId())
                .orElse(null);

        if (billingSubscription != null) {
            // Map Stripe status to our status
            String newStatus = mapStripeStatus(subscription.getStatus());
            if (!billingSubscription.getStatus().equals(newStatus)) {
                billingSubscription.transitionTo(newStatus);
                subscriptionRepository.save(billingSubscription);

                // Update organization
                Organization org = organizationRepository.findById(billingSubscription.getOrganizationId()).orElse(null);
                if (org != null) {
                    org.setSubscriptionStatus(newStatus);
                    organizationRepository.save(org);
                }
            }
        }
    }

    private String mapStripeStatus(String stripeStatus) {
        return switch (stripeStatus) {
            case "trialing" -> BillingSubscription.STATUS_TRIALING;
            case "active" -> BillingSubscription.STATUS_ACTIVE;
            case "past_due" -> BillingSubscription.STATUS_PAST_DUE;
            case "canceled", "unpaid" -> BillingSubscription.STATUS_CANCELED;
            case "incomplete", "incomplete_expired" -> BillingSubscription.STATUS_INCOMPLETE;
            default -> stripeStatus;
        };
    }
}
