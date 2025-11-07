package team.five.evstationbasedrentalsystem.service.payment;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import team.five.evstationbasedrentalsystem.config.PayOSProperties;
import team.five.evstationbasedrentalsystem.dto.response.payment.PaymentLinkResponse;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;
import team.five.evstationbasedrentalsystem.service.VehicleLockService;
import team.five.evstationbasedrentalsystem.service.payment.PaymentLinkCache;
import team.five.evstationbasedrentalsystem.service.payment.PaymentLinkCache.CachedPaymentLink;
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
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PayOSPaymentService {
    private static final Logger log = LoggerFactory.getLogger(PayOSPaymentService.class);
    private static final String PAYOS_WEB_BASE_URL = "https://pay.payos.vn/web/";
    private final PayOSProperties properties;
    private final BillingRepository billingRepository;
    private final VehicleLockService vehicleLockService;
    private final VehicleRepository vehicleRepository;
    private final PaymentLinkCache paymentLinkCache;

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

        // Kiểm tra xem có payment link nào đang active không
        if (billing.getCurrentOrderCode() != null && billing.getPaymentExpiredAt() != null) {
            Instant now = Instant.now();
            if (billing.getPaymentExpiredAt().isAfter(now)) {
                // Chuyển đổi thời gian về timezone Việt Nam để hiển thị
                ZonedDateTime vietnamExpiry = billing.getPaymentExpiredAt().atZone(ZoneId.of("Asia/Ho_Chi_Minh"));
                throw new IllegalStateException("Payment link is still active. Please wait until " +
                    vietnamExpiry.toString() + " (Vietnam time) before creating a new one.");
            }
        }

        // Lock xe cho billing trong 1 phút để tránh race condition
        Vehicle reservedVehicle = billing.getVehicle();

        if (reservedVehicle == null && billing.getModelId() != null && billing.getStationId() != null) {
            try {
                // Lock xe trong 1 phút (cùng thời gian với payment expiry)
                reservedVehicle = vehicleLockService.lockVehicleForBilling(
                        billing.getStationId(), billing.getModelId(), billingId, 180); // 60 seconds = 1 minute
                log.info("Vehicle locked for billing {}: vehicleId={}, code={}",
                        billingId, reservedVehicle.getId(), reservedVehicle.getCode());
            } catch (Exception e) {
                log.error("Failed to lock vehicle for billing {}: {}", billingId, e.getMessage());
                throw new IllegalStateException("No available vehicle found for the requested station and model: " + e.getMessage());
            }
        }

        ensureTotalPricePresent(billing);

        // Create unique orderCode using billing ID + current timestamp to allow recreating payment
        // Format: billingId + last 5 digits of current timestamp (e.g., 123_45678)
        long timestamp = System.currentTimeMillis() % 100000; // Last 5 digits
        long orderCode = Long.parseLong(billing.getId() + "" + String.format("%05d", timestamp));

        long amount = ensureMinimumAmount(billing.getTotalPrice());
        BigDecimal amountDecimal = BigDecimal.valueOf(amount);

        // Use Vietnam timezone for expiredAt
        ZonedDateTime vietnamTime = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        Instant expiredAt = vietnamTime.plus(Duration.ofMinutes(3)).toInstant();

        if (reservedVehicle != null) {
            if (billing.getVehicle() == null) {
                billing.setVehicle(reservedVehicle);
            }
            billing.setLockExpiredAt(expiredAt);
        }

        if (isMockMode()) {
            log.warn("PayOS is disabled; returning MOCK payment link for billing {}", billingId);
            CreatePaymentLinkResponse mockResponse = CreatePaymentLinkResponse.builder()
                    .orderCode(orderCode)
                    .amount(amount)
                    .description("Mock payment link for billing #" + billingId)
                    .status(PaymentLinkStatus.PENDING)
                    .paymentLinkId("MOCK-" + orderCode)
                    .checkoutUrl("https://example.com/mock-checkout?orderCode=" + orderCode)
                    .qrCode("https://api.qrserver.com/v1/create-qr-code/?size=220x220&data=mock-" + orderCode)
                    .currency("VND")
                    .build();

            // Lưu thông tin payment link vào database
            billing.setCurrentOrderCode(orderCode);
            billing.setPaymentExpiredAt(expiredAt);
            billingRepository.save(billing);

            String checkoutUrl = buildCheckoutUrl(mockResponse.getPaymentLinkId(), orderCode, mockResponse.getCheckoutUrl());
            String qrCode = resolveQrCode(mockResponse.getQrCode(), orderCode);
            paymentLinkCache.put(billingId, new CachedPaymentLink(orderCode, mockResponse.getPaymentLinkId(), checkoutUrl, qrCode, expiredAt));

            String vehicleInfo = reservedVehicle != null ?
                String.format("Vehicle ID: %d, Code: %s", reservedVehicle.getId(), reservedVehicle.getCode()) : null;

            PaymentLinkResponse response = PaymentLinkResponse.fromPayOSResponse(mockResponse, expiredAt, vehicleInfo);
            response.setCheckoutUrl(checkoutUrl);
            response.setQrCode(qrCode);
            applyReservedVehicle(response, reservedVehicle);
            return response;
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

            // Lưu thông tin payment link vào database
            billing.setCurrentOrderCode(orderCode);
            billing.setPaymentExpiredAt(expiredAt);
            billingRepository.save(billing);

            String vehicleInfo = reservedVehicle != null ?
                String.format("Vehicle ID: %d, Code: %s", reservedVehicle.getId(), reservedVehicle.getCode()) : null;

            String checkoutUrl = buildCheckoutUrl(response.getPaymentLinkId(), orderCode, response.getCheckoutUrl());
            String qrCode = resolveQrCode(response.getQrCode(), orderCode);
            paymentLinkCache.put(billingId, new CachedPaymentLink(orderCode, response.getPaymentLinkId(), checkoutUrl, qrCode, expiredAt));

            PaymentLinkResponse result = PaymentLinkResponse.fromPayOSResponse(response, expiredAt, vehicleInfo);
            result.setCheckoutUrl(checkoutUrl);
            result.setQrCode(qrCode);
            applyReservedVehicle(result, reservedVehicle);
            return result;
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

    private CachedPaymentLink refreshPaymentLinkCache(Billing billing) {
        if (isMockMode()) {
            return paymentLinkCache.get(billing.getId());
        }
        Long orderCode = billing.getCurrentOrderCode();
        if (orderCode == null) {
            return null;
        }
        try {
            PayOS client = getClient();
            var paymentLink = client.paymentRequests().get(orderCode);
            if (paymentLink == null) {
                return null;
            }
            String paymentLinkId = paymentLink.getId();
            String checkoutUrl = buildCheckoutUrl(paymentLinkId, orderCode, null);
            CachedPaymentLink cached = new CachedPaymentLink(orderCode, paymentLinkId, checkoutUrl, null, billing.getPaymentExpiredAt());
            paymentLinkCache.put(billing.getId(), cached);
            return cached;
        } catch (Exception ex) {
            log.warn("Unable to refresh PayOS metadata for billing {}: {}", billing.getId(), ex.getMessage());
            return paymentLinkCache.get(billing.getId());
        }
    }

    private String buildCheckoutUrl(String paymentLinkId, Long orderCode, String fallbackUrl) {
        if (StringUtils.hasText(paymentLinkId)) {
            return PAYOS_WEB_BASE_URL + paymentLinkId.trim();
        }
        if (StringUtils.hasText(fallbackUrl)) {
            return fallbackUrl.trim();
        }
        if (orderCode != null) {
            return PAYOS_WEB_BASE_URL + orderCode;
        }
        return null;
    }

    private String resolveQrCode(String qrCode, Long orderCode) {
        if (StringUtils.hasText(qrCode)) {
            return qrCode.trim();
        }
        return buildLegacyQrFallback(orderCode);
    }

    private String buildLegacyQrFallback(Long orderCode) {
        return orderCode != null
                ? "https://img.vietqr.io/image/970415-0363046990-compact.jpg?addInfo=THANHTOAN%20" + orderCode
                : null;
    }

    private void applyReservedVehicle(PaymentLinkResponse response, Vehicle reservedVehicle) {
        if (response == null || reservedVehicle == null) {
            return;
        }
        String info = String.format("Vehicle ID: %d, Code: %s",
                reservedVehicle.getId(), reservedVehicle.getCode());
        response.setReservedVehicleInfo(info);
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
        // Extract billing ID from orderCode format: billingId + 5-digit timestamp
        // E.g., orderCode 12345678 -> billing ID 123 (remove last 5 digits)
        String orderCodeStr = String.valueOf(orderCode);
        Long billingId;

        if (orderCodeStr.length() > 5) {
            // New format: extract billing ID by removing last 5 digits
            String billingIdStr = orderCodeStr.substring(0, orderCodeStr.length() - 5);
            billingId = Long.parseLong(billingIdStr);
        } else {
            // Old format: orderCode is billing ID (fallback for existing payments)
            billingId = orderCode;
        }

        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found: " + billingId));

        // Option 1: Auto-assign vehicle when payment success (uncomment if needed)
        // if (billing.getVehicle() == null) {
        //     try {
        //         vehicleLockService.unlockAndAssignVehicle(billingId);
        //         billing.setStatus(BillingStatus.PAYED);
        //         billingRepository.save(billing);
        //         log.info("Billing {} auto-assigned vehicle and set to PAYED via webhook", billingId);
        //         return;
        //     } catch (Exception e) {
        //         log.warn("Failed to auto-assign vehicle for billing {}: {}", billingId, e.getMessage());
        //     }
        // }

        // Option 2: Manual approval by staff (current implementation)
        log.info("Billing {} payment received via webhook (orderCode: {}); awaiting staff approval to set PAYED", billingId, orderCode);
    }

    /**
     * Lấy payment link hiện tại nếu chưa hết hạn
     */
    public PaymentLinkResponse getCurrentPaymentLink(Long renterId, Long billingId) {
        Billing billing = billingRepository.findById(billingId)
                .orElseThrow(() -> new ResourceNotFoundException("Billing not found: " + billingId));

        // Kiểm tra quyền sở hữu billing
        if (!billing.getRenter().getId().equals(renterId)) {
            throw new IllegalStateException("You can only access your own billing records");
        }

        // Kiểm tra xem có payment link hiện tại không
        if (billing.getCurrentOrderCode() == null || billing.getPaymentExpiredAt() == null) {
            throw new IllegalStateException("No active payment link found for billing " + billingId);
        }

        // Kiểm tra xem payment link đã hết hạn chưa
        Instant now = Instant.now();
        if (billing.getPaymentExpiredAt().isBefore(now) || billing.getPaymentExpiredAt().equals(now)) {
            throw new IllegalStateException("Payment link has expired at " + billing.getPaymentExpiredAt());
        }

        // Lấy thông tin xe được lock nếu có
        Vehicle reservedVehicle = billing.getVehicle();
        String vehicleInfo = reservedVehicle != null
                ? String.format("Vehicle ID: %d, Code: %s", reservedVehicle.getId(), reservedVehicle.getCode())
                : null;

        CachedPaymentLink cached = paymentLinkCache.get(billingId);
        if (cached != null && cached.getExpiresAt() != null && !cached.getExpiresAt().isAfter(now)) {
            paymentLinkCache.remove(billingId);
            cached = null;
        }
        if (cached == null || cached.getOrderCode() != billing.getCurrentOrderCode()) {
            cached = refreshPaymentLinkCache(billing);
        }

        String paymentLinkId = cached != null ? cached.getPaymentLinkId() : null;
        String checkoutUrl = cached != null ? cached.getCheckoutUrl() : null;
        String qrCodeUrl = cached != null ? cached.getQrCode() : null;

        if (!StringUtils.hasText(checkoutUrl)) {
            checkoutUrl = buildCheckoutUrl(paymentLinkId, billing.getCurrentOrderCode(), null);
        }
        if (!StringUtils.hasText(qrCodeUrl)) {
            qrCodeUrl = resolveQrCode(null, billing.getCurrentOrderCode());
        }

        // Trả về thông tin payment link hiện tại
        if (isMockMode()) {
            // Mock response cho development
            PaymentLinkResponse response = PaymentLinkResponse.builder()
                    .paymentLinkId(paymentLinkId)
                    .orderCode(billing.getCurrentOrderCode())
                    .amount(ensureMinimumAmount(billing.getTotalPrice()))
                    .description("Current payment link for billing #" + billingId)
                    .status(vn.payos.model.v2.paymentRequests.PaymentLinkStatus.PENDING)
                    .checkoutUrl(StringUtils.hasText(checkoutUrl)
                            ? checkoutUrl
                            : "https://example.com/mock-checkout?orderCode=" + billing.getCurrentOrderCode())
                    .qrCode(StringUtils.hasText(qrCodeUrl)
                            ? qrCodeUrl
                            : "https://api.qrserver.com/v1/create-qr-code/?size=220x220&data=mock-" + billing.getCurrentOrderCode())
                    .currency("VND")
                    .expiredAt(billing.getPaymentExpiredAt())
                    .reservedVehicleInfo(vehicleInfo)
                    .build();
            applyReservedVehicle(response, reservedVehicle);
            return response;
        } else {
            // Production mode: tạo response từ thông tin đã lưu
            PaymentLinkResponse response = PaymentLinkResponse.builder()
                    .paymentLinkId(paymentLinkId)
                    .orderCode(billing.getCurrentOrderCode())
                    .amount(ensureMinimumAmount(billing.getTotalPrice()))
                    .description("Thanh toán thuê xe - Billing #" + billingId)
                    .status(vn.payos.model.v2.paymentRequests.PaymentLinkStatus.PENDING)
                    .checkoutUrl(checkoutUrl)
                    .qrCode(qrCodeUrl)
                    .currency("VND")
                    .expiredAt(billing.getPaymentExpiredAt())
                    .reservedVehicleInfo(vehicleInfo)
                    .build();
            applyReservedVehicle(response, reservedVehicle);
            return response;
        }
    }
}
