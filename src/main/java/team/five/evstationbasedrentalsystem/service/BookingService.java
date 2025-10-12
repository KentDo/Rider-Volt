package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Booking;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BookingStatus;
import team.five.evstationbasedrentalsystem.enums.BookingType;
import team.five.evstationbasedrentalsystem.exception.ConflictException;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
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

    public Booking createBooking(Long userId, String model, LocalDateTime startTime, LocalDateTime endTime) {
        // 1. Validate User exists
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // 2. Find available vehicles by model
        List<Vehicle> availableVehicles = vehicleRepository.findAvailableVehiclesByModel(model);

        if (availableVehicles.isEmpty()) {
            // Distinguish between no vehicles of model vs no available right now
            List<Vehicle> modelVehicles = vehicleRepository.findByModel(model);
            if (modelVehicles == null || modelVehicles.isEmpty()) {
                throw new ResourceNotFoundException("No vehicles found for model: " + model);
            }
            throw new ConflictException("No available vehicles for model '" + model + "' at the requested time");
        }

        // 3. Find a vehicle that doesn't have overlapping bookings
        Vehicle selectedVehicle = null;
        for (Vehicle vehicle : availableVehicles) {
            if (isVehicleAvailableForTimeSlot(vehicle.getId(), startTime, endTime)) {
                selectedVehicle = vehicle;
                break;
            }
        }

        if (selectedVehicle == null) {
            throw new ConflictException("No vehicles of model '" + model + "' are available for the requested time period");
        }

        // 4. Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setVehicle(selectedVehicle);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus(BookingStatus.PENDING);
        booking.setBookingType(BookingType.ON_SPOT);
        booking.set_active(true);

        return bookingRepository.save(booking);
    }

    /**
     * Check if a vehicle is available for the requested time slot (including buffer)
     */
    private boolean isVehicleAvailableForTimeSlot(Long vehicleId, LocalDateTime startTime, LocalDateTime endTime) {
        // Check for overlapping bookings WITH BUFFER (1 day before and after)
        LocalDateTime startTimeWithBuffer = startTime.minusDays(1);
        LocalDateTime endTimeWithBuffer = endTime.plusDays(1);

        List<Booking> overlappingBookings = bookingRepository.findOverlappingBookingsWithBuffer(
            vehicleId, startTimeWithBuffer, endTimeWithBuffer);

        if (overlappingBookings.isEmpty()) {
            return true; // No conflicts, vehicle is available
        }

        // Check if it's a short-term booking that can fit before existing long bookings
        return checkIfCanFitAsShortTermBooking(vehicleId, startTime, endTime, overlappingBookings);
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
