package team.five.evstationbasedrentalsystem.service.payment;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import team.five.evstationbasedrentalsystem.config.PayOSProperties;
import team.five.evstationbasedrentalsystem.dto.response.payment.PaymentLinkResponse;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.service.VehicleLockService;
import vn.payos.PayOS;
import vn.payos.exception.PayOSException;
import vn.payos.exception.WebhookException;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkRequest;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkItem;
import vn.payos.model.v2.paymentRequests.PaymentLinkStatus;
import vn.payos.model.webhooks.WebhookData;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PayOSPaymentService {
    private static final Logger log = LoggerFactory.getLogger(PayOSPaymentService.class);

    private final PayOSProperties properties;
    private final BillingRepository billingRepository;
    private final VehicleLockService vehicleLockService;
    private final VehicleRepository vehicleRepository;

    private boolean isMockMode() {
        return !properties.isEnabled() && properties.isMockEnabled();
    }

    private PayOS getClient() {
        Assert.isTrue(properties.isEnabled(), "PayOS is disabled");
        Assert.hasText(properties.getClientId(), "PayOS clientId is missing");
        Assert.hasText(properties.getApiKey(), "PayOS apiKey is missing");
        Assert.hasText(properties.getChecksumKey(), "PayOS checksumKey is missing");
        return new PayOS(properties.getClientId(), properties.getApiKey(), properties.getChecksumKey());
    }

    public PaymentLinkResponse createPaymentLink(Long renterId, Long billingId) {
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found: " + billingId));

        if (billing.getRenter() == null || !billing.getRenter().getId().equals(renterId)) {
            throw new ResourceNotFoundException("Billing does not belong to current renter");
        }

        if (billing.getStatus() != BillingStatus.WAITING) {
            throw new IllegalStateException("Billing status must be WAITING to create payment link");
        }

        // ✅ Lock xe cho billing trong 30 giây khi tạo payment link
        if (billing.getVehicle() == null && billing.getModelId() != null && billing.getLockedVehicleId() == null) {
            try {
                // Tìm station từ một xe bất kỳ của model này
                List<Vehicle> vehiclesOfModel = vehicleRepository.findByModelId(billing.getModelId());
                if (!vehiclesOfModel.isEmpty()) {
                    Long stationId = vehiclesOfModel.get(0).getStation().getId();
                    vehicleLockService.lockVehicleForBilling(stationId, billing.getModelId(), billingId, 30);
                }
            } catch (Exception e) {
                log.warn("Failed to lock vehicle for billing {}: {}", billingId, e.getMessage());
                // Tiếp tục tạo payment link ngay cả khi lock thất bại
            }
        }

        ensureTotalPricePresent(billing);

        long orderCode = billing.getId();
        long amount = ensureMinimumAmount(billing.getTotalPrice());
        BigDecimal amountDecimal = BigDecimal.valueOf(amount);
        Instant expiredAt = Instant.now().plus(Duration.ofMinutes(1));

        if (isMockMode()) {
            log.warn("PayOS is disabled; returning MOCK payment link for billing {}", billingId);
            CreatePaymentLinkResponse mockResponse = CreatePaymentLinkResponse.builder()
                    .orderCode(orderCode)
                    .amount(amount)
                    .description("Mock payment link for billing #" + billingId)
                    .status(PaymentLinkStatus.PENDING)
                    .checkoutUrl("https://example.com/mock-checkout?orderCode=" + orderCode)
                    .qrCode("https://api.qrserver.com/v1/create-qr-code/?size=220x220&data=mock-" + orderCode)
                    .currency("VND")
                    .build();
            return PaymentLinkResponse.fromPayOSResponse(mockResponse, expiredAt);
        }

        PayOS client = getClient();
        PaymentLinkItem item = PaymentLinkItem.builder()
                .name("EV Rental Billing #" + billingId)
                .price(amount)
                .quantity(1)
                .build();

        CreatePaymentLinkRequest request = CreatePaymentLinkRequest.builder()
                .orderCode(orderCode)
                .amount(amount)
                .description("Payment for billing #" + billingId)
                .returnUrl(properties.getReturnUrl())
                .cancelUrl(properties.getCancelUrl())
                .expiredAt(expiredAt.getEpochSecond())
                .items(List.of(item))
                .build();

        try {
            CreatePaymentLinkResponse response = client.paymentRequests().create(request);
            log.info("Created PayOS payment link {} for billing {} amount {}", response.getPaymentLinkId(), billingId, amountDecimal);
            return PaymentLinkResponse.fromPayOSResponse(response, expiredAt);
        } catch (PayOSException ex) {
            log.error("Failed to create PayOS payment link for billing {}: {}", billingId, ex.getMessage(), ex);
            throw new IllegalStateException("Không tạo được liên kết thanh toán PayOS: " + ex.getMessage(), ex);
        }
    }

    public WebhookData verifyWebhookPayload(Object payload) {
        if (isMockMode()) {
            return buildMockWebhookData(payload);
        }
        PayOS client = getClient();
        try {
            WebhookData data = client.webhooks().verify(payload);
            if (data == null) {
                throw new IllegalStateException("Webhook payload không hợp lệ (PayOS trả về null)");
            }
            return data;
        } catch (WebhookException ex) {
            log.warn("Webhook verification failed: {}", ex.getMessage());
            throw new IllegalStateException("Webhook không hợp lệ: " + ex.getMessage(), ex);
        }
    }

    private WebhookData buildMockWebhookData(Object payload) {
        if (!(payload instanceof Map<?, ?> map)) {
            return WebhookData.builder().code("MOCK").desc("Unsupported mock payload").build();
        }
        Object dataObj = map.get("data");
        Map<?, ?> dataMap = dataObj instanceof Map<?, ?> dm ? dm : map;
        Long orderCode = parseLong(dataMap.get("orderCode"));
        Long amount = parseLong(dataMap.get("amount"));
        Object statusObj = dataMap.get("status");
        String status = statusObj != null ? statusObj.toString() : "PAID";
        return WebhookData.builder()
                .orderCode(orderCode)
                .amount(amount)
                .code("PAID".equalsIgnoreCase(status) ? "00" : status)
                .desc("Mock webhook payload")
                .paymentLinkId(Objects.toString(dataMap.get("paymentLinkId"), "mock-link"))
                .build();
    }

    private Long parseLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            try {
                return Long.parseLong(str.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private void ensureTotalPricePresent(Billing billing) {
        if (billing.getTotalPrice() != null && billing.getTotalPrice() > 0d) {
            return;
        }
        try {
            int days = billing.getRentedDay() != null ? billing.getRentedDay() : 0;
            if (days <= 0 && billing.getActualPickupAt() != null && billing.getActualReturnAt() != null) {
                long d = java.time.temporal.ChronoUnit.DAYS.between(
                        billing.getActualPickupAt().atZone(java.time.ZoneOffset.UTC).toLocalDate(),
                        billing.getActualReturnAt().atZone(java.time.ZoneOffset.UTC).toLocalDate()
                );
                days = (int) Math.max(1, d);
            }
            if (days <= 0 && billing.getPlannedStartDate() != null && billing.getPlannedEndDate() != null) {
                long d = java.time.temporal.ChronoUnit.DAYS.between(billing.getPlannedStartDate(), billing.getPlannedEndDate());
                days = (int) Math.max(1, d);
            }

            // Lấy model từ vehicle hoặc modelId
            BigDecimal pricePerDay = null;
            if (billing.getVehicle() != null) {
                var model = billing.getVehicle().getModel();
                pricePerDay = model.getPricePerDay();
            } else if (billing.getModelId() != null) {
                // Cần inject ModelRepository để lấy model từ modelId
                log.warn("Cannot compute price for billing {} - vehicle is null and modelId lookup not implemented", billing.getId());
            }

            if (pricePerDay != null) {
                double total = pricePerDay.multiply(BigDecimal.valueOf(Math.max(1, days))).doubleValue();
                billing.setTotalPrice(total);
                billingRepository.save(billing);
            }
        } catch (Exception ex) {
            log.warn("Unable to compute total price for billing {}: {}", billing.getId(), ex.getMessage());
        }
        if (billing.getTotalPrice() == null || billing.getTotalPrice() <= 0d) {
            throw new IllegalStateException("Billing totalPrice is null");
        }
    }

    private long ensureMinimumAmount(Double price) {
        double safePrice = price != null ? price : 0d;
        long amount = Math.round(safePrice);
        if (amount <= 0) {
            amount = 1L;
        }
        return amount;
    }


    public void markBillingPaidByOrderCode(long orderCode) {
        Long billingId = orderCode; // orderCode is billingId in our scheme
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found: " + billingId));

        // New business rule: payment success via gateway DOES NOT auto-set PAYED.
        // It only indicates money received; staff must approve to set PAYED.
        // So we leave status unchanged (likely WAITING) and just log for audit.
        log.info("Billing {} payment received via webhook; awaiting staff approval to set PAYED", billingId);
    }
}
