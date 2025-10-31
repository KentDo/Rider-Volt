package team.five.evstationbasedrentalsystem.dto.request.billing;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "Optional data for staff check-in")
public class StaffCheckInRequest {
    @Schema(description = "Pre image captured at pickup (optional)")
    private MultipartFile preImage;
}
