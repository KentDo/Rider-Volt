package team.five.evstationbasedrentalsystem.dto.request.login;

import lombok.Data;

@Data
public class AdminLoginRequest {
    private String email;
    private String password;
    private String recaptchaToken;
}
