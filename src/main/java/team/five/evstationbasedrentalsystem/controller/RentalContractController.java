package team.five.evstationbasedrentalsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.VehicleConditionRequest;
import team.five.evstationbasedrentalsystem.entity.RentalContract;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.entity.Vehicle;
import team.five.evstationbasedrentalsystem.service.RentalContractService;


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

    // 2. Người thuê xác nhận tình trạng xe (ghi chú + ảnh)
    @PostMapping(value = "/{id}/condition", consumes = "application/json")
    public ResponseEntity<RentalContract> confirmCondition(@PathVariable Long id,
                                                           @RequestBody VehicleConditionRequest request) {
        return ResponseEntity.ok(service.confirmCondition(id, request));
    }

    // 3. Ký hợp đồng giấy tại chỗ
    @PostMapping("/{id}/sign-paper")
    public ResponseEntity<RentalContract> signOnPaper(@PathVariable Long id) {
        return ResponseEntity.ok(service.signOnPaper(id));
    }

    // 4. Bàn giao xe
    @PostMapping("/{id}/handover")
    public ResponseEntity<RentalContract> handover(@PathVariable Long id) {
        return ResponseEntity.ok(service.handover(id));
    }
}
