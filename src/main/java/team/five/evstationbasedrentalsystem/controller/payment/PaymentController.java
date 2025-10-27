package team.five.evstationbasedrentalsystem.controller.payment;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.payment.CreatePaymentLinkRequest;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.payment.PayOSPaymentService;
import team.five.evstationbasedrentalsystem.config.PayOSProperties;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.webhooks.WebhookData;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments (PayOS)", description = "Create PayOS payment links and receive webhooks")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PayOSPaymentService payOSPaymentService;
    private final PayOSProperties payOSProperties;

    @PostMapping("/create")
    @Operation(summary = "Create PayOS payment link (RENTER)", description = "Requires renter JWT; provide billingId in body.")
    @PreAuthorize("hasRole('RENTER')")
    public ResponseEntity<PaymentLinkData> createPaymentLink(
            @AuthenticationPrincipal CustomAccountPrincipal principal,
            @Valid @RequestBody CreatePaymentLinkRequest request) {

        PaymentLinkData resp = payOSPaymentService.createPaymentLink(principal.getId(), request.getBillingId());
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/webhook")
    @Operation(summary = "PayOS webhook (public)", description = "On successful payment, record receipt but do not auto-set PAYED.")
    public ResponseEntity<?> webhook(@RequestBody Map<String, Object> payload) {
        try {
            WebhookData data = payOSPaymentService.verifyWebhookPayload(payload);
            Map<String, Object> responseData = new HashMap<>();

            if (data.getOrderCode() != null) {
                responseData.put("orderCode", data.getOrderCode());
                String code = data.getCode();
                boolean isPaid = "00".equalsIgnoreCase(code) || "PAID".equalsIgnoreCase(code);

                String desc = data.getDescription();
                if (desc != null) {
                    responseData.put("desc", desc);
                    if (desc.toUpperCase().contains("PAID")) isPaid = true;
                }

                if (code != null) responseData.put("code", code);
                if (isPaid) payOSPaymentService.markBillingPaidByOrderCode(data.getOrderCode());
            }

            if (responseData.isEmpty()) {
                responseData.put("code", data.getCode());
                responseData.put("desc", data.getDescription());
            }

            return ResponseEntity.ok(Map.of(
                    "status", "ok",
                    "note", "Payment recorded; awaiting staff approval",
                    "data", responseData
            ));
        } catch (Exception ex) {
            log.warn("Invalid PayOS webhook: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "status", "invalid",
                    "message", ex.getMessage()
            ));
        }
    }

    @GetMapping("/payment/return")
    public ResponseEntity<?> returnUrl(@RequestParam(required = false) Map<String, String> params) {
        return ResponseEntity.ok(Map.of("status", "success", "params", params));
    }

    @GetMapping("/payment/cancel")
    public ResponseEntity<?> cancelUrl(@RequestParam(required = false) Map<String, String> params) {
        return ResponseEntity.ok(Map.of("status", "cancelled", "params", params));
    }

    @PostMapping("/mock/mark-paid")
    @PreAuthorize("hasRole('RENTER')")
    public ResponseEntity<?> mockMarkPaid(
            @AuthenticationPrincipal CustomAccountPrincipal principal,
            @RequestParam("billingId") long billingId) {
        if (!Boolean.TRUE.equals(payOSProperties.isMockEnabled())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Mock mode is disabled"));
        }
        payOSPaymentService.markBillingPaidByOrderCode(billingId);
        return ResponseEntity.ok(Map.of(
                "status", "RECEIVED",
                "note", "Awaiting staff approval",
                "billingId", billingId
        ));
    }
}
