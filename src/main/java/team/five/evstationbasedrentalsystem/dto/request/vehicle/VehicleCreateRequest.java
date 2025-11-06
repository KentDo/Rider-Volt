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

    @PositiveOrZero(message = "Price per day must be positive or zero")
    @Digits(integer = 12, fraction = 2, message = "Price format invalid (max 12 integer digits and 2 decimals)") // ✅ Added validation
    private BigDecimal pricePerDay;

    @Size(max = 255, message = "Photo URL too long (max 255 characters)") // ✅ Added validation
    @Pattern(regexp = "^(http|https)://.*$", message = "Photo URL must start with http:// or https://") // ✅ Added validation
    private String photoUrl;

    // ✅ Thêm thuộc tính pin hiện tại
    @Min(value = 0, message = "Current pin must be between 0 and 100")
    @Max(value = 100, message = "Current pin must be between 0 and 100")
    private Short currentPin = 100;
}
