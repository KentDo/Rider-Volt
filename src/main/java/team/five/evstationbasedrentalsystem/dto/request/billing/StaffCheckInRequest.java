package team.five.evstationbasedrentalsystem.dto.request.billing;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Optional data for staff check-in")
public class StaffCheckInRequest {
    @Schema(description = "Pre image captured at pickup (optional)", example = "https://example.com/pre.jpg")
    private String preImage;
}
