package team.five.evstationbasedrentalsystem.controller.billing;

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
import team.five.evstationbasedrentalsystem.dto.request.billing.StaffBillingRequest;
import team.five.evstationbasedrentalsystem.dto.response.billing.StaffBillingResponse;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.billing.StaffBillingService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/staff/billings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STAFF')")
@Tag(name = "Staff - Billing Management", description = "👷 Staff billing management APIs")
public class StaffBillingController {
    private final StaffBillingService staffBillingService;

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update billing status", description = "Update the status of a billing record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Billing status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Billing not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<StaffBillingResponse> updateBillingStatus(
            @Parameter(description = "ID of the billing record to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "New billing status", required = true)
            @RequestParam BillingStatus status,
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal) {
        // First get the billings for this staff's station to ensure they have access
        List<Billing> stationBillings = staffBillingService.getStationBillings(userPrincipal.getId());

        // Check if the billing belongs to this station
        if (stationBillings.stream().noneMatch(b -> b.getId().equals(id))) {
            throw new ResourceNotFoundException("Billing not found or not accessible");
        }

        // If we get here, the staff has access to this billing
        Billing updated = staffBillingService.updateBillingStatus(id, status);
        return ResponseEntity.ok(new StaffBillingResponse(updated));
    }

    @GetMapping("/station")
    @Operation(summary = "Get station billings", description = "Retrieve all billing records for the staff member's station")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved billing records"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<StaffBillingResponse>> getStationBillings(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal) {
        List<Billing> billings = staffBillingService.getStationBillings(userPrincipal.getId());
        List<StaffBillingResponse> response = billings.stream()
                .map(StaffBillingResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/final-image")
    @Operation(summary = "Add final image to billing", description = "Add or update the final image for a billing record")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Final image added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid image data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "404", description = "Billing not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<StaffBillingResponse> addFinalImage(
            @Parameter(description = "ID of the billing record", required = true)
            @PathVariable Long id,
            @Parameter(description = "Final image details", required = true)
            @Valid @RequestBody StaffBillingRequest request,
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal) {
        // First get the billings for this staff's station to ensure they have access
        List<Billing> stationBillings = staffBillingService.getStationBillings(userPrincipal.getId());

        // Check if the billing belongs to this station
        if (stationBillings.stream().noneMatch(b -> b.getId().equals(id))) {
            throw new ResourceNotFoundException("Billing not found or not accessible");
        }

        // If we get here, the staff has access to this billing
        Billing updated = staffBillingService.addFinalImageToBilling(id, request.getFinalImage());
        return ResponseEntity.ok(new StaffBillingResponse(updated));
    }
}
