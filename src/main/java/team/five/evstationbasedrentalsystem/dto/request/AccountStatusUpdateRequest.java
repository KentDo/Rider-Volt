package team.five.evstationbasedrentalsystem.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;

@Data
@Schema(description = "Request to update account status")
public class AccountStatusUpdateRequest {
    @NotNull(message = "Account status is required")
    @Schema(
        description = "New status for the account",
        example = "ACTIVE",
        allowableValues = {"ACTIVE", "INACTIVE", "VERIFIED"},
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private AccountStatus status;
}
