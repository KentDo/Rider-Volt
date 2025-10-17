package team.five.evstationbasedrentalsystem.dto.request.billing;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.Instant;

@Data
public class CreateBillingRequest {
    @NotNull
    private Long renterId;

    @NotNull
    private Long modelId;

    @NotNull
    private Long stationId;

    @NotNull
    private Instant startDay;

    @NotNull
    private Instant endDay;




}
