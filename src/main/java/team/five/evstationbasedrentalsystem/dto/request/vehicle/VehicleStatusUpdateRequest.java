package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;

@Data
public class VehicleStatusUpdateRequest {
    @NotNull
    private VehicleStatus status;
}
