package team.five.evstationbasedrentalsystem.controller;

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
import team.five.evstationbasedrentalsystem.dto.request.AccountStatusUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.AccountResponse;
import team.five.evstationbasedrentalsystem.dto.response.RenterInfoResponse;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.AccountService;

import java.util.List;

@RestController
@RequestMapping("/api/staff/accounts")
@RequiredArgsConstructor
@Tag(name = "Staff - Account Management", description = "👷 Staff account management APIs")
public class StaffAccountController {
    private final AccountService accountService;

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Update customer account status",
        description = "Update the status of a customer account. Staff can manage customer accounts. Available statuses: ACTIVE, INACTIVE, VERIFIED"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Account status updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid status value or validation error. Valid statuses are: ACTIVE, INACTIVE, VERIFIED"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role or trying to modify non-customer account"),
        @ApiResponse(responseCode = "404", description = "Account not found"),
        @ApiResponse(responseCode = "409", description = "Conflict - Cannot update non-RENTER account or own account"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AccountResponse> updateAccountStatus(
        @Parameter(description = "ID of the customer account to update", required = true, example = "1")
        @PathVariable("id") Long accountId,
        @Parameter(
            description = "Account status update request containing the new status. Valid values: ACTIVE (activate account), INACTIVE (deactivate account), VERIFIED (mark account as verified)",
            required = true
        )
        @Valid @RequestBody AccountStatusUpdateRequest request,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        AccountResponse updatedAccount = accountService.updateAccountStatusForStaff(
            accountId,
            request.getStatus(),
            userPrincipal.getId()
        );
        return ResponseEntity.ok(updatedAccount);
    }

    @GetMapping("/renters")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Get all renter accounts",
        description = "Retrieve a list of all users with RENTER role. Excludes password and role information for security."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved list of renters"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<RenterInfoResponse>> getAllRenters() {
        List<RenterInfoResponse> renters = accountService.getAllRenters();
        return ResponseEntity.ok(renters);
    }
}
