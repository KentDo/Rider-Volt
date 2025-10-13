package team.five.evstationbasedrentalsystem.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileUpdateRequest {
    @Schema(description = "Họ và tên người dùng", example = "Nguyen Van A")
    private String fullName;

    @Schema(description = "Email liên hệ", example = "a@example.com")
    private String email;

    @Schema(description = "Số điện thoại định dạng quốc tế hoặc nội địa", example = "+84123456789")
    private String phone;

    @Schema(description = "Số CCCD/CMND", example = "012345678901")
    private String nationalId;

    @Schema(description = "Số giấy phép lái xe", example = "B2-123456")
    private String driverLicense;
}
