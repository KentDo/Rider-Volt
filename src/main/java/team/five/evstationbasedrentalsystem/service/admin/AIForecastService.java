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

/**
 * AI-driven forecast service for demand prediction and fleet optimization
 * This is a placeholder/stub that can be replaced with actual ML models
 */
@Service
@RequiredArgsConstructor
public class AIForecastService {

    private final BillingRepository bookingRepository;
    private final StationRepository stationRepository;
    private final VehicleRepository vehicleRepository;

    /**
     * Generate AI-driven fleet expansion suggestions
     * TODO: Integrate with actual ML model or external AI service
     */
    @Transactional(readOnly = true)
    public AIForecastResponse suggestFleetExpansion() {
        List<Station> stations = stationRepository.findAll();
        List<AIForecastResponse.StationDemandForecast> stationForecasts = new ArrayList<>();

        // Tính tổng số lượt thuê gần đây (ví dụ 30 ngày)
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);

        for (Station s : stations) {
            long totalBookings = bookingRepository.countRecentBookings(s, thirtyDaysAgo);


            // Giả định: trung bình tăng 10% nhu cầu nếu số lượt thuê > 50
            double predictedIncrease = totalBookings > 50 ? 20.0 : 8.0;
            int suggestedAdd = (int) Math.ceil(totalBookings * predictedIncrease / 100 / 10.0); // chia nhỏ cho dễ đọc

            stationForecasts.add(AIForecastResponse.StationDemandForecast.builder()
                    .stationId(s.getId())
                    .stationName(s.getName())
                    .predictedDemandIncrease(predictedIncrease)
                    .suggestedAdditionalVehicles(Math.max(suggestedAdd, 1))
                    .reasoning("Dựa trên " + totalBookings + " lượt thuê trong 30 ngày gần đây.")
                    .build());
        }

        AIForecastResponse.PeakHourAnalysis peak = analyzePeakHours();

        List<String> suggestions = List.of(
                "Xem xét bổ sung thêm xe điện nhỏ tại các trạm đông dân cư.",
                "Cân nhắc mở thêm trạm tại khu vực có lưu lượng thuê cao.",
                "Tăng tần suất bảo trì trong giờ thấp điểm để tối ưu vận hành."
        );

        return AIForecastResponse.builder()
                .forecastPeriod("Next 30 days")
                .stationForecasts(stationForecasts)
                .fleetExpansionSuggestions(suggestions)
                .peakHourAnalysis(peak)
                .build();
    }
    public AIForecastResponse.PeakHourAnalysis analyzePeakHours() {
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        List<Object[]> results = bookingRepository.countBookingsByHour(thirtyDaysAgo);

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

        // Top 3 giờ cao điểm
        List<String> peakHours = hourCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .limit(3)
                .map(e -> String.format("%02d:00-%02d:00", e.getKey(), e.getKey() + 1))
                .toList();

        // Top 3 giờ thấp điểm
        List<String> lowDemandHours = hourCounts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue())
                .limit(3)
                .map(e -> String.format("%02d:00-%02d:00", e.getKey(), e.getKey() + 1))
                .toList();

        return AIForecastResponse.PeakHourAnalysis.builder()
                .peakHours(peakHours)
                .lowDemandHours(lowDemandHours)
                .redistributionSuggestion(
                        "Tăng số lượng xe sẵn có trong các khung " + String.join(", ", peakHours) +
                                " và giảm bảo trì trong các khung " + String.join(", ", lowDemandHours)
                )
                .build();
    }



}

