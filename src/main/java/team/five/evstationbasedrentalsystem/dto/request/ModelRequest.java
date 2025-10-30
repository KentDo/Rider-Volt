package team.five.evstationbasedrentalsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.enums.ModelType;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModelRequest {

    @NotBlank(message = "Model name is required")
    private String name;

    @NotNull(message = "Price per day is required")
    @Positive(message = "Price per day must be positive")
    private BigDecimal pricePerDay;

    @NotBlank(message = "Photo URL is required")
    private String photoUrl;

    @NotNull(message = "Vehicle type is required") // ✅ Sửa dòng này
    private ModelType type;
}
