package team.five.evstationbasedrentalsystem.dto.request.billing;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "Request to update billing pre-image")
public class BillingPreImageUpdateRequest {
    @Schema(
        description = "Pre-image taken before taking the vehicle",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private MultipartFile preImage;
}
