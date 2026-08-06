package fr.smartcampus.presentation.controller;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import fr.smartcampus.application.service.billing.BillingService;
import fr.smartcampus.domain.entity.billing.BillingInvoice;
import fr.smartcampus.domain.entity.billing.BillingPlan;
import fr.smartcampus.domain.entity.billing.BillingSubscription;
import fr.smartcampus.infrastructure.billing.StripeWebhookHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/billing")
@RequiredArgsConstructor
@Tag(name = "Billing", description = "Subscription and billing management")
@Slf4j
public class BillingController extends BaseApiController {

    private final BillingService billingService;
    private final StripeWebhookHandler webhookHandler;

    // ============ Plans ============

    @GetMapping("/plans")
    @Operation(summary = "Get available plans")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plans retrieved")
    })
    public ResponseEntity<List<BillingPlan>> getPlans() {
        return ResponseEntity.ok(billingService.getActivePlans());
    }

    @GetMapping("/plans/{slug}")
    @Operation(summary = "Get plan by slug")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plan found"),
            @ApiResponse(responseCode = "404", description = "Plan not found")
    })
    public ResponseEntity<BillingPlan> getPlan(@PathVariable String slug) {
        return ResponseEntity.ok(billingService.getPlanBySlug(slug));
    }

    // ============ Subscription ============

    @GetMapping("/subscription")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current subscription")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription retrieved"),
            @ApiResponse(responseCode = "404", description = "No active subscription")
    })
    public ResponseEntity<BillingSubscription> getSubscription(
            @RequestParam Long organizationId) {
        return ResponseEntity.ok(billingService.getSubscription(organizationId));
    }

    @PostMapping("/checkout")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create checkout session")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Checkout session created"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<Map<String, String>> createCheckout(
            @RequestParam Long organizationId,
            @RequestParam String planSlug,
            @RequestParam(defaultValue = "monthly") String billingCycle) throws StripeException {
        
        Session session = billingService.createCheckout(organizationId, planSlug, billingCycle);
        return ResponseEntity.ok(Map.of("sessionId", session.getId(), "url", session.getUrl()));
    }

    @PostMapping("/subscription/upgrade")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upgrade subscription")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription upgraded"),
            @ApiResponse(responseCode = "400", description = "Invalid upgrade")
    })
    public ResponseEntity<BillingSubscription> upgradeSubscription(
            @RequestParam Long organizationId,
            @RequestParam String newPlanSlug) {
        return ResponseEntity.ok(billingService.upgradeSubscription(organizationId, newPlanSlug));
    }

    @PostMapping("/subscription/cancel")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Cancel subscription")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription canceled")
    })
    public ResponseEntity<BillingSubscription> cancelSubscription(
            @RequestParam Long organizationId,
            @RequestParam(defaultValue = "false") boolean immediate) {
        return ResponseEntity.ok(billingService.cancelSubscription(organizationId, immediate));
    }

    // ============ Invoices ============

    @GetMapping("/invoices")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get invoices")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoices retrieved")
    })
    public ResponseEntity<List<BillingInvoice>> getInvoices(@RequestParam Long organizationId) {
        return ResponseEntity.ok(billingService.getInvoices(organizationId));
    }

    @GetMapping("/invoices/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get invoice by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice found"),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    public ResponseEntity<BillingInvoice> getInvoice(@PathVariable Long id) {
        return ResponseEntity.ok(billingService.getInvoice(id));
    }

    // ============ Coupons ============

    @PostMapping("/coupons/validate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Validate a coupon code")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coupon is valid"),
            @ApiResponse(responseCode = "404", description = "Coupon not found")
    })
    public ResponseEntity<Map<String, Object>> validateCoupon(@RequestParam String code) {
        return billingService.validateCoupon(code)
                .map(coupon -> {
                    Map<String, Object> response = new java.util.HashMap<>();
                    response.put("valid", true);
                    response.put("code", coupon.getCode());
                    response.put("type", coupon.getType());
                    response.put("value", coupon.getValue());
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.ok(Map.of("valid", false)));
    }

    // ============ Usage ============

    @GetMapping("/usage")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get usage metrics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usage retrieved")
    })
    public ResponseEntity<Map<String, Long>> getUsage(@RequestParam Long organizationId) {
        return ResponseEntity.ok(billingService.getUsage(organizationId));
    }

    // ============ Webhooks ============

    @PostMapping("/webhook/stripe")
    @Operation(summary = "Stripe webhook endpoint")
    public ResponseEntity<Void> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        
        webhookHandler.handleWebhook(payload, sigHeader);
        return ResponseEntity.ok().build();
    }
}
