package team.five.evstationbasedrentalsystem.controller.vehicle;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.vehicle.VehicleCreateRequest;
import team.five.evstationbasedrentalsystem.dto.request.vehicle.VehicleUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.VehicleResponse;
import team.five.evstationbasedrentalsystem.service.VehicleService;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/vehicles")
@Tag(name = "Admin - Vehicle Management", description = "👨‍💼 Administrator vehicle management APIs")
@PreAuthorize("hasRole('ADMIN')")
public class AdminVehicleController {

    @Autowired
    private VehicleService vehicleService;

    @PostMapping
    @Operation(summary = "Create a new vehicle", description = "Add a new vehicle to the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vehicle created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VehicleResponse> createVehicle(
            @Parameter(description = "Vehicle details", required = true)
            @Valid @RequestBody VehicleCreateRequest vehicleRequest,
            @Parameter(description = "Station ID where the vehicle will be placed", required = true)
            @RequestParam Long stationId) {
        VehicleResponse createdVehicle = vehicleService.createVehicle(vehicleRequest, stationId);
        return new ResponseEntity<>(createdVehicle, HttpStatus.CREATED);
    }

    @PutMapping("/{vehicleId}")
    @Operation(summary = "Update a vehicle", description = "Update an existing vehicle's details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VehicleResponse> updateVehicle(
            @Parameter(description = "Vehicle ID to update", required = true)
            @PathVariable Long vehicleId,
            @Parameter(description = "Updated vehicle details", required = true)
            @Valid @RequestBody VehicleUpdateRequest vehicleRequest) {
        VehicleResponse updatedVehicle = vehicleService.updateVehicle(vehicleId, vehicleRequest);
        return ResponseEntity.ok(updatedVehicle);
    }

    @DeleteMapping("/{vehicleId}")
    @Operation(summary = "Delete a vehicle", description = "Soft delete a vehicle from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Vehicle deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> deleteVehicle(
            @Parameter(description = "Vehicle ID to delete", required = true)
            @PathVariable Long vehicleId) {
        vehicleService.deleteVehicle(vehicleId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{vehicleId}/station/{stationId}")
    @Operation(summary = "Assign vehicle to station", description = "Move a vehicle to a different station")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle assigned successfully"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Vehicle or station not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VehicleResponse> assignVehicleToStation(
            @Parameter(description = "Vehicle ID to move", required = true)
            @PathVariable Long vehicleId,
            @Parameter(description = "Destination station ID", required = true)
            @PathVariable Long stationId) {
        VehicleResponse updatedVehicle = vehicleService.assignVehicleToStation(vehicleId, stationId);
        return ResponseEntity.ok(updatedVehicle);
    }

    @GetMapping("/station/{stationId}")
    @Operation(summary = "Get vehicles by station", description = "Retrieve all available vehicles at a specific station")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved vehicles by station")
    })
    public ResponseEntity<List<VehicleResponse>> getVehiclesByStation(
            @Parameter(description = "Station ID to search for", example = "1")
            @PathVariable Long stationId) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByStation(stationId);
        return ResponseEntity.ok(vehicles);
    }
    @GetMapping("")
    @Operation(summary = "Get all vehicles", description = "Retrieve all active vehicles in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved all vehicles")
    })

    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        List<VehicleResponse> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/vehicles/{vehicleId}")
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
}
