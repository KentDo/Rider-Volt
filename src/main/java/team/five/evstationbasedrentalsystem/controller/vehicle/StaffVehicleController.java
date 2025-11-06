package team.five.evstationbasedrentalsystem.controller.vehicle;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.vehicle.VehicleStatusUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.VehicleResponse;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.VehicleService;

import java.util.List;

@RestController
@RequestMapping("/api/staff/vehicles")
@RequiredArgsConstructor
@Tag(name = "Staff - Vehicle Management", description = "👷 Staff vehicle management APIs")
public class StaffVehicleController {
    private final VehicleService vehicleService;

    @GetMapping
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Get all vehicles in staff's station",
        description = "Retrieve every vehicle (all statuses) belonging to the station managed by the authenticated staff"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role"),
        @ApiResponse(responseCode = "404", description = "Staff station not found")
    })
    public ResponseEntity<List<VehicleResponse>> getVehiclesForStation(
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesForStaffStation(userPrincipal.getId());
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Get vehicles by status for staff's station",
        description = "Get all vehicles with specific status from the station managed by the authenticated staff"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role"),
        @ApiResponse(responseCode = "404", description = "Staff station not found")
    })
    public ResponseEntity<List<VehicleResponse>> getVehiclesByStatus(
        @Parameter(description = "Vehicle status to filter by", required = true)
        @PathVariable("status") VehicleStatus status,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        List<VehicleResponse> vehicles = vehicleService.getVehiclesByStatusForStaff(
            status,
            userPrincipal.getId()
        );
        return ResponseEntity.ok(vehicles);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Update vehicle status",
        description = "Update the status of a vehicle via JSON request body. Available statuses: AVAILABLE, BOOKED, RENTED, MAINTENANCE, RESERVED"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Vehicle status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status value or validation error"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role"),
        @ApiResponse(responseCode = "404", description = "Vehicle not found or not in staff's station"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VehicleResponse> updateVehicleStatus(
        @Parameter(description = "ID of the vehicle to update", required = true)
        @PathVariable("id") Long vehicleId,
        @Parameter(
            description = "Vehicle status update request containing the new status",
            required = true
        )
        @Valid @RequestBody VehicleStatusUpdateRequest request,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        VehicleResponse updatedVehicle = vehicleService.updateVehicleStatusForStaff(
            vehicleId,
            request.getStatus(),
            userPrincipal.getId()
        );
        return ResponseEntity.ok(updatedVehicle);
    }
}
