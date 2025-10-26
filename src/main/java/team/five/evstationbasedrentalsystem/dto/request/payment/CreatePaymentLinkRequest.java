package team.five.evstationbasedrentalsystem.dto.request.payment;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePaymentLinkRequest {
    @NotNull
    private Long billingId;
}
