package team.five.evstationbasedrentalsystem.dto.request.billing;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "Request to update billing final image")
public class BillingFinalImageUpdateRequest {
    @Schema(
        description = "Final image taken after returning the vehicle",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private MultipartFile finalImage;
}
