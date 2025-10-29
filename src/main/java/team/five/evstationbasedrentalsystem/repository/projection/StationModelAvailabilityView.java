package team.five.evstationbasedrentalsystem.repository.projection;

import java.math.BigDecimal;
import team.five.evstationbasedrentalsystem.enums.ModelType;

public interface StationModelAvailabilityView {
    Long getModelId();

    String getModelName();

    BigDecimal getPricePerDay();

    String getPhotoUrl();

    ModelType getModelType();

    Long getAvailableCount();
}
