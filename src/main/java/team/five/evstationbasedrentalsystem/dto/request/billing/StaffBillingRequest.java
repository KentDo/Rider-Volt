package team.five.evstationbasedrentalsystem.dto.request.billing;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;

@Data
public class StaffBillingRequest {
    @NotNull
    private BillingStatus status;
    private String finalImage;
}
