package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Booking;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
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

        // 2. Find available vehicles by model (only AVAILABLE status)
        List<Vehicle> availableVehicles = vehicleRepository.findByModelAndStatus(model, "AVAILABLE");

        if (availableVehicles.isEmpty()) {
            // Distinguish between no vehicles of model vs no available right now
            List<Vehicle> modelVehicles = vehicleRepository.findByModel(model);
            if (modelVehicles == null || modelVehicles.isEmpty()) {
                throw new ResourceNotFoundException("No vehicles found for model: " + model);
            }
            throw new ConflictException("No available vehicles for model '" + model + "' at the moment");
        }

        // 3. Select the first available vehicle (no need to check conflicts since we only find AVAILABLE ones)
        Vehicle selectedVehicle = availableVehicles.get(0);

        // 4. Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setVehicle(selectedVehicle);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setBookingType(Booking.BookingType.ON_SPOT);
        booking.set_active(true);

        // 5. Update vehicle status to RENTED
        selectedVehicle.setStatus("RENTED");
        vehicleRepository.save(selectedVehicle);

        // 6. Save booking
        return bookingRepository.save(booking);
    }
}
