package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Booking;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.repository.BookingRepository;
import team.five.evstationbasedrentalsystem.repository.UserRepository;
import team.five.evstationbasedrentalsystem.repository.VehicleRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private UserRepository userRepository;

    public Booking createBooking(Long userId, Long vehicleId, LocalDateTime startTime, LocalDateTime endTime) {
        // 1. Validate User and Vehicle exist
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        // 2. Check vehicle status
        if (!"AVAILABLE".equals(vehicle.getStatus())) {
            throw new RuntimeException("Vehicle is not available for booking");
        }

        if (!vehicle.getIsActive()) {
            throw new RuntimeException("Vehicle is not active");
        }

        // 3. NEW - Check for overlapping bookings WITH BUFFER (1 day before and after)
        LocalDateTime startTimeWithBuffer = startTime.minusDays(1);
        LocalDateTime endTimeWithBuffer = endTime.plusDays(1);

        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookingsWithBuffer(
            vehicleId, startTimeWithBuffer, endTimeWithBuffer);

        if (!overlappingBookings.isEmpty()) {
            // Check if it's a short-term booking that can fit before existing long bookings
            boolean canFitAsShortTerm = checkIfCanFitAsShortTermBooking(vehicleId, startTime, endTime, overlappingBookings);

            if (!canFitAsShortTerm) {
                throw new RuntimeException("Vehicle is already booked during the requested time period (including 1-day buffer for maintenance)");
            }
        }

        // 4. Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setVehicle(vehicle);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setBookingType(Booking.BookingType.ON_SPOT);
        booking.set_active(true);

        return bookingRepository.save(booking);
    }

    /**
     * Check if a booking can fit as short-term rental before existing bookings
     * Logic: Allow short bookings if they end at least 1 day before the next booking starts
     */
    private boolean checkIfCanFitAsShortTermBooking(Long vehicleId, LocalDateTime requestedStartTime,
                                                   LocalDateTime requestedEndTime, List<Booking> existingBookings) {

        // For each existing booking, check if our booking can fit before it (with 1-day buffer)
        for (Booking existingBooking : existingBookings) {
            LocalDateTime existingStartTime = existingBooking.getStartTime();

            // If our booking ends more than 1 day before the existing booking starts, it's allowed
            if (requestedEndTime.plusDays(1).isBefore(existingStartTime)) {
                continue; // This existing booking doesn't conflict
            }

            // If there's overlap or insufficient buffer, check if it's really a conflict
            if (requestedStartTime.isBefore(existingBooking.getEndTime()) &&
                requestedEndTime.isAfter(existingBooking.getStartTime())) {
                return false; // Real conflict found
            }
        }

        return true; // No conflicts found, booking can proceed
    }
}
