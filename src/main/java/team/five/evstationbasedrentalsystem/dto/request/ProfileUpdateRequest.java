package team.five.evstationbasedrentalsystem.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileUpdateRequest {
    @Schema(description = "Họ và tên người dùng", example = "Nguyen Van A")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters") // ✅ Added validation (allows null for partial updates)
    private String fullName;

    @Schema(description = "Email liên hệ", example = "a@example.com")
    @Email(message = "Invalid email format") // ✅ Added validation (allows null)
    @Size(max = 150, message = "Email must be at most 150 characters")
    private String email;

    @Schema(description = "Số điện thoại định dạng quốc tế hoặc nội địa", example = "+84123456789")
    @Pattern(regexp = "^(\\+84|0)\\d{9}$", message = "Invalid Vietnamese phone number") // ✅ Improved regex (use \d)
    @Size(max = 15, message = "Phone must be at most 15 characters")
    private String phone;

    @Schema(description = "Số CCCD/CMND", example = "012345678901")
    @Size(max = 20, message = "National ID must be at most 20 characters") // ✅ Added validation (allows null)
    private String nationalId;

    @Schema(description = "Số giấy phép lái xe", example = "B2-123456")
    @Size(max = 50, message = "Driver license must be at most 50 characters") // ✅ Added validation (allows null)
    private String driverLicense;
}
