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
        summary = "Create a new vehicle booking by model",
        description = """
                Creates a new vehicle booking for a user by specifying the vehicle model.
                The system will automatically find and assign an available vehicle of the requested model.
                Requires user authentication.
                
                **BUSINESS RULES & VALIDATION:**
                
                **📅 Time Constraints:**
                • Minimum booking duration: 1 day (calculated from start date to end date)
                • Maximum advance booking: 1 week (7 days) from current date
                • Start time cannot be in the past (5-minute buffer allowed for processing)
                • End time must be after start time
                • Booking times must be during business hours: 8:00 AM - 6:00 PM (any day of the week)
                • Weekend bookings are allowed as long as pickup/return times are within business hours
                
                **🚗 Vehicle Selection & Availability:**
                • System automatically finds available vehicles matching the specified model
                • Only vehicles with status 'AVAILABLE' are considered for booking
                • Once successfully booked, vehicle status immediately changes to 'RENTED'
                • Vehicle becomes unavailable for other bookings until status is changed back
                • No overlapping booking checks - simplified first-come-first-served system
                
                **💰 Pricing Information:**
                • Daily rental rate calculated based on vehicle's pricePerHour field
                • Security deposit varies by vehicle type:
                  - E-Car: 5,000,000 VND
                  - All other vehicle types: 1,000,000 VND
                • Total amount calculation: Deposit + (Daily rate × Number of rental days)
                • Number of days = (End date - Start date) + 1
                
                **✅ User & Data Validation:**
                • User ID must exist in the system and be active
                • Vehicle model must be specified exactly as stored in database
                • All required fields (userId, model, startTime, endTime) must be provided
                • DateTime format: ISO 8601 (YYYY-MM-DDTHH:mm:ss)
                
                **⚙️ Booking Process Flow:**
                1. Validate user exists and is active
                2. Search for vehicles matching the specified model with 'AVAILABLE' status
                3. Select the first available vehicle found (no complex scheduling logic)
                4. Create booking record with 'PENDING' status and 'ON_SPOT' type
                5. Update selected vehicle status to 'RENTED'
                6. Save booking to database
                7. Return complete booking details including pricing breakdown
                
                **❌ Common Error Scenarios:**
                • No vehicles exist for the requested model
                • No available vehicles of the requested model at the moment
                • Validation failures (time outside business hours, advance booking limit exceeded)
                • User not found or inactive
                • Missing or invalid authentication token
                """,
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = """
                    ✅ **Booking Created Successfully**
                    
                    The system has successfully:
                    • Found and assigned an available vehicle of the requested model
                    • Created booking with PENDING status
                    • Updated vehicle status to RENTED
                    • Calculated complete pricing breakdown including deposit and rental fees
                    
                    **Response includes:**
                    • Complete booking details (ID, dates, times, status)
                    • Assigned vehicle information (ID, model, license plate)
                    • Pricing breakdown (deposit amount, rental amount, total amount)
                    • User information and booking metadata
                    """,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = BookingResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = """
                    ❌ **Validation Error** - Request violates business rules:
                    
                    **Time-related errors:**
                    • Booking duration less than 1 day
                    • Booking more than 1 week in advance
                    • Start/end time outside business hours (8:00-18:00)
                    • Start time in the past
                    • End time before or equal to start time
                    
                    **Data validation errors:**
                    • Missing required fields (userId, model, startTime, endTime)
                    • Invalid datetime format (must be ISO 8601: YYYY-MM-DDTHH:mm:ss)
                    • Invalid vehicle model name
                    """,
            content = @Content
        ),
        @ApiResponse(
            responseCode = "401",
            description = "🔒 **Unauthorized** - Valid authentication token required",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "404",
            description = """
                    🔍 **Not Found** - Resource not available:
                    
                    • **User not found:** The specified userId does not exist in the system
                    • **Model not found:** No vehicles exist for the specified model name
                    
                    **Note:** Make sure the vehicle model name matches exactly as stored in the database
                    """,
            content = @Content
        ),
        @ApiResponse(
            responseCode = "409",
            description = """
                    ⚠️ **Conflict** - Booking cannot be completed:
                    
                    • **No available vehicles:** All vehicles of the requested model are currently RENTED
                    • The model exists in the system but no vehicles are available at the moment
                    • Try booking a different model or check availability later
                    """,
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
