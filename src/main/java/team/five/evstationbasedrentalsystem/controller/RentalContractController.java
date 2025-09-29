package team.five.evstationbasedrentalsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.entity.RentalContract;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.service.RentalContractService;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class RentalContractController {

    private final RentalContractService service;

    // 1. Check-in (có bookingId)
    @PostMapping("/checkin")
    public ResponseEntity<RentalContract> checkIn(@RequestParam Long bookingId,
                                                  @RequestParam Long userId,
                                                  @RequestParam Long vehicleId) {
        User user = new User();
        user.setId(userId);

        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleId(vehicleId);

        return ResponseEntity.ok(service.checkIn(bookingId, user, vehicle));
    }

    // 2. Ký hợp đồng
    @PostMapping("/{id}/sign")
    public ResponseEntity<RentalContract> sign(@PathVariable Long id,
                                               @RequestParam String signedDocUrl) {
        return ResponseEntity.ok(service.signContract(id, signedDocUrl));
    }

    // 3. Bàn giao xe
    @PostMapping("/{id}/handover")
    public ResponseEntity<RentalContract> handover(@PathVariable Long id) {
        return ResponseEntity.ok(service.handover(id));
    }
}
