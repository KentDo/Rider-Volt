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
import team.five.evstationbasedrentalsystem.dto.request.billing.BillingFinalImageUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.request.billing.BillingPreImageUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.billing.StaffBillingResponse;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.BillingService;

@RestController
@RequestMapping("/api/staff/billings")
@RequiredArgsConstructor
@Tag(name = "Staff - Billing Management", description = "👷 Staff billing management APIs")
public class StaffBillingController {
    private final BillingService billingService;

    @PatchMapping("/{id}/pre-image")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Update billing pre-image",
        description = "Update the pre-image URL for a billing record. Staff can only update billings for vehicles in their station."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Pre-image updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data or validation error"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role"),
        @ApiResponse(responseCode = "404", description = "Billing not found or not in staff's station"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<StaffBillingResponse> updateBillingPreImage(
        @Parameter(description = "ID of the billing to update", required = true)
        @PathVariable("id") Long billingId,
        @Parameter(
            description = "Pre-image update request containing the new image URL",
            required = true
        )
        @Valid @RequestBody BillingPreImageUpdateRequest request,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        StaffBillingResponse updatedBilling = billingService.updatePreImageForStaff(
            billingId,
            request.getPreImage(),
            userPrincipal.getId()
        );
        return ResponseEntity.ok(updatedBilling);
    }

    @PatchMapping("/{id}/final-image")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Update billing final-image",
        description = "Update the final-image URL for a billing record. Staff can only update billings for vehicles in their station."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Final-image updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data or validation error"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role"),
        @ApiResponse(responseCode = "404", description = "Billing not found or not in staff's station"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<StaffBillingResponse> updateBillingFinalImage(
        @Parameter(description = "ID of the billing to update", required = true)
        @PathVariable("id") Long billingId,
        @Parameter(
            description = "Final-image update request containing the new image URL",
            required = true
        )
        @Valid @RequestBody BillingFinalImageUpdateRequest request,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        StaffBillingResponse updatedBilling = billingService.updateFinalImageForStaff(
            billingId,
            request.getFinalImage(),
            userPrincipal.getId()
        );
        return ResponseEntity.ok(updatedBilling);
    }
}
