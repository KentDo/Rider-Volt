package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.dto.BookingApprovalRequest;
import team.five.evstationbasedrentalsystem.dto.BookingApprovalResponse;
import team.five.evstationbasedrentalsystem.dto.BookingDTO;
import team.five.evstationbasedrentalsystem.entity.*;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.enums.BookingStatus;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.repository.*;
import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StaffBookingService {
    private final BookingRepository bookingRepository;
    private final StaffRepository staffRepository;
    private final VehicleRepository vehicleRepository;
    private final BillingRepository billingRepository;

    public List<BookingDTO> getStationBookings(Long stationId) {
        return bookingRepository.findByStationId(stationId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookingApprovalResponse approveBooking(Long staffId, BookingApprovalRequest request) {
        // Get the booking
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        // Get the staff
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException("Staff not found"));

        // Verify staff belongs to the same station as the booking
        if (!booking.getStation().getId().equals(staff.getStation().getId())) {
            throw new AccessDeniedException("Staff not authorized for this station");
        }

        // Update booking status
        BookingStatus newStatus = BookingStatus.valueOf(request.getStatus());
        
        // Get associated records
        Vehicle vehicle = booking.getVehicle();
        Billing billing = booking.getBilling();
        if (billing == null) {
            billing = new Billing();
            billing.setBooking(booking);
            billing.setStatus(BillingStatus.PENDING);
            billing.setAmount(0.0);
            billing.setCreatedAt(LocalDateTime.now());
            booking.setBilling(billing);
        }
        billing.setUpdatedAt(LocalDateTime.now());

        // Update statuses based on approval decision
        if (newStatus == BookingStatus.APPROVED) {
            vehicle.setStatus(VehicleStatus.RENTED);
            billing.setStatus(BillingStatus.ACTIVE);
        } else if (newStatus == BookingStatus.DENIED) {
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            billing.setStatus(BillingStatus.CANCELLED);
        }

        // Update booking details
        booking.setStatus(newStatus);
        booking.setApprovedBy(staff);

        booking.setApprovalTime(LocalDateTime.now());
        booking.setNote(request.getNote());
        booking.setPhotoUrl(request.getPhotoUrl());

        // Save all changes
        booking = bookingRepository.save(booking);
        vehicleRepository.save(vehicle);
        billingRepository.save(billing);

        // Build and return response
        return BookingApprovalResponse.builder()
                .message("Booking #" + booking.getId() + " " + newStatus.toString().toLowerCase() + " successfully")
                .status(newStatus.toString())
                .build();
    }

    private BookingDTO convertToDTO(Booking booking) {
        BookingDTO dto = new BookingDTO();
        dto.setId(booking.getId());
        dto.setVehicleId(booking.getVehicle().getId());
        dto.setUserId(booking.getUser().getId());
        dto.setStationId(booking.getStation().getId());
        dto.setStatus(booking.getStatus());
        dto.setStartTime(booking.getStartTime());
        dto.setEndTime(booking.getEndTime());
        dto.setNote(booking.getNote());
        dto.setPhotoUrl(booking.getPhotoUrl());
        return dto;
    }
}
