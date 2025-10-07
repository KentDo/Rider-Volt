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
                     "The system will automatically find an available vehicle of the requested model. " +
                     "Requires authentication. " +
                     "Business rules: " +
                     "1) Minimum booking duration is 8 hours. " +
                     "2) Cannot book more than 2 weeks in advance. " +
                     "3) Start time cannot be in the past. " +
                     "4) System automatically selects an available vehicle of the specified model. " +
                     "5) Vehicle must be available during the requested time period (with 1-day buffer between bookings). " +
                     "6) If no vehicles of the requested model are available, booking will fail.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Booking created successfully - System found and assigned an available vehicle of the requested model",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BookingResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid booking request - validation errors (e.g., duration too short, booking too far in advance, invalid model)",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Authentication required",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User not found or No available vehicles found for the requested model during the specified time period",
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
