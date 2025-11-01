package team.five.evstationbasedrentalsystem.service.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.dto.admin.AIForecastResponse;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
import team.five.evstationbasedrentalsystem.repository.StationRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AIForecastService {

    private final BillingRepository billingRepository;
    private final StationRepository stationRepository;
    private final VehicleRepository vehicleRepository;

    @Transactional(readOnly = true)
    public AIForecastResponse suggestFleetExpansion() {
        List<Station> stations = stationRepository.findAll();
        List<AIForecastResponse.StationDemandForecast> stationForecasts = new ArrayList<>();

        Instant now = Instant.now();
        Instant thirtyDaysAgo = now.minus(30, ChronoUnit.DAYS);
        Instant sixtyDaysAgo = now.minus(60, ChronoUnit.DAYS);

        for (Station s : stations) {
            // Số lượt thuê trong 30 ngày gần nhất
            long recentRentals = billingRepository.countRecentBookings(s, thirtyDaysAgo);
            // Số lượt thuê trong 30–60 ngày trước đó
            long previousRentals = billingRepository.countRecentBookings(s, sixtyDaysAgo) - recentRentals;
            if (previousRentals < 0) previousRentals = 0;

            // Tính % tăng trưởng thực tế
            double predictedIncrease;
            if (previousRentals == 0 && recentRentals > 0) {
                predictedIncrease = 100.0; // tăng mạnh nếu tháng trước không có lượt nào
            } else if (previousRentals == 0 && recentRentals == 0) {
                predictedIncrease = 0.0;
            } else {
                predictedIncrease = ((double) (recentRentals - previousRentals) / (previousRentals + 1)) * 100.0;
            }

            // Xe cần thêm (1 xe cho mỗi 10 lượt thuê, min 1 nếu có thuê)
            int suggestedAdd = recentRentals > 0
                    ? (int) Math.ceil(recentRentals / 10.0)
                    : 0;

            String reasoning = String.format(
                    "Trong 30 ngày gần đây có %d lượt thuê (so với %d lượt trong tháng trước).",
                    recentRentals, previousRentals
            );

            stationForecasts.add(AIForecastResponse.StationDemandForecast.builder()
                    .stationId(s.getId())
                    .stationName(s.getName())
                    .predictedDemandIncrease(Math.max(predictedIncrease, 0))
                    .suggestedAdditionalVehicles(suggestedAdd)
                    .reasoning(reasoning)
                    .build());
        }

        AIForecastResponse.PeakHourAnalysis peak = analyzePeakHours();

        List<String> suggestions = List.of(
                "Tăng cường thêm xe tại các trạm có tăng trưởng > 20%.",
                "Giảm số xe nhàn rỗi ở các trạm có nhu cầu thấp (0 lượt thuê).",
                "Theo dõi giờ cao điểm để bố trí bảo trì hợp lý."
        );

        return AIForecastResponse.builder()
                .forecastPeriod("Next 30 days (AI-based on real billings)")
                .stationForecasts(stationForecasts)
                .fleetExpansionSuggestions(suggestions)
                .peakHourAnalysis(peak)
                .build();
    }

    public AIForecastResponse.PeakHourAnalysis analyzePeakHours() {
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        List<Object[]> results = billingRepository.countBookingsByHour(thirtyDaysAgo);

        Map<Integer, Long> hourCounts = new LinkedHashMap<>();
        for (Object[] row : results) {
            Integer hour = ((Number) row[0]).intValue();
            Long count = ((Number) row[1]).longValue();
            hourCounts.put(hour, count);
        }

        if (hourCounts.isEmpty()) {
            return AIForecastResponse.PeakHourAnalysis.builder()
                    .peakHours(List.of())
                    .lowDemandHours(List.of())
                    .redistributionSuggestion("Không có dữ liệu trong 30 ngày qua để phân tích giờ cao điểm.")
                    .build();
        }

        List<String> peakHours = hourCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .limit(3)
                .map(e -> String.format("%02d:00-%02d:00", e.getKey(), e.getKey() + 1))
                .toList();

        List<String> lowDemandHours = hourCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue())
                .limit(3)
                .map(e -> String.format("%02d:00-%02d:00", e.getKey(), e.getKey() + 1))
                .toList();

        return AIForecastResponse.PeakHourAnalysis.builder()
                .peakHours(peakHours)
                .lowDemandHours(lowDemandHours)
                .redistributionSuggestion(
                        "Tăng xe sẵn có trong khung " + String.join(", ", peakHours) +
                                " và giảm bảo trì trong khung " + String.join(", ", lowDemandHours)
                )
                .build();
    }
}
