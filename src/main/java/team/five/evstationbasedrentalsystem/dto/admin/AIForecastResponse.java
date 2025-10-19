package team.five.evstationbasedrentalsystem.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for AI-driven demand forecast
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AIForecastResponse {
    private String forecastPeriod;
    private List<StationDemandForecast> stationForecasts;
    private List<String> fleetExpansionSuggestions;
    private PeakHourAnalysis peakHourAnalysis;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StationDemandForecast {
        private Long stationId;
        private String stationName;
        private Double predictedDemandIncrease;
        private Integer suggestedAdditionalVehicles;
        private String reasoning;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PeakHourAnalysis {
        private List<String> peakHours;
        private List<String> lowDemandHours;
        private String redistributionSuggestion;
    }
}

