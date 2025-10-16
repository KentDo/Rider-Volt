package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleStatusUpdateRequest {
    @NotBlank(message = "Status is required")
    private String status;
}
