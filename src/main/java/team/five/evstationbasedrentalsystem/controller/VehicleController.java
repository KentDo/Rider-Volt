package team.five.evstationbasedrentalsystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.VehicleResponse;
import team.five.evstationbasedrentalsystem.service.VehicleService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        List<VehicleResponse> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/{vehicleId}")
    public ResponseEntity<List<VehicleResponse>> getVehicleById(@PathVariable Long vehicleId) {
        Optional<VehicleResponse> vehicle = vehicleService.getVehicleById(vehicleId);
        if (vehicle.isPresent()) {
            return ResponseEntity.ok(List.of(vehicle.get()));
        } else {
            return ResponseEntity.ok(List.of()); // Return empty list instead of 404
        }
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

    @GetMapping("/low-battery")
    public ResponseEntity<List<VehicleResponse>> getLowBatteryVehicles(
            @RequestParam(defaultValue = "20") Integer threshold) {
        List<VehicleResponse> vehicles = vehicleService.getLowBatteryVehicles(threshold);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/high-battery")
    public ResponseEntity<List<VehicleResponse>> getHighBatteryVehicles(
            @RequestParam(defaultValue = "80") Integer threshold) {
        List<VehicleResponse> vehicles = vehicleService.getHighBatteryVehicles(threshold);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/max-price")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByMaxPrice(
            @RequestParam BigDecimal maxPrice) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByMaxPrice(maxPrice);
        return ResponseEntity.ok(vehicles);
    }
}
