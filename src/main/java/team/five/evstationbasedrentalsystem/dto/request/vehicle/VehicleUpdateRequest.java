package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleUpdateRequest {

    @NotBlank(message = "Vehicle code is required")
    private String code; // Biển số

    private Long stationId; // ID trạm mới (có thể null nếu không đổi)

    @Min(value = 0, message = "Current pin must be between 0 and 100")
    @Max(value = 100, message = "Current pin must be between 0 and 100")
    private Short currentPin; // Mức pin hiện tại
}
