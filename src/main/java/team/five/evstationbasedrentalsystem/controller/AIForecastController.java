package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.admin.AIForecastResponse;
import team.five.evstationbasedrentalsystem.service.admin.AIForecastService;

@RestController
@RequestMapping("/api/admin/ai")
@RequiredArgsConstructor
@Tag(name = "AI Forecast", description = "🤖 AI dự báo nhu cầu thuê và gợi ý mở rộng đội xe")
public class AIForecastController {

    private final AIForecastService aiForecastService;

    @GetMapping("/forecast")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "AI dự báo nhu cầu thuê", description = "Phân tích dữ liệu thuê xe và gợi ý mở rộng đội xe")
    public ResponseEntity<AIForecastResponse> getForecast() {
        return ResponseEntity.ok(aiForecastService.suggestFleetExpansion());
    }

    @GetMapping("/peak-hours")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Phân tích giờ cao điểm", description = "Phát hiện giờ cao điểm và gợi ý tái phân bổ xe")
    public ResponseEntity<AIForecastResponse.PeakHourAnalysis> getPeakHourAnalysis() {
        return ResponseEntity.ok(aiForecastService.analyzePeakHours());
    }

}
