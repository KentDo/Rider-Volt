package team.five.evstationbasedrentalsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenterUpdateRequest {

    @Pattern(regexp = "^[+]*[(]{0,1}[0-9]{1,4}[)]{0,1}[-\\s\\./0-9]*$", message = "Invalid phone number format")
    private String phone;

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;
}
