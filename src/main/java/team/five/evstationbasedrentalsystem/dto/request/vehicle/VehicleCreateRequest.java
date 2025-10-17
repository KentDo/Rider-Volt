package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class VehicleCreateRequest {
    @NotBlank(message = "Vehicle code is required")
    private String code;

    @NotNull(message = "Model ID is required")
    private Long modelId;

    @PositiveOrZero(message = "Price per day must be positive or zero")
    private BigDecimal pricePerDay;

    private String photoUrl;
}
