package team.five.evstationbasedrentalsystem.dto.response.vehicle;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import team.five.evstationbasedrentalsystem.repository.projection.StationModelAvailabilityView;

@Getter
@RequiredArgsConstructor
public class StationModelAvailabilityResponse {
    private final Long modelId;
    private final String modelName;
    private final BigDecimal pricePerDay;
    private final String photoUrl;
    private final Long availableCount;

    public StationModelAvailabilityResponse(StationModelAvailabilityView view) {
        this(view.getModelId(), view.getModelName(), view.getPricePerDay(), view.getPhotoUrl(), view.getAvailableCount());
    }
}
