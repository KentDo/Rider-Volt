package team.five.evstationbasedrentalsystem.controller.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.admin.AIForecastResponse;
import team.five.evstationbasedrentalsystem.service.admin.AIForecastService;

/**
 * Controller for Admin AI-driven Reports and Analytics
 */
@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
@Tag(name = "Admin Reports & AI Analytics", description = "Admin APIs for advanced reporting and AI-driven insights")
@SecurityRequirement(name = "Bearer Authentication")
public class AdminReportController {

    private final AIForecastService aiForecastService;

    @Operation(
            summary = "Get AI-Driven Fleet Expansion Forecast",
            description = "Retrieve AI-generated demand forecast and fleet expansion suggestions. " +
                    "Analyzes historical booking patterns, identifies peak hours, and provides " +
                    "data-driven recommendations for vehicle redistribution and fleet growth. " +
                    "Requires ADMIN role. " +
                    "\n\n**Note:** This is currently a placeholder implementation that returns " +
                    "sample data. In production, this would integrate with ML models trained on " +
                    "historical booking data, weather patterns, events, and other factors."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved AI forecast"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @GetMapping("/ai-forecast")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AIForecastResponse> getAIForecast() {
        AIForecastResponse forecast = aiForecastService.suggestFleetExpansion();
        return ResponseEntity.ok(forecast);
    }

    @Operation(
            summary = "Get Peak Hour Analysis",
            description = "Analyze booking patterns to identify peak and low-demand hours. " +
                    "Provides suggestions for vehicle redistribution to optimize availability. " +
                    "Requires ADMIN role."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved peak hour analysis"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    @GetMapping("/peak-hours")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AIForecastResponse.PeakHourAnalysis> getPeakHourAnalysis() {
        AIForecastResponse.PeakHourAnalysis analysis = aiForecastService.analyzePeakHours();
        return ResponseEntity.ok(analysis);
    }
}
