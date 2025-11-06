// RegisterRequest.java
package team.five.evstationbasedrentalsystem.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Full name is required") // ✅ Added validation
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters") // ✅ Added validation
    private String fullName;

    @NotBlank(message = "Email is required") // ✅ Added validation
    @Email(message = "Invalid email format") // ✅ Added validation
    @Size(max = 150, message = "Email must be at most 150 characters") // ✅ Added validation
    private String email;

    @NotBlank(message = "Password is required") // ✅ Added validation
    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters") // ✅ Added validation
    private String password;

    @NotBlank(message = "Phone is required") // ✅ Added validation
    @Pattern(regexp = "^(\\+84|0)\\d{9}$", message = "Invalid Vietnamese phone number") // ✅ Improved regex (use \d)
    private String phone;

    @NotBlank(message = "Recaptcha token is required") // ✅ Added validation (remove if optional)
    private String recaptchaToken;
}
