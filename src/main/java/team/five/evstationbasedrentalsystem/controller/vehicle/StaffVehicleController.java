package team.five.evstationbasedrentalsystem.controller.vehicle;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.vehicle.VehicleStatusUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.VehicleResponse;
import team.five.evstationbasedrentalsystem.service.VehicleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/staff/vehicles")
@Tag(name = "Staff - Vehicle Management", description = "👷 Staff vehicle management APIs")
@PreAuthorize("hasRole('STAFF')")
public class StaffVehicleController {

    @Autowired
    private VehicleService vehicleService;

    @PutMapping("/status/{vehicleId}")
    @Operation(summary = "Update vehicle status", description = "Staff can update the status of a vehicle (AVAILABLE, RENTED, MAINTENANCE, RESERVED)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vehicle status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VehicleResponse> updateVehicleStatus(
            @Parameter(description = "Vehicle ID to update", required = true)
            @PathVariable Long vehicleId,
            @Parameter(description = "New status details", required = true)
            @Valid @RequestBody VehicleStatusUpdateRequest request) {
        VehicleResponse updatedVehicle = vehicleService.updateVehicleStatus(vehicleId, request.getStatus());
        return ResponseEntity.ok(updatedVehicle);
    }
}
