package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleUpdateRequest {

    @NotBlank(message = "Vehicle code is required")
    @Size(min = 3, max = 50, message = "Vehicle code must be between 3 and 50 characters") // ✅ Added validation
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "Vehicle code must contain only letters, numbers or dashes") // ✅ Added validation
    private String code; // Biển số

    @Positive(message = "Station ID must be positive")
    private Long stationId; // ID trạm mới (có thể null nếu không đổi)

    @Min(value = 0, message = "Current pin must be between 0 and 100")
    @Max(value = 100, message = "Current pin must be between 0 and 100")
    private Short currentPin; // Mức pin hiện tại
}
