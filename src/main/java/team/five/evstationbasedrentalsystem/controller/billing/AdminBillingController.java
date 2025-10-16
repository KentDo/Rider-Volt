package team.five.evstationbasedrentalsystem.controller.billing;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.response.billing.AdminBillingResponse;
import team.five.evstationbasedrentalsystem.service.billing.AdminBillingService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/billings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Billing Management", description = "👨‍💼 Administrator billing management APIs")
public class AdminBillingController {
    private final AdminBillingService adminBillingService;

    @GetMapping
    @Operation(summary = "Get all billings", description = "Retrieve all billing records in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved all billing records"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<AdminBillingResponse>> getAllBillings() {
        return ResponseEntity.ok(adminBillingService.getAllBillings());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get billing by ID", description = "Retrieve a specific billing record by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the billing record"),
            @ApiResponse(responseCode = "404", description = "Billing record not found"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<AdminBillingResponse> getBillingById(
            @Parameter(description = "ID of the billing record to retrieve", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(adminBillingService.getBillingById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete billing", description = "Delete a billing record from the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Billing record deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Billing record not found"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> deleteBilling(
            @Parameter(description = "ID of the billing record to delete", required = true)
            @PathVariable Long id) {
        adminBillingService.deleteBilling(id);
        return ResponseEntity.noContent().build();
    }
}
