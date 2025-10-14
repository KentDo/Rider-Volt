package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.entity.Booking;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.enums.BookingStatus;
import team.five.evstationbasedrentalsystem.enums.BookingType;
import team.five.evstationbasedrentalsystem.exception.ConflictException;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.BillingRepository;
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
    @Autowired
    private BillingRepository billingRepository;

    public Booking createBooking(Long userId, String model, LocalDateTime startTime, LocalDateTime endTime) {
        // 1. Validate User exists
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // 2. Find available vehicles by model (only AVAILABLE status)
        List<Vehicle> availableVehicles = vehicleRepository.findByModelAndStatus(model, "AVAILABLE");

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
            throw new ConflictException("No available vehicles for model '" + model + "' at the moment");
        }

        // 3. Select the first available vehicle (no need to check conflicts since we only find AVAILABLE ones)
        Vehicle selectedVehicle = availableVehicles.get(0);

        // 4. Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setVehicle(selectedVehicle);
        booking.setStation(selectedVehicle.getStation());
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus(BookingStatus.PENDING);
        booking.setBookingType(BookingType.ON_SPOT);
        booking.set_active(true);

        // 5. Update vehicle status to RENTED
        selectedVehicle.setStatus("RENTED");
        vehicleRepository.save(selectedVehicle);

        // 6. Save booking
        return bookingRepository.save(booking);
        booking = bookingRepository.save(booking);

        // 5. Initialize billing record linked to booking
        Billing billing = new Billing();
        billing.setBooking(booking);
        billing.setStatus(BillingStatus.PENDING);
        billing.setAmount(0.0);
        billing.setCreatedAt(LocalDateTime.now());
        billing.setUpdatedAt(LocalDateTime.now());
        billingRepository.save(billing);
        booking.setBilling(billing);

        return booking;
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

        // Any booking returned by the query already violates the required 1-day buffer
        return overlappingBookings.isEmpty();
    }
}
