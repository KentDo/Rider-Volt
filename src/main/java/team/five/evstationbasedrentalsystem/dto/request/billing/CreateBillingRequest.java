package team.five.evstationbasedrentalsystem.dto.request.billing;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.Instant;

@Data
public class CreateBillingRequest {
    @NotNull
    private Long vehicleId;

    @NotNull
    private Integer rentedDay;

    @NotNull
    private Instant startTime;

    @NotNull
    private Instant endTime;

    private String preImage;
}
