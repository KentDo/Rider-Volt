package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.response.VehicleResponse;
import team.five.evstationbasedrentalsystem.service.VehicleService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/vehicles")
@Tag(name = "Vehicle Management", description = "APIs for managing and searching electric vehicles")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @GetMapping
    @Operation(summary = "Get all vehicles", description = "Retrieve all active vehicles in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved all vehicles")
    })
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        List<VehicleResponse> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/{vehicleId}")
    @Operation(summary = "Get vehicle by ID", description = "Retrieve a specific vehicle by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle found or empty array if not found")
    })
    public ResponseEntity<List<VehicleResponse>> getVehicleById(
            @Parameter(description = "Vehicle ID to search for", example = "1")
            @PathVariable Long vehicleId) {
        Optional<VehicleResponse> vehicle = vehicleService.getVehicleById(vehicleId);
        if (vehicle.isPresent()) {
            return ResponseEntity.ok(List.of(vehicle.get()));
        } else {
            return ResponseEntity.ok(List.of()); // Return empty list instead of 404
        }
    }

    @GetMapping("/station/{stationId}")
    @Operation(summary = "Get vehicles by station", description = "Retrieve all available vehicles at a specific station")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved vehicles by station")
    })
    public ResponseEntity<List<VehicleResponse>> getVehiclesByStation(
            @Parameter(description = "Station ID to search for", example = "1")
            @PathVariable Integer stationId) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByStation(stationId);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/station")
    @Operation(summary = "Get all vehicles (no station filter)", description = "Retrieve all vehicles when no specific station is specified")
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
