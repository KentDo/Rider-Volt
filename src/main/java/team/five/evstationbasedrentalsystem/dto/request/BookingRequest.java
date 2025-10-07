package team.five.evstationbasedrentalsystem.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.validation.ValidBookingTime;

import java.time.LocalDateTime;

@AllArgsConstructor
@Data
@NoArgsConstructor
@ValidBookingTime
@Schema(description = "Request object for creating a new vehicle booking by model")
public class BookingRequest {
    @NotNull(message = "User ID is required")
    @Schema(description = "ID of the user making the booking", example = "1", required = true)
    private Long userId;

    @NotNull(message = "Model is required")
    @Schema(description = "Vehicle model to book (system will automatically find an available vehicle of this model)",
            example = "Tesla Model 3", required = true)
    private String model;

    @NotNull(message = "Start time is required")
    @Schema(description = "Booking start time (ISO 8601 format)",
            example = "2025-10-08T10:00:00",
            type = "string",
            format = "date-time",
            required = true)
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Schema(description = "Booking end time (ISO 8601 format, minimum 8 hours after start time)",
            example = "2025-10-08T18:00:00",
            type = "string",
            format = "date-time",
            required = true)
    private LocalDateTime endTime;
}
