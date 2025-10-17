package team.five.evstationbasedrentalsystem.controller.vehicle;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.response.VehicleResponse;
import team.five.evstationbasedrentalsystem.enums.VehicleStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.VehicleService;

@RestController
@RequestMapping("/api/staff/vehicles")
@RequiredArgsConstructor
@Tag(name = "Staff - Vehicle Management", description = "👷 Staff vehicle management APIs")
public class StaffVehicleController {
    private final VehicleService vehicleService;

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Update vehicle status",
        description = "Update the status of a vehicle. Available statuses: AVAILABLE, RENTED, MAINTENANCE, RESERVED"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Vehicle status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status value"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role"),
        @ApiResponse(responseCode = "404", description = "Vehicle not found or not in staff's station"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<VehicleResponse> updateVehicleStatus(
        @Parameter(description = "ID of the vehicle to update", required = true)
        @PathVariable("id") Long vehicleId,
        @Parameter(
            description = "New vehicle status (AVAILABLE, RENTED, MAINTENANCE, RESERVED)",
            required = true
        )
        @RequestParam VehicleStatus status,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
        Authentication authentication
    ) {


        VehicleResponse updatedVehicle = vehicleService.updateVehicleStatusForStaff(
            vehicleId,
            status,
            userPrincipal.getId()
        );
        return ResponseEntity.ok(updatedVehicle);
    }
}
