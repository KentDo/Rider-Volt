package team.five.evstationbasedrentalsystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.VehicleResponse;
import team.five.evstationbasedrentalsystem.dto.VehicleSearchRequest;
import team.five.evstationbasedrentalsystem.service.VehicleService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @PostMapping("/search")
    public ResponseEntity<Page<VehicleResponse>> searchVehicles(@RequestBody VehicleSearchRequest request) {
        Page<VehicleResponse> vehicles = vehicleService.searchVehicles(request);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        List<VehicleResponse> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/{vehicleId}")
    public ResponseEntity<VehicleResponse> getVehicleById(@PathVariable Long vehicleId) {
        Optional<VehicleResponse> vehicle = vehicleService.getVehicleById(vehicleId);
        return vehicle.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/station/{stationId}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByStation(@PathVariable Integer stationId) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByStation(stationId);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/station")
    public ResponseEntity<List<VehicleResponse>> getAllVehiclesByStation() {
        List<VehicleResponse> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByStatus(@PathVariable String status) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByStatus(status);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/status")
    public ResponseEntity<List<VehicleResponse>> getAllVehiclesByStatus() {
        List<VehicleResponse> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/type/{vehicleType}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByType(@PathVariable String vehicleType) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByType(vehicleType);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/type")
    public ResponseEntity<List<VehicleResponse>> getAllVehiclesByType() {
        List<VehicleResponse> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/license-plate/{licensePlate}")
    public ResponseEntity<VehicleResponse> getVehicleByLicensePlate(@PathVariable String licensePlate) {
        Optional<VehicleResponse> vehicle = vehicleService.getVehicleByLicensePlate(licensePlate);
        return vehicle.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/low-battery")
    public ResponseEntity<List<VehicleResponse>> getLowBatteryVehicles(
            @RequestParam(defaultValue = "20") Integer threshold) {
        List<VehicleResponse> vehicles = vehicleService.getLowBatteryVehicles(threshold);
        return ResponseEntity.ok(vehicles);
    }
}
