package team.five.evstationbasedrentalsystem.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;
import team.five.evstationbasedrentalsystem.dto.request.RenterUpdateRequest;
import team.five.evstationbasedrentalsystem.dto.response.RenterProfileResponse;
import team.five.evstationbasedrentalsystem.dto.response.billing.RenterBillingResponse;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.RenterService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/renter")
@PreAuthorize("hasRole('RENTER')")
@RequiredArgsConstructor
public class RenterProfileController {
    private final RenterService renterService;
    private final AccountRepository accountRepository;
    private final ObjectMapper objectMapper;

    @GetMapping("/me")
    public ResponseEntity<RenterProfileResponse> getMe(
            @AuthenticationPrincipal CustomAccountPrincipal principal) {
        System.out.println(">>> /api/renter/me principal=" + principal);
        Long renterId = resolveAccountId(principal);
        System.out.println(">>> /api/renter/me resolved renterId=" + renterId);
        RenterProfileResponse resp = renterService.getProfile(renterId);
        System.out.println(">>> /api/renter/me response built for id=" + renterId);
        return ResponseEntity.ok(resp);
    }

    // Cập nhật profile (info + avatar)
    @PatchMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RenterProfileResponse> updateMe(
            @AuthenticationPrincipal CustomAccountPrincipal userPrincipal,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "password", required = false) String password,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {
        RenterUpdateRequest data = new RenterUpdateRequest(phone, name, password);
        RenterProfileResponse resp = renterService.updateProfile(userPrincipal.getId(), data, avatar);
        return ResponseEntity.ok(resp);
    }

    // PUT /api/renter/me/avatar was removed per request; use PATCH /api/renter/me with avatar part instead.

    @PostMapping(value = "/gplx", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RenterProfileResponse> uploadGPLX(
            @AuthenticationPrincipal CustomAccountPrincipal principal,
            @RequestPart("gplx") MultipartFile gplx) {
        Long renterId = resolveAccountId(principal);
        return ResponseEntity.ok(renterService.updateGPLX(renterId, gplx));
    }

    @PostMapping(value = "/cccd", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RenterProfileResponse> uploadCCCD(
            @AuthenticationPrincipal CustomAccountPrincipal principal,
            @RequestPart("cccd") MultipartFile cccd) {
        Long renterId = resolveAccountId(principal);
        return ResponseEntity.ok(renterService.updateCCCD(renterId, cccd));
    }

    // Legacy GET /api/renter/billings endpoint has been removed to avoid
    // ambiguous mapping with RenterBillingController. Please use
    // RenterBillingController's endpoints instead.

    private Long resolveAccountId(CustomAccountPrincipal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is missing");
        }

        Long id = principal.getId();
        if (id != null) {
            return id;
        }

        return accountRepository.findByEmail(principal.getUsername())
                .map(account -> {
                    if (account.getId() == null) {
                        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Account id is missing");
                    }
                    return account.getId();
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account not found"));
    }

    private ParsedUpdatePayload extractPayload(HttpServletRequest request) {
        try {
            String contentType = request.getContentType();
            if (contentType != null && contentType.startsWith(MediaType.MULTIPART_FORM_DATA_VALUE)) {
                if (!(request instanceof MultipartHttpServletRequest multiRequest)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Multipart request expected");
                }
                String dataJson = multiRequest.getParameter("data");
                RenterUpdateRequest updateRequest = parseJson(dataJson);
                MultipartFile avatar = multiRequest.getFile("avatar");
                return new ParsedUpdatePayload(updateRequest, avatar);
            }

            ServletInputStream inputStream = request.getInputStream();
            byte[] bodyBytes = StreamUtils.copyToByteArray(inputStream);
            String encoding = request.getCharacterEncoding();
            String body = bodyBytes.length == 0 ? "" :
                    new String(bodyBytes, encoding == null ? StandardCharsets.UTF_8 : java.nio.charset.Charset.forName(encoding));
            RenterUpdateRequest updateRequest = parseJson(body);
            return new ParsedUpdatePayload(updateRequest, null);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to read request payload", e);
        }
    }

    private RenterUpdateRequest parseJson(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, RenterUpdateRequest.class);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request payload", e);
        }
    }

    private record ParsedUpdatePayload(RenterUpdateRequest request, MultipartFile avatar) {}
}
