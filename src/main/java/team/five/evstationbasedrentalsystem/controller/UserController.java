package team.five.evstationbasedrentalsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import team.five.evstationbasedrentalsystem.dto.response.ProfileResponse;
import team.five.evstationbasedrentalsystem.dto.request.ProfileUpdateRequest;
import team.five.evstationbasedrentalsystem.security.CustomUserPrincipal;
import team.five.evstationbasedrentalsystem.service.UserService;

@RestController
@RequestMapping({"/api/users", "/api/user"})
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:5173", "http://127.0.0.1:5173", "http://localhost:3000"}, allowCredentials = "true")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    // Lấy profile hiện tại
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMe() {
        Long userId = getCurrentUserId();
        ProfileResponse resp = userService.getProfile(userId);
        return ResponseEntity.ok(resp);
    }

    // Cập nhật profile (info + avatar)
    @PatchMapping(value = "/me", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileResponse> updateMe(
            @RequestPart(value = "data", required = false) ProfileUpdateRequest data,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar) {

        Long userId = getCurrentUserId();
        ProfileUpdateRequest req = (data == null ? new ProfileUpdateRequest() : data);
        ProfileResponse resp = userService.updateProfile(userId, req, avatar);
        return ResponseEntity.ok(resp);
    }

    // Cập nhật profile JSON only (không upload avatar)
    @PatchMapping(value = "/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProfileResponse> updateMeJson(@RequestBody ProfileUpdateRequest data) {
        Long userId = getCurrentUserId();
        ProfileUpdateRequest req = (data == null ? new ProfileUpdateRequest() : data);
        ProfileResponse resp = userService.updateProfile(userId, req, null);
        return ResponseEntity.ok(resp);
    }

    // helper: lấy id user hiện tại từ token
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserPrincipal p = (CustomUserPrincipal) auth.getPrincipal();
        return p.getId();
    }
}
