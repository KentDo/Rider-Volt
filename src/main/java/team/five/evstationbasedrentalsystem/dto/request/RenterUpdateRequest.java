package team.five.evstationbasedrentalsystem.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenterUpdateRequest {

    @Pattern(regexp = "^\\+?\\d{7,15}$", message = "Invalid phone number format") // ✅ Simplified regex: allows optional + and 7-15 digits
    private String phone;

    // Allow null for partial update; when present enforce size
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters") // ✅ Changed from @NotBlank to @Size for partial updates
    private String name;

    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;
}
