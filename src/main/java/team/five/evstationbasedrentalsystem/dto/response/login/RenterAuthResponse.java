package team.five.evstationbasedrentalsystem.dto.response.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;

@Data
@AllArgsConstructor
public class RenterAuthResponse {
    private String message;
    private String accessToken;
    private String refreshToken;
    private String renterName;
    private AccountStatus status;
}
