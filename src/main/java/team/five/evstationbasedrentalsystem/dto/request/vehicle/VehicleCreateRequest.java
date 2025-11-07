package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class VehicleCreateRequest {
    @NotBlank(message = "Vehicle code is required")
    @Size(min = 3, max = 50, message = "Vehicle code must be between 3 and 50 characters") // ✅ Added validation
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "Vehicle code must contain only letters, numbers or dashes") // ✅ Added validation
    private String code;

    @NotNull(message = "Model ID is required")
    @Positive(message = "Model ID must be positive") // ✅ Added validation
    private Long modelId;




    // ✅ Thêm thuộc tính pin hiện tại
    @Min(value = 0, message = "Current pin must be between 0 and 100")
    @Max(value = 100, message = "Current pin must be between 0 and 100")
    private Short currentPin = 100;
}
