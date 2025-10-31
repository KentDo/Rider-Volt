package team.five.evstationbasedrentalsystem.dto.request.billing;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "Staff return inspection for a billing")
public class ReturnInspectionRequest {
    @Schema(description = "Final image after vehicle is returned")
    private MultipartFile finalImage;

    @PositiveOrZero
    @Schema(description = "Penalty cost if any; 0 or omit if none", example = "150000")
    private Double penaltyCost;

    @Schema(description = "Optional note to renter about the penalty or inspection findings", example = "Xe trầy xước nhẹ cánh trái")
    private String note;
}
