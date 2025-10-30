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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
            long totalBookings = bookingRepository.countByVehicle_StationAndBookingTimeAfter(s, thirtyDaysAgo);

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
        // Trong phiên bản thật, bạn có thể query từ bảng billings theo giờ bookingTime.
        // Hiện tại dùng dữ liệu tạm.
        return AIForecastResponse.PeakHourAnalysis.builder()
                .peakHours(Arrays.asList("08:00-10:00", "12:00-14:00", "17:00-19:00"))
                .lowDemandHours(Arrays.asList("00:00-06:00", "21:00-23:00"))
                .redistributionSuggestion("Di chuyển 2-3 xe từ khu vực ít nhu cầu sang trạm trung tâm trong giờ cao điểm.")
                .build();
    }

}

