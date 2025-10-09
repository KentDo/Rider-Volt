package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.BookingRequest;
import team.five.evstationbasedrentalsystem.dto.response.BookingResponse;
import team.five.evstationbasedrentalsystem.entity.Booking;
import team.five.evstationbasedrentalsystem.service.BookingService;

@RequestMapping("/api")
@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Booking", description = "Booking management APIs")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @Operation(
        summary = "Create a new booking by vehicle model",
        description = "Creates a new vehicle booking for a user by specifying the vehicle model. " +
                     "The system will automatically find and assign an available vehicle of the requested model. " +
                     "Requires user authentication. " +
                     "\n\n**BUSINESS RULES & VALIDATION:**\n" +
                     "**Time Constraints:**\n" +
                     "• Minimum booking duration: 8 hours\n" +
                     "• Maximum advance booking: 2 weeks (14 days) from current time\n" +
                     "• Start time cannot be in the past (5-minute buffer allowed for processing)\n" +
                     "• End time must be after start time\n" +
                     "\n**Vehicle Selection & Availability:**\n" +
                     "• System automatically finds available vehicles matching the specified model\n" +
                     "• Only vehicles with status 'AVAILABLE' are considered\n" +
                     "• Vehicle must not have overlapping bookings during requested time period\n" +
                     "• 1-day buffer is enforced between consecutive bookings for maintenance\n" +
                     "• Short-term bookings can be accommodated before existing long-term bookings if there's sufficient buffer\n" +
                     "\n**User & Data Validation:**\n" +
                     "• User ID must exist in the system\n" +
                     "• Vehicle model must be specified (exact model name required)\n" +
                     "• All required fields must be provided\n" +
                     "\n**Booking Process:**\n" +
                     "• System searches for vehicles of the specified model\n" +
                     "• Checks availability considering time conflicts and buffer requirements\n" +
                     "• Assigns the first available vehicle found\n" +
                     "• Creates booking with PENDING status and ON_SPOT type\n" +
                     "• Returns complete booking information including assigned vehicle details\n" +
                     "\n**Error Scenarios:**\n" +
                     "• No vehicles of requested model exist\n" +
                     "• No vehicles available during requested time period\n" +
                     "• Validation failures (duration, advance booking, time conflicts)\n" +
                     "• User not found\n" +
                     "• Authentication required",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "✅ **Booking created successfully** - System found and assigned an available vehicle of the requested model with complete booking details",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BookingResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "❌ **Validation Error** - Request violates business rules:\n" +
                         "• Duration less than 8 hours\n" +
                         "• Booking more than 2 weeks in advance\n" +
                         "• Start time in the past\n" +
                         "• End time before start time\n" +
                         "• Invalid model name or missing required fields",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "401",
            description = "🔒 **Unauthorized** - Valid authentication token required",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "🔍 **Not Found** - One of the following:\n" +
                         "• User ID does not exist\n" +
                         "• No vehicles found for the specified model\n" +
                         "• No available vehicles of the requested model during the specified time period (considering 1-day buffer between bookings)",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "409",
            description = "⚠️ **Conflict** - No vehicles available for requested time/model due to schedule conflicts",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "503",
            description = "⏳ **Service Unavailable** - Temporary service issue (e.g., database connectivity)",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "⚠️ **Server Error** - Unexpected system error during booking creation",
            content = @Content
        )
    })
    @PostMapping("/booking")
    public ResponseEntity<BookingResponse> booking (@Valid @RequestBody BookingRequest bookingRequest) {
        Booking booking = bookingService.createBooking(
            bookingRequest.getUserId(),
            bookingRequest.getModel(),
            bookingRequest.getStartTime(),
            bookingRequest.getEndTime()
        );
        BookingResponse bookingResponse = new BookingResponse(booking);
        return ResponseEntity.ok(bookingResponse);
    }
}
