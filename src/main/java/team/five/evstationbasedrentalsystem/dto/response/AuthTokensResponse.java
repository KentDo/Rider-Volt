package team.five.evstationbasedrentalsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class AuthTokensResponse {
    private String message;
    private String accessToken;
    private String refreshToken;
    private String userName;
}
