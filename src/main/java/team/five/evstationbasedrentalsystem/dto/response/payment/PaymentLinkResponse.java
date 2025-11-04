package team.five.evstationbasedrentalsystem.dto.response.payment;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.payos.model.v2.paymentRequests.CreatePaymentLinkResponse;
import vn.payos.model.v2.paymentRequests.PaymentLinkStatus;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payment link response with expiration information")
public class PaymentLinkResponse {
    
    @Schema(description = "Payment link unique identifier", example = "pl_12345")
    private String paymentLinkId;
    
    @Schema(description = "Order code for tracking", example = "123")
    private Long orderCode;
    
    @Schema(description = "Payment amount in VND", example = "500000")
    private Long amount;
    
    @Schema(description = "Payment description", example = "Payment for billing #123")
    private String description;
    
    @Schema(description = "Payment status", example = "PENDING")
    private PaymentLinkStatus status;
    
    @Schema(description = "Checkout URL for payment", example = "https://checkout.payos.vn/...")
    private String checkoutUrl;
    
    @Schema(description = "QR code URL for payment", example = "https://qr.payos.vn/...")
    private String qrCode;
    
    @Schema(description = "Currency code", example = "VND")
    private String currency;
    
    @Schema(description = "Payment link expiration time (ISO 8601)", example = "2024-12-31T23:59:59+07:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "Asia/Ho_Chi_Minh")
    private Instant expiredAt;
    
    @Schema(description = "Information about locked vehicle", example = "Vehicle ID: 5, Code: 29A-12345")
    private String lockedVehicleInfo;
    
    @Schema(description = "Locked vehicle ID if any", example = "5")
    private Long lockedVehicleId;
    
    @Schema(description = "Locked vehicle code / license plate", example = "29A-12345")
    private String lockedVehicleCode;
    
    @Schema(description = "Locked vehicle model name", example = "VinFast Feliz S")
    private String lockedVehicleModel;
    
    @Schema(description = "Station ID of the locked vehicle", example = "3")
    private Long lockedVehicleStationId;
    
    @Schema(description = "Station name of the locked vehicle", example = "EV Station - Nguyen Trai")
    private String lockedVehicleStationName;

    /**
     * Convert PayOS CreatePaymentLinkResponse to our custom response with expiration info
     */
    public static PaymentLinkResponse fromPayOSResponse(CreatePaymentLinkResponse payOSResponse, Instant expiredAt) {
        return PaymentLinkResponse.builder()
                .paymentLinkId(payOSResponse.getPaymentLinkId())
                .orderCode(payOSResponse.getOrderCode())
                .amount(payOSResponse.getAmount())
                .description(payOSResponse.getDescription())
                .status(payOSResponse.getStatus())
                .checkoutUrl(payOSResponse.getCheckoutUrl())
                .qrCode(payOSResponse.getQrCode())
                .currency(payOSResponse.getCurrency())
                .expiredAt(expiredAt)
                .build();
    }

    /**
     * Convert PayOS CreatePaymentLinkResponse with locked vehicle info
     */
    public static PaymentLinkResponse fromPayOSResponse(CreatePaymentLinkResponse payOSResponse, Instant expiredAt, String lockedVehicleInfo) {
        return PaymentLinkResponse.builder()
                .paymentLinkId(payOSResponse.getPaymentLinkId())
                .orderCode(payOSResponse.getOrderCode())
                .amount(payOSResponse.getAmount())
                .description(payOSResponse.getDescription())
                .status(payOSResponse.getStatus())
                .checkoutUrl(payOSResponse.getCheckoutUrl())
                .qrCode(payOSResponse.getQrCode())
                .currency(payOSResponse.getCurrency())
                .expiredAt(expiredAt)
                .lockedVehicleInfo(lockedVehicleInfo)
                .build();
    }
}
