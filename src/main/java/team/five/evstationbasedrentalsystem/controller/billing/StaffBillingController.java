package team.five.evstationbasedrentalsystem.controller.billing;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import team.five.evstationbasedrentalsystem.dto.request.billing.BillingFinalImageUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.request.billing.BillingPreImageUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.request.billing.ReturnInspectionRequest;
import team.five.evstationbasedrentalsystem.dto.request.billing.StaffCheckInRequest;
import team.five.evstationbasedrentalsystem.dto.response.billing.StaffBillingResponse;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.BillingService;

@RestController
@RequestMapping("/api/staff/billings")
@RequiredArgsConstructor
@Tag(name = "Staff - Billing Management", description = "👷 Staff billing management APIs")
public class StaffBillingController {
    private final BillingService billingService;

    @GetMapping("/station")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
            summary = "List billings for staff's station",
            description = "Return all billings for vehicles in the staff's station."
    )
    public ResponseEntity<java.util.List<StaffBillingResponse>> listStationBillings(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        java.util.List<StaffBillingResponse> billings =
                billingService.getBillingsForStaffStation(userPrincipal.getId());
        return ResponseEntity.ok(billings);
    }

    @PatchMapping(value = "/{id}/pre-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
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
        @ModelAttribute BillingPreImageUpdateRequest request,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        if (request == null || request.getPreImage() == null || request.getPreImage().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pre image file is required");
        }
        StaffBillingResponse updatedBilling = billingService.updatePreImageForStaff(
            billingId,
            request.getPreImage(),
            userPrincipal.getId()
        );
        return ResponseEntity.ok(updatedBilling);
    }

    @PatchMapping(value = "/{id}/final-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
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
        @ModelAttribute BillingFinalImageUpdateRequest request,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        if (request == null || request.getFinalImage() == null || request.getFinalImage().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Final image file is required");
        }
        StaffBillingResponse updatedBilling = billingService.updateFinalImageForStaff(
            billingId,
            request.getFinalImage(),
            userPrincipal.getId()
        );
        return ResponseEntity.ok(updatedBilling);
    }

    @PostMapping("/{id}/approve-payment")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Approve customer payment (manual)",
        description = "Manually approve a customer's payment to move billing from WAITING to PAYED. Staff can only approve billings in their own station. Use this when auto webhook isn't available or for on-site payments. Vehicle status will be changed to BOOKED after payment approval."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payment approved; billing is now PAYED"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden - not staff"),
        @ApiResponse(responseCode = "404", description = "Billing not found in staff's station"),
        @ApiResponse(responseCode = "409", description = "Invalid state - only WAITING can be approved")
    })
    public ResponseEntity<StaffBillingResponse> approvePayment(
        @PathVariable("id") Long billingId,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        StaffBillingResponse updated = billingService.approvePaymentForStaff(billingId, userPrincipal.getId());
        return ResponseEntity.ok(updated);
    }

    @PostMapping(value = "/{id}/inspect-return", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Inspect returned vehicle",
        description = "Staff inspects return. Always sets billing status to DONE and vehicle status to MAINTENANCE regardless of penalty amount."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Inspection recorded; billing status set to DONE and vehicle to MAINTENANCE"),
        @ApiResponse(responseCode = "409", description = "Invalid state - only RENTING can be inspected"),
        @ApiResponse(responseCode = "404", description = "Billing not found in staff's station")
    })
    public ResponseEntity<StaffBillingResponse> inspectReturn(
            @PathVariable("id") Long billingId,
            @ModelAttribute ReturnInspectionRequest request,
            @AuthenticationPrincipal CustomAccountPrincipal principal
    ) {
        if (request == null || request.getFinalImage() == null || request.getFinalImage().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Final image file is required");
        }
        StaffBillingResponse resp = billingService.inspectReturnForStaff(
                billingId,
                principal.getId(),
                request.getFinalImage(),
                request.getPenaltyCost(),
                request.getNote()
        );
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/{id}/approve-penalty")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(summary = "Approve penalty payment", description = "After renter pays penalty out-of-band, staff approves to finalize billing -> DONE")
    public ResponseEntity<StaffBillingResponse> approvePenalty(
            @PathVariable("id") Long billingId,
            @AuthenticationPrincipal CustomAccountPrincipal principal
    ) {
        StaffBillingResponse resp = billingService.approvePenaltyForStaff(billingId, principal.getId());
        return ResponseEntity.ok(resp);
    }

    @PostMapping(value = "/{id}/check-in", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STAFF')")
    @Operation(summary = "Check-in by billing id",
               description = "Scan QR (billing id) or enter id to move PAYED -> RENTING; optionally set preImage and contract images.")
    public ResponseEntity<StaffBillingResponse> checkInById(
            @PathVariable("id") Long billingId,
            @ModelAttribute StaffCheckInRequest body,
            @AuthenticationPrincipal CustomAccountPrincipal principal
    ) {
        StaffBillingResponse resp = billingService.checkInForStaff(
                billingId,
                principal.getId(),
                body != null ? body.getPreImage() : null,
                body != null ? body.getContractBeforeImage() : null,
                body != null ? body.getContractAfterImage() : null
        );
        return ResponseEntity.ok(resp);
    }

    @PatchMapping(value = "/{id}/contract-before-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STAFF')")
    @Operation(summary = "Update contract before image", description = "Upload contract image before signing")
    public ResponseEntity<StaffBillingResponse> updateContractBeforeImage(
            @PathVariable("id") Long billingId,
            @RequestParam("contractBeforeImage") MultipartFile contractBeforeImage,
            @AuthenticationPrincipal CustomAccountPrincipal principal
    ) {
        StaffBillingResponse resp = billingService.updateContractBeforeImageForStaff(billingId, contractBeforeImage, principal.getId());
        return ResponseEntity.ok(resp);
    }

    @PatchMapping(value = "/{id}/contract-after-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STAFF')")
    @Operation(summary = "Update contract after image", description = "Upload contract image after signing")
    public ResponseEntity<StaffBillingResponse> updateContractAfterImage(
            @PathVariable("id") Long billingId,
            @RequestParam("contractAfterImage") MultipartFile contractAfterImage,
            @AuthenticationPrincipal CustomAccountPrincipal principal
    ) {
        StaffBillingResponse resp = billingService.updateContractAfterImageForStaff(billingId, contractAfterImage, principal.getId());
        return ResponseEntity.ok(resp);
    }


    // ✅ API 1: Lấy tất cả billing theo số điện thoại
    @GetMapping("/by-phone")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Get all billings by phone number",
        description = "Get all billings for a specific phone number in staff's station. Returns billings in all statuses that the staff manages."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Billings retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role or is not assigned to any station"),
        @ApiResponse(responseCode = "404", description = "Staff not found or not assigned to any station"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<java.util.List<StaffBillingResponse>> getBillingsByPhone(
        @Parameter(description = "Customer phone number", required = true, example = "0123456789")
        @RequestParam("phone") String phone,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        java.util.List<StaffBillingResponse> billings = billingService.getBillingsByPhoneForStaff(phone, userPrincipal.getId());
        return ResponseEntity.ok(billings);
    }

    // ✅ API 2: Lấy tất cả billing theo email
    @GetMapping("/by-email")
    @PreAuthorize("hasRole('STAFF')")
    @Operation(
        summary = "Get all billings by email address",
        description = "Get all billings for a specific email address in staff's station. Returns billings in all statuses that the staff manages."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Billings retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing authentication token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - User does not have staff role or is not assigned to any station"),
        @ApiResponse(responseCode = "404", description = "Staff not found or not assigned to any station"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<java.util.List<StaffBillingResponse>> getBillingsByEmail(
        @Parameter(description = "Customer email address", required = true, example = "customer@example.com")
        @RequestParam("email") String email,
        @AuthenticationPrincipal CustomAccountPrincipal userPrincipal
    ) {
        java.util.List<StaffBillingResponse> billings = billingService.getBillingsByEmailForStaff(email, userPrincipal.getId());
        return ResponseEntity.ok(billings);
    }
}

