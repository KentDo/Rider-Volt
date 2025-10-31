package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class VehicleUpdateRequest {
    @NotBlank(message = "Vehicle code is required")
    private String code;

    private Long modelId;

    private Long stationId;

    @PositiveOrZero(message = "Price per day must be positive or zero")
    private BigDecimal pricePerDay;

    private String photoUrl;

    // ✅ Cho phép cập nhật mức pin
    @Min(value = 0, message = "Current pin must be between 0 and 100")
    @Max(value = 100, message = "Current pin must be between 0 and 100")
    private Short currentPin;
}
