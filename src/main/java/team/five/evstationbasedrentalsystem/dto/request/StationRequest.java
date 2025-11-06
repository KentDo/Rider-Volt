package team.five.evstationbasedrentalsystem.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class StationRequest {
    @NotBlank(message = "Station name is required")
    @Size(min = 3, max = 100, message = "Station name must be between 3 and 100 characters") // ✅ Added validation
    private String name;

    @NotBlank(message = "Address is required")
    @Size(min = 5, max = 255, message = "Address must be between 5 and 255 characters") // ✅ Added validation
    private String address;

    @NotNull(message = "Staff ID is required")
    @Positive(message = "Staff ID must be positive") // ✅ Added validation
    private Long staffId;
}
