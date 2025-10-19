package team.five.evstationbasedrentalsystem.dto.request.billing;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request to update billing final image")
public class BillingFinalImageUpdateRequest {
    @NotBlank(message = "Final image URL is required")
    @Schema(
        description = "Final image URL taken after returning the vehicle",
        example = "https://example.com/final-image.jpg",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String finalImage;
}
