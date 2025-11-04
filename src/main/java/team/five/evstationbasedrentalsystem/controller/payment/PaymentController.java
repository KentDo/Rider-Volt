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
import team.five.evstationbasedrentalsystem.dto.response.payment.PaymentLinkResponse;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.payment.PayOSPaymentService;
import vn.payos.model.webhooks.WebhookData;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments (PayOS)", description = "Create PayOS payment links and receive webhooks")
public class PaymentController {
    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PayOSPaymentService payOSPaymentService;
    private final team.five.evstationbasedrentalsystem.config.PayOSProperties payOSProperties;

    @PostMapping("/create")
    @Operation(summary = "Create PayOS payment link (RENTER)", description = "Requires renter JWT; provide billingId in body. Returns PayOS checkout payload with expiration time (1 minute from creation).")
    @PreAuthorize("hasRole('RENTER')")
    public ResponseEntity<PaymentLinkResponse> createPaymentLink(
            @AuthenticationPrincipal CustomAccountPrincipal principal,
            @Valid @RequestBody CreatePaymentLinkRequest request) {
        PaymentLinkResponse resp = payOSPaymentService.createPaymentLink(principal.getId(), request.getBillingId());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/current/{billingId}")
    @Operation(summary = "Get current payment link (RENTER)", description = "Lấy payment link hiện tại nếu chưa hết hạn. Trả về lỗi nếu không có payment link hoặc đã hết hạn.")
    @PreAuthorize("hasRole('RENTER')")
    public ResponseEntity<PaymentLinkResponse> getCurrentPaymentLink(
            @AuthenticationPrincipal CustomAccountPrincipal principal,
            @PathVariable Long billingId) {
        PaymentLinkResponse resp = payOSPaymentService.getCurrentPaymentLink(principal.getId(), billingId);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/webhook")
    @Operation(summary = "PayOS webhook (public)", description = "On successful payment (code=00 or status=PAID), record receipt but DO NOT set PAYED automatically. Staff must approve via /api/staff/billings/{id}/approve-payment." )
    public ResponseEntity<?> webhook(@RequestBody Map<String, Object> payload) {
        try {
            WebhookData data = payOSPaymentService.verifyWebhookPayload(payload);
            Map<String, Object> responseData = new java.util.HashMap<>();
            if (data.getOrderCode() != null) {
                responseData.put("orderCode", data.getOrderCode());
                String code = data.getCode();
                boolean isPaid = "00".equalsIgnoreCase(code) || "PAID".equalsIgnoreCase(code);
                if (!isPaid) {
                    // PayOS may use desc for textual status
                    String desc = data.getDesc();
                    isPaid = desc != null && desc.toUpperCase().contains("PAID");
                    if (desc != null) {
                        responseData.put("desc", desc);
                    }
                }
                if (code != null) {
                    responseData.put("code", code);
                }
                if (isPaid) {
                    payOSPaymentService.markBillingPaidByOrderCode(data.getOrderCode());
                }
            }
            if (responseData.isEmpty()) {
                responseData.put("code", data.getCode());
                responseData.put("desc", data.getDesc());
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
    @Operation(summary = "Payment return (public)", description = "Read PayOS redirect query params for success")
    public ResponseEntity<?> returnUrl(@RequestParam(required = false) Map<String, String> params) {
        return ResponseEntity.ok(Map.of("status", "success", "params", params));
    }

    @GetMapping("/payment/cancel")
    @Operation(summary = "Payment cancel (public)", description = "Read PayOS redirect query params for cancel")
    public ResponseEntity<?> cancelUrl(@RequestParam(required = false) Map<String, String> params) {
        return ResponseEntity.ok(Map.of("status", "cancelled", "params", params));
    }

    @PostMapping("/mock/mark-paid")
    @PreAuthorize("hasRole('RENTER')")
    @Operation(summary = "Mock: record payment received (no auto-PAYED)", description = "For local testing when mock mode is on; simulates successful payment receipt. Staff must approve to set PAYED.")
    public ResponseEntity<?> mockMarkPaid(@AuthenticationPrincipal CustomAccountPrincipal principal,
                                          @RequestParam("billingId") long billingId) {
        if (!Boolean.TRUE.equals(payOSProperties.isMockEnabled())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Mock mode is disabled"));
        }
        // Optional: we could validate that the billing belongs to the renter; the service already validates in create flow.
        payOSPaymentService.markBillingPaidByOrderCode(billingId);
        return ResponseEntity.ok(Map.of("status", "RECEIVED", "note", "Awaiting staff approval to become PAYED", "billingId", billingId));
    }
}