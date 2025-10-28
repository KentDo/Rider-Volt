package team.five.evstationbasedrentalsystem.repository.projection;

import java.math.BigDecimal;

public interface StationModelAvailabilityView {
    Long getModelId();

    String getModelName();

    BigDecimal getPricePerDay();

    String getPhotoUrl();

    Long getAvailableCount();
}
