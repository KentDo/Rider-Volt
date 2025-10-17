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
import team.five.evstationbasedrentalsystem.dto.request.billing.CreateBillingRequest;
import team.five.evstationbasedrentalsystem.dto.response.billing.RenterBillingResponse;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.billing.RenterBillingService;

import java.util.List;

@RestController
@RequestMapping("/api/renter/billings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('RENTER')")
@Tag(name = "Renter - Billing", description = "👤 Renter billing and payment APIs")
public class RenterBillingController {
    private final RenterBillingService renterBillingService;

    @PostMapping
    @Operation(summary = "Create billing", description = "Create a new billing record for the authenticated renter")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Billing created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<RenterBillingResponse> createBilling(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @Parameter(description = "Billing details", required = true)
            @Valid @RequestBody CreateBillingRequest request) {
        return ResponseEntity.ok(renterBillingService.createBilling(userPrincipal.getId(), request));
    }

    @GetMapping("/my-billings")
    @Operation(summary = "Get my billings", description = "Retrieve all billing records for the authenticated renter")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved billing records"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<RenterBillingResponse>> getMyBillings(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal) {
        return ResponseEntity.ok(renterBillingService.getRenterBillings(userPrincipal.getId()));
    }
}
