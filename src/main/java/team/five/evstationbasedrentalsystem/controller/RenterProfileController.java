package team.five.evstationbasedrentalsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.dto.request.RenterUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.RenterProfileResponse;
import team.five.evstationbasedrentalsystem.dto.response.billing.RenterBillingResponse;
import team.five.evstationbasedrentalsystem.service.RenterService;

import java.util.List;

@RestController
@RequestMapping("/api/renter")
@PreAuthorize("hasRole('RENTER')")
@RequiredArgsConstructor
public class RenterProfileController {
    private final RenterService renterService;

    // Lấy profile hiện tại
    @GetMapping("/me")
    public ResponseEntity<RenterProfileResponse> getMe() {
        Long userId = getCurrentUserId();
        RenterProfileResponse resp = renterService.getProfile(userId);
        return ResponseEntity.ok(resp);
    }

    // Cập nhật profile (info + avatar)
    @PatchMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RenterProfileResponse> updateMe(
            @RequestPart(value = "data", required = false) RenterUpdateRequest data,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        Long userId = getCurrentUserId();
        RenterProfileResponse resp = renterService.updateProfile(userId, data, avatar);
        return ResponseEntity.ok(resp);
    }

    // Cập nhật profile JSON only (không upload avatar)
    @PatchMapping(value = "/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RenterProfileResponse> updateMeJson(@RequestBody RenterUpdateRequest data) {
        Long userId = getCurrentUserId();
        RenterProfileResponse resp = renterService.updateProfile(userId, data, null);
        return ResponseEntity.ok(resp);
    }

    // Upload GPLX (driver's license)
    @PostMapping(value = "/gplx", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RenterProfileResponse> uploadGPLX(
            @RequestPart("gplx") MultipartFile gplx) {
        Long userId = getCurrentUserId();
        RenterProfileResponse resp = renterService.updateGPLX(userId, gplx);
        return ResponseEntity.ok(resp);
    }

    // Upload CCCD (identity card)
    @PostMapping(value = "/cccd", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RenterProfileResponse> uploadCCCD(
            @RequestPart("cccd") MultipartFile cccd) {
        Long userId = getCurrentUserId();
        RenterProfileResponse resp = renterService.updateCCCD(userId, cccd);
        return ResponseEntity.ok(resp);
    }

    // Get billing history with optional status filter
    @GetMapping("/billings")
    public ResponseEntity<List<RenterBillingResponse>> getBillingHistory(
            @RequestParam(required = false) String status) {
        Long userId = getCurrentUserId();
        List<RenterBillingResponse> billings = renterService.getBillingHistory(userId, status);
        return ResponseEntity.ok(billings);
    }

    private Long getCurrentUserId() {
        // This should be implemented to get the current user's ID from security context
        return null; // Placeholder
    }
}
