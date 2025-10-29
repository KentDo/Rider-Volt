package team.five.evstationbasedrentalsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.enums.ModelType;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelAvailabilityResponse {
    private Long id;
    private String name;
    private BigDecimal pricePerDay;
    private String photoUrl;
    private ModelType type;
    private Long availableCount;
}
