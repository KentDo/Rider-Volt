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
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.billing.StaffBillingService;

import java.util.List;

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
    public ResponseEntity<Billing> updateBillingStatus(
            @Parameter(description = "ID of the billing record to update", required = true)
            @PathVariable Long id,
            @Parameter(description = "New billing status", required = true)
            @RequestParam BillingStatus status) {
        return ResponseEntity.ok(staffBillingService.updateBillingStatus(id, status));
    }

    @GetMapping("/station")
    @Operation(summary = "Get station billings", description = "Retrieve all billing records for the staff member's station")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved billing records"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<Billing>> getStationBillings(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal) {
        return ResponseEntity.ok(staffBillingService.getStationBillings(userPrincipal.getId()));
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
    public ResponseEntity<Billing> addFinalImage(
            @Parameter(description = "ID of the billing record", required = true)
            @PathVariable Long id,
            @Parameter(description = "Final image details", required = true)
            @Valid @RequestBody StaffBillingRequest request) {
        return ResponseEntity.ok(staffBillingService.addFinalImageToBilling(id, request.getFinalImage()));
    }
}
