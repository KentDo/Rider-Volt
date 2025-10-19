package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;

@Data
@Schema(description = "Request to update vehicle status")
public class VehicleStatusUpdateRequest {
    @NotNull(message = "Vehicle status is required")
    @Schema(
        description = "New status for the vehicle",
        example = "AVAILABLE",
        allowableValues = {"AVAILABLE", "RENTED", "MAINTENANCE", "RESERVED"},
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private VehicleStatus status;
}
