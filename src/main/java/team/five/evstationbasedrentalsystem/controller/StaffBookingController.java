package team.five.evstationbasedrentalsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.BookingApprovalRequest;
import team.five.evstationbasedrentalsystem.dto.BookingApprovalResponse;
import team.five.evstationbasedrentalsystem.dto.BookingDTO;
import team.five.evstationbasedrentalsystem.security.CustomStaffPrincipal;
import team.five.evstationbasedrentalsystem.service.StaffBookingService;

import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor

public class StaffBookingController {

    private final StaffBookingService staffBookingService;

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingDTO>> getStationBookings(@RequestParam Long stationId) {
        List<BookingDTO> bookings = staffBookingService.getStationBookings(stationId);
        return ResponseEntity.ok(bookings);
    }

    @PostMapping("/approve-booking")
    public ResponseEntity<BookingApprovalResponse> approveBooking(
            @AuthenticationPrincipal CustomStaffPrincipal principal,
            @RequestBody BookingApprovalRequest request) {
        BookingApprovalResponse response = staffBookingService.approveBooking(principal.getId(), request);
        return ResponseEntity.ok(response);
    }
}
