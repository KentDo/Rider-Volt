package team.five.evstationbasedrentalsystem.service.payment;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class PaymentLinkCache {

    private final ConcurrentMap<Long, CachedPaymentLink> cache = new ConcurrentHashMap<>();

    public CachedPaymentLink get(Long billingId) {
        return cache.get(billingId);
    }

    public void put(Long billingId, CachedPaymentLink metadata) {
        Objects.requireNonNull(billingId, "billingId must not be null");
        Objects.requireNonNull(metadata, "metadata must not be null");
        cache.put(billingId, metadata);
    }

    public void remove(Long billingId) {
        if (billingId != null) {
            cache.remove(billingId);
        }
    }

    public static final class CachedPaymentLink {
        private final long orderCode;
        private final String paymentLinkId;
        private final String checkoutUrl;
        private final String qrCode;
        private final Instant expiresAt;

        public CachedPaymentLink(long orderCode, String paymentLinkId, String checkoutUrl, String qrCode, Instant expiresAt) {
            this.orderCode = orderCode;
            this.paymentLinkId = paymentLinkId;
            this.checkoutUrl = checkoutUrl;
            this.qrCode = qrCode;
            this.expiresAt = expiresAt;
        }

        public long getOrderCode() {
            return orderCode;
        }

        public String getPaymentLinkId() {
            return paymentLinkId;
        }

        public String getCheckoutUrl() {
            return checkoutUrl;
        }

        public String getQrCode() {
            return qrCode;
        }

        public Instant getExpiresAt() {
            return expiresAt;
        }
    }
}
