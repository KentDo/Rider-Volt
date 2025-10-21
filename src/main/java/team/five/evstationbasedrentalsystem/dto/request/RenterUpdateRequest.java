package team.five.evstationbasedrentalsystem.dto.request;

import lombok.Data;

@Data
public class RenterUpdateRequest {
    private String phone;
    private String name;
    private String password;
    private String recaptchaToken;

}
