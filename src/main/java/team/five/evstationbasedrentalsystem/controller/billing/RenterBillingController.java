package team.five.evstationbasedrentalsystem.controller.billing;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import team.five.evstationbasedrentalsystem.dto.request.billing.CreateBillingRequest;
import team.five.evstationbasedrentalsystem.dto.request.billing.BillingPreImageUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.request.billing.BillingFinalImageUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.billing.RenterBillingResponse;
import team.five.evstationbasedrentalsystem.entity.Billing;
import team.five.evstationbasedrentalsystem.enums.BillingStatus;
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
            @ApiResponse(responseCode = "201", description = "Billing created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<RenterBillingResponse> createBilling(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @Parameter(description = "Billing details", required = true)
            @Valid @RequestBody CreateBillingRequest request) {
        RenterBillingResponse created = renterBillingService.createBilling(userPrincipal.getId(), request);
        java.net.URI location = java.net.URI.create("/api/renter/billings/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "List my billings", description = "Retrieve all billing records for the authenticated renter, optionally filter by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved billing records"),
            @ApiResponse(responseCode = "403", description = "Unauthorized access"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<RenterBillingResponse>> listMyBillings(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @RequestParam(value = "status", required = false) BillingStatus status) {
        return ResponseEntity.ok(renterBillingService.getRenterBillings(userPrincipal.getId(), status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get billing detail", description = "Get a single billing detail for the authenticated renter")
    public ResponseEntity<RenterBillingResponse> getBillingDetail(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @PathVariable("id") Long billingId) {
        return ResponseEntity.ok(renterBillingService.getRenterBillingDetail(userPrincipal.getId(), billingId));
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Get billing status", description = "Quick status snapshot for payment polling flows")
    public ResponseEntity<java.util.Map<String, Object>> getBillingStatus(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @PathVariable("id") Long billingId
    ) {
        RenterBillingResponse detail = renterBillingService.getRenterBillingDetail(userPrincipal.getId(), billingId);
        java.util.Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("billingId", detail.getId());
        payload.put("status", detail.getStatus());
        payload.put("vehicleId", detail.getVehicleId());
        payload.put("lockExpiredAt", detail.getLockExpiredAt());
        payload.put("paymentExpiredAt", detail.getPaymentExpiredAt());
        payload.put("currentOrderCode", detail.getCurrentOrderCode());
        payload.put("vehicleLicensePlate", detail.getVehicleLicensePlate());
        payload.put("vehicleModel", detail.getVehicleModel());
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/history")
    @Operation(summary = "Billing history (DONE/CANCELLED)", description = "Return all bills with status DONE or CANCELLED for the authenticated renter")
    public ResponseEntity<List<RenterBillingResponse>> getHistory(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        return ResponseEntity.ok(
                renterBillingService.getRenterHistory(userPrincipal.getId())
        );
    }
    
    @GetMapping("/{id}/check-in/qr")
    @Operation(summary = "Get check-in QR payload", description = "Returns a small payload that FE can render as a QR for staff to check-in.")
    public ResponseEntity<java.util.Map<String, Object>> getCheckInQr(
            @AuthenticationPrincipal CustomAccountPrincipal principal,
            @PathVariable("id") Long billingId
    ) {
        // Ensure billing belongs to renter; reuse detail method for validation
        renterBillingService.getRenterBillingDetail(principal.getId(), billingId);
        java.util.Map<String, Object> payload = java.util.Map.of(
                "type", "checkin",
                "billingId", billingId
        );
        return ResponseEntity.ok(java.util.Map.of(
                "qrPayload", payload
        ));
    }

    @PostMapping(value = "/{id}/check-in", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Request check-in",
            description = "Renter uploads a preImage to request check-in. Status remains PAYED. Staff will approve check-in via staff endpoints to move to RENTING.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Check-in request recorded"),
            @ApiResponse(responseCode = "400", description = "Pre image is required"),
            @ApiResponse(responseCode = "404", description = "Billing not found"),
            @ApiResponse(responseCode = "409", description = "Billing must be PAYED to request check-in")
    })
    public ResponseEntity<RenterBillingResponse> checkIn(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @PathVariable("id") Long billingId,
            @ModelAttribute BillingPreImageUpdateRequest body
    ) {
        if (body == null || body.getPreImage() == null || body.getPreImage().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pre image file is required");
        }
        RenterBillingResponse updated =
                renterBillingService.renterCheckIn(userPrincipal.getId(), billingId, body.getPreImage());
        return ResponseEntity.ok(updated);
    }

    @PostMapping(value = "/{id}/check-out", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Check-out (request return)", description = "Renter uploads final-image to request return. Staff will inspect and finalize; status won't change here.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Return requested; awaiting staff inspection"),
            @ApiResponse(responseCode = "400", description = "Final image is required"),
            @ApiResponse(responseCode = "404", description = "Billing not found"),
            @ApiResponse(responseCode = "409", description = "Invalid billing status for check-out")
    })
    public ResponseEntity<RenterBillingResponse> checkOut(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @PathVariable("id") Long billingId,
            @ModelAttribute BillingFinalImageUpdateRequest body
    ) {
        if (body == null || body.getFinalImage() == null || body.getFinalImage().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Final image file is required");
        }
        RenterBillingResponse updated =
                renterBillingService.renterCheckOut(userPrincipal.getId(), billingId, body.getFinalImage());
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel billing", description = "Cancel a billing that is in WAITING status. This action is only available for the authenticated renter who owns the billing.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Billing cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Billing not found for the current user"),
            @ApiResponse(responseCode = "409", description = "Billing cannot be cancelled (must be in WAITING status)")
    })
    public ResponseEntity<RenterBillingResponse> cancelBilling(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @PathVariable("id") Long billingId) {
        RenterBillingResponse updated = renterBillingService.cancelBilling(userPrincipal.getId(), billingId);
        return ResponseEntity.ok(updated);
    }
}
