package team.five.evstationbasedrentalsystem.dto.response.login;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminAuthResponse {
    private String message;
    private String accessToken;
    private String refreshToken;
    private String adminName;
    private Long adminId;
}
