package team.five.evstationbasedrentalsystem.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "Request to update account status")
public class AccountStatusUpdateRequest {
    @NotNull(message = "Account status is required")
    @Pattern(regexp = "^(ACTIVE|INACTIVE|VERIFIED)$", message = "Status must be one of: ACTIVE, INACTIVE, VERIFIED")
    @Schema(
        description = "New status for the account",
        example = "ACTIVE",
        allowableValues = {"ACTIVE", "INACTIVE", "VERIFIED"},
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String status;
}
