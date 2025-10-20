package team.five.evstationbasedrentalsystem.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Account status enumeration")
public enum AccountStatus {
    @Schema(description = "Account is active and can be used normally")
    ACTIVE,

    @Schema(description = "Account is inactive and cannot be used")
    INACTIVE,

    @Schema(description = "Account is verified and has completed verification process")
    VERIFIED
}
