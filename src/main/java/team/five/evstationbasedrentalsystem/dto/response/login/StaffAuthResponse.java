package team.five.evstationbasedrentalsystem.dto.response.login;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StaffAuthResponse {
    private String message;
    private String accessToken;
    private String staffName;
    private Long staffId;
    private Long stationId;
}
