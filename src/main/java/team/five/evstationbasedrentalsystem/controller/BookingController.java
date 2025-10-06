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
        summary = "Create a new booking",
        description = "Creates a new vehicle booking for a user. Requires authentication. " +
                     "Business rules: " +
                     "1) Minimum booking duration is 8 hours. " +
                     "2) Cannot book more than 2 weeks in advance. " +
                     "3) Start time cannot be in the past. " +
                     "4) Vehicle must be available during the requested time period (with 1-day buffer between bookings).",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Booking created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BookingResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid booking request - validation errors (e.g., duration too short, booking too far in advance, time overlap)",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Authentication required",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User or Vehicle not found",
            content = @Content
        )
    })
    @PostMapping("/booking")
    public ResponseEntity<BookingResponse> booking (@Valid @RequestBody BookingRequest bookingRequest) {
        Booking booking = bookingService.createBooking(
            bookingRequest.getUserId(),
            bookingRequest.getVehicleId(),
            bookingRequest.getStartTime(),
            bookingRequest.getEndTime()
        );
        BookingResponse bookingResponse = new BookingResponse(booking);
        return ResponseEntity.ok(bookingResponse);
    }
}
