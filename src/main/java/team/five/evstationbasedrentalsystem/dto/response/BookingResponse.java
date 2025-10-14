package team.five.evstationbasedrentalsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import team.five.evstationbasedrentalsystem.entity.Booking;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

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
    private String vehiclePhotoUrl;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String bookingType;
    private boolean isActive;
    private LocalDateTime bookingTime;

    // Pricing information
    private BigDecimal depositAmount;
    private BigDecimal rentalAmount;
    private BigDecimal totalAmount;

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
        this.vehiclePhotoUrl = booking.getVehicle().getPhotoUrl();
        this.startTime = booking.getStartTime();
        this.endTime = booking.getEndTime();
        this.status = booking.getStatus() != null ? booking.getStatus().toString() : null;
        this.bookingType = booking.getBookingType() != null ? booking.getBookingType().toString() : null;
        this.isActive = booking.is_active();
        this.bookingTime = booking.getBookingTime();

        // Calculate pricing
        calculatePricing(booking);

        this.message = "Booking created successfully";
        this.success = true;
    }

    private void calculatePricing(Booking booking) {
        // Calculate rental days
        long rentalDays = ChronoUnit.DAYS.between(booking.getStartTime().toLocalDate(), booking.getEndTime().toLocalDate()) + 1;

        // Calculate rental amount
        this.rentalAmount = booking.getVehicle().getPricePerHour().multiply(BigDecimal.valueOf(rentalDays));

        // Calculate deposit based on vehicle type
        String vehicleType = booking.getVehicle().getVehicleType();
        if ("E-Car".equalsIgnoreCase(vehicleType)) {
            this.depositAmount = new BigDecimal("5000000");
        } else {
            this.depositAmount = new BigDecimal("1000000");
        }

        // Calculate total amount
        this.totalAmount = this.depositAmount.add(this.rentalAmount);
    }
}
