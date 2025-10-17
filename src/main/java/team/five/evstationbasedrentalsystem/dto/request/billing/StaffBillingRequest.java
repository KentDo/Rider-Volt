package team.five.evstationbasedrentalsystem.dto.request.billing;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StaffBillingRequest {
    @NotBlank(message = "Final image URL cannot be blank")
    private String finalImage;
}
