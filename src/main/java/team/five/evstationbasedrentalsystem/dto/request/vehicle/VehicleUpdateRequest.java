package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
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

    private String vehicleType;

    private String licensePlate;

    @PositiveOrZero(message = "Battery level must be positive or zero")
    private Integer batteryLevel;

    @PositiveOrZero(message = "Price per day must be positive or zero")
    private BigDecimal pricePerDay;

    private String photoUrl;
}
