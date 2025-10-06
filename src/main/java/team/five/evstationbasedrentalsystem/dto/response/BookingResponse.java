package team.five.evstationbasedrentalsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Booking;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    // Booking information
    private Long bookingId;
    private Long userId;
    private String userName;
    private Long vehicleId;
    private String vehicleModel;
    private String vehicleLicensePlate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String bookingType;
    private boolean isActive;
    private LocalDateTime bookingTime;

    // Response metadata
    private String message;
    private boolean success;

    // Constructor to convert from Booking entity
    public BookingResponse(Booking booking) {
        this.bookingId = booking.getBookingId();
        this.userId = booking.getUser().getId();
        this.userName = booking.getUser().getFullName();
        this.vehicleId = booking.getVehicle().getVehicleId();
        this.vehicleModel = booking.getVehicle().getModel();
        this.vehicleLicensePlate = booking.getVehicle().getLicensePlate();
        this.startTime = booking.getStartTime();
        this.endTime = booking.getEndTime();
        this.status = booking.getStatus() != null ? booking.getStatus().toString() : null;
        this.bookingType = booking.getBookingType() != null ? booking.getBookingType().toString() : null;
        this.isActive = booking.is_active();
        this.bookingTime = booking.getBookingTime();
        this.message = "Booking created successfully";
        this.success = true;
    }
}
