package team.five.evstationbasedrentalsystem.dto.request.billing;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateBillingRequest {
    @NotNull
    private Long modelId;

    @NotNull
    private Long stationId;

    @NotNull
    private LocalDate plannedStartDate;

    @NotNull
    private LocalDate plannedEndDate;
}
