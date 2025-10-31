package team.five.evstationbasedrentalsystem.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;

@Data
@NoArgsConstructor
@Schema(description = "Renter information response without sensitive data")
public class RenterInfoResponse {
    @Schema(description = "Account unique identifier", example = "1")
    private Long id;

    @Schema(description = "Account email address", example = "user@example.com")
    private String email;

    @Schema(description = "Account holder's full name", example = "Nguyen Van A")
    private String name;

    @Schema(description = "Account holder's phone number", example = "0123456789")
    private String phone;

    @Schema(description = "Account avatar image URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "CCCD document URL", example = "https://example.com/cccd.jpg")
    private String cccdUrl;

    @Schema(description = "GPLX document URL", example = "https://example.com/gplx.jpg")
    private String gplxUrl;

    @Schema(
        description = "Account status",
        example = "ACTIVE",
        allowableValues = {"ACTIVE", "INACTIVE", "VERIFIED"}
    )
    private AccountStatus status;

    @Schema(description = "Phone verification status", example = "true")
    private boolean phoneVerified;

    @Schema(description = "Risk score of the renter", example = "0")
    private int riskScore;

    public RenterInfoResponse(Account account) {
        this.id = account.getId();
        this.email = account.getEmail();
        this.name = account.getName();
        this.phone = account.getPhone();
        this.avatar = account.getAvatar();
        this.cccdUrl = account.getCccdUrl();
        this.gplxUrl = account.getGplxUrl();
        this.status = account.getStatus();
        this.phoneVerified = account.isPhoneVerified();
        this.riskScore = account.getRiskScore();
    }
}
