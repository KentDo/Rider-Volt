package team.five.evstationbasedrentalsystem.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;

@Data
@NoArgsConstructor
@Schema(description = "Account information response")
public class AccountResponse {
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

    @Schema(description = "Account role", example = "RENTER", allowableValues = {"ADMIN", "STAFF", "RENTER"})
    private AccountRole role;

    @Schema(
        description = "Account status",
        example = "ACTIVE",
        allowableValues = {"ACTIVE", "INACTIVE", "VERIFIED"}
    )
    private AccountStatus status;

    public AccountResponse(Account account) {
        this.id = account.getId();
        this.email = account.getEmail();
        this.name = account.getName();
        this.phone = account.getPhone();
        this.avatar = account.getAvatar();
        this.role = account.getRole();
        this.status = account.getStatus();
    }
}
