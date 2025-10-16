// LoginRequest.java
package team.five.evstationbasedrentalsystem.dto.request;
import lombok.Data;
@Data
public class LoginRequest {
    private String email;
    private String password;
    private String recaptchaToken;

}
