package team.five.evstationbasedrentalsystem.dto.request.billing;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request to update billing pre-image")
public class BillingPreImageUpdateRequest {
    @NotBlank(message = "Pre image URL is required")
    @Schema(
        description = "Pre-image URL taken before taking the vehicle",
        example = "https://example.com/pre-image.jpg",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String preImage;
}
