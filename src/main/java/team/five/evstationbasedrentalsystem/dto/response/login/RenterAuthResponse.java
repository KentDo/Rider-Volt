package team.five.evstationbasedrentalsystem.dto.response.login;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RenterAuthResponse {
    private String message;
    private String accessToken;
    private String refreshToken;
    private String renterName;
    private String status;
}
