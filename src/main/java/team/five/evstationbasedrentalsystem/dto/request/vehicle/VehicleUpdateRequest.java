package team.five.evstationbasedrentalsystem.dto.request.vehicle;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleUpdateRequest {
    @NotBlank(message = "Vehicle code is required")
    private String code;

    private Long modelId;

    private Long stationId;

    private String photoUrl;
}
