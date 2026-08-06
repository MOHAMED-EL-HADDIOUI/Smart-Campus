package fr.smartcampus.infrastructure.billing;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.param.*;
import com.stripe.param.checkout.SessionCreateParams;
import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.billing.BillingPlan;
import fr.smartcampus.domain.entity.billing.BillingSubscription;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.*;

@Service
@Slf4j
public class StripeService {

    @Value("${stripe.secret-key:}")
    private String stripeSecretKey;

    @Value("${stripe.webhook-secret:}")
    private String webhookSecret;

    @Value("${app.base-url:http://localhost:3000}")
    private String baseUrl;

    @PostConstruct
    public void init() {
        if (stripeSecretKey != null && !stripeSecretKey.isEmpty()) {
            Stripe.apiKey = stripeSecretKey;
            log.info("Stripe API initialized");
        } else {
            log.warn("Stripe API key not configured");
        }
    }

    public Customer createCustomer(Organization organization) throws StripeException {
        CustomerCreateParams params = CustomerCreateParams.builder()
                .setName(organization.getName())
                .setEmail(organization.getDomain())
                .putMetadata("organization_id", String.valueOf(organization.getId()))
                .putMetadata("slug", organization.getSlug())
                .build();

        Customer customer = Customer.create(params);
        log.info("Stripe customer created: {} for organization {}", customer.getId(), organization.getId());
        return customer;
    }

    public Session createCheckoutSession(Organization organization, BillingPlan plan,
                                          String billingCycle, String successUrl, String cancelUrl) throws StripeException {
        String priceId = "yearly".equals(billingCycle) ?
                plan.getStripePriceYearlyId() : plan.getStripePriceMonthlyId();

        SessionCreateParams.Builder builder = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setCustomer(organization.getStripeCustomerId())
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .putMetadata("organization_id", String.valueOf(organization.getId()))
                .putMetadata("plan_slug", plan.getSlug())
                .putMetadata("billing_cycle", billingCycle)
                .setSuccessUrl(successUrl != null ? successUrl : baseUrl + "/billing/success?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(cancelUrl != null ? cancelUrl : baseUrl + "/billing/cancel");

        // Add line item
        builder.addLineItem(SessionCreateParams.LineItem.builder()
                .setPrice(priceId)
                .setQuantity(1L)
                .build());

        // Add trial period if plan has trials
        if (plan.getTrialDays() != null && plan.getTrialDays() > 0) {
            builder.setSubscriptionData(SessionCreateParams.SubscriptionData.builder()
                    .setTrialPeriodDays((long) plan.getTrialDays())
                    .putMetadata("organization_id", String.valueOf(organization.getId()))
                    .build());
        }

        return Session.create(builder.build());
    }

    public Subscription createSubscription(String customerId, String priceId,
                                            Map<String, String> metadata) throws StripeException {
        SubscriptionCreateParams params = SubscriptionCreateParams.builder()
                .setCustomer(customerId)
                .addItem(SubscriptionCreateParams.Item.builder()
                        .setPrice(priceId)
                        .build())
                .putAllMetadata(metadata)
                .build();

        return Subscription.create(params);
    }

    public Subscription updateSubscription(String subscriptionId, String newPriceId) throws StripeException {
        Subscription subscription = Subscription.retrieve(subscriptionId);

        SubscriptionUpdateParams params = SubscriptionUpdateParams.builder()
                .addItem(SubscriptionUpdateParams.Item.builder()
                        .setId(subscription.getItems().getData().get(0).getId())
                        .setPrice(newPriceId)
                        .build())
                .setProrationBehavior(SubscriptionUpdateParams.ProrationBehavior.CREATE_PRORATIONS)
                .build();

        return subscription.update(params);
    }

    public void cancelSubscription(String subscriptionId, boolean immediate) throws StripeException {
        Subscription subscription = Subscription.retrieve(subscriptionId);

        if (immediate) {
            subscription.cancel();
        } else {
            SubscriptionUpdateParams params = SubscriptionUpdateParams.builder()
                    .setCancelAtPeriodEnd(true)
                    .build();
            subscription.update(params);
        }
    }

    public PaymentIntent createPaymentIntent(String customerId, BigDecimal amount, String currency) throws StripeException {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setCustomer(customerId)
                .setAmount(amount.multiply(BigDecimal.valueOf(100)).longValue()) // Convert to cents
                .setCurrency(currency.toLowerCase())
                .setAutomaticPaymentMethods(PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                        .setEnabled(true)
                        .build())
                .build();

        return PaymentIntent.create(params);
    }

    public SetupIntent createSetupIntent(String customerId) throws StripeException {
        SetupIntentCreateParams params = SetupIntentCreateParams.builder()
                .setCustomer(customerId)
                .build();

        return SetupIntent.create(params);
    }

    public PaymentMethod attachPaymentMethod(String paymentMethodId, String customerId) throws StripeException {
        PaymentMethod paymentMethod = PaymentMethod.retrieve(paymentMethodId);

        PaymentMethodAttachParams params = PaymentMethodAttachParams.builder()
                .setCustomer(customerId)
                .build();

        paymentMethod.attach(params);
        return paymentMethod;
    }

    public void setDefaultPaymentMethod(String customerId, String paymentMethodId) throws StripeException {
        Customer customer = Customer.retrieve(customerId);
        Map<String, Object> invoiceSettings = new HashMap<>();
        invoiceSettings.put("default_payment_method", paymentMethodId);
        Map<String, Object> params = new HashMap<>();
        params.put("invoice_settings", invoiceSettings);
        customer.update(params, null);
    }

    public List<PaymentMethod> listPaymentMethods(String customerId) throws StripeException {
        PaymentMethodListParams params = PaymentMethodListParams.builder()
                .setCustomer(customerId)
                .setType(PaymentMethodListParams.Type.CARD)
                .build();

        PaymentMethodCollection paymentMethods = PaymentMethod.list(params);
        return paymentMethods.getData();
    }

    public void deletePaymentMethod(String paymentMethodId) throws StripeException {
        PaymentMethod.retrieve(paymentMethodId).detach();
    }

    public Invoice voidInvoice(String invoiceId) throws StripeException {
        Invoice invoice = Invoice.retrieve(invoiceId);
        return invoice.voidInvoice();
    }

    public Invoice finalizeInvoice(String invoiceId) throws StripeException {
        Invoice invoice = Invoice.retrieve(invoiceId);
        return invoice.finalizeInvoice();
    }

    public void sendInvoice(String invoiceId) throws StripeException {
        Invoice invoice = Invoice.retrieve(invoiceId);
        invoice.sendInvoice();
    }

    public Refund createRefund(String paymentIntentId, Long amountInCents) throws StripeException {
        RefundCreateParams.Builder builder = RefundCreateParams.builder()
                .setPaymentIntent(paymentIntentId);

        if (amountInCents != null) {
            builder.setAmount(amountInCents);
        }

        return Refund.create(builder.build());
    }

    public Coupon createCoupon(String name, String duration, long amountOff, String currency) throws StripeException {
        CouponCreateParams params = CouponCreateParams.builder()
                .setName(name)
                .setDuration(CouponCreateParams.Duration.valueOf(duration.toUpperCase()))
                .setAmountOff(amountOff)
                .setCurrency(currency)
                .build();

        return Coupon.create(params);
    }

    public void deleteCoupon(String couponId) throws StripeException {
        Coupon.retrieve(couponId).delete();
    }

    public Map<String, String> constructEventPayload(String payload, String sigHeader) throws StripeException {
        // This would be used for webhook verification
        // Implementation depends on your webhook handling approach
        Map<String, String> result = new HashMap<>();
        result.put("payload", payload);
        result.put("signature", sigHeader);
        return result;
    }
}
