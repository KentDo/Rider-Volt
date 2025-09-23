package team.five.evstationbasedrentalsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.*;
import team.five.evstationbasedrentalsystem.entity.RefreshToken;
import team.five.evstationbasedrentalsystem.service.AuthService;
import team.five.evstationbasedrentalsystem.service.LoginService;
import team.five.evstationbasedrentalsystem.service.RefreshTokenService;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins="*")
public class AuthController {

    private final AuthService authService;
    private final LoginService loginService;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest req) {
        Long id = authService.register(req);
        return ResponseEntity.ok(new RegisterResponse("Registered successfully", id));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthTokensResponse> login(@RequestBody LoginRequest req) {
        var pair = loginService.authenticate(req.getEmail(), req.getPassword());
        return ResponseEntity.ok(new AuthTokensResponse(
                "Login successful", pair.accessToken(), pair.refreshToken(), pair.user().getFullName()
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthTokensResponse> refresh(@RequestBody RefreshRequest req) {
        RefreshToken rt = refreshTokenService.validate(req.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Invalid or expired refresh token"));

        // Có thể rotate (tạo refresh mới và revoke cái cũ) – an toàn hơn:
        refreshTokenService.revoke(rt.getToken());
        String newAccess = jwtUtil.generateToken(rt.getUser().getEmail());
        String newRefresh = refreshTokenService.create(rt.getUser()).getToken();
        String userName = jwtUtil.generateToken(rt.getUser().getFullName());

        return ResponseEntity.ok(new AuthTokensResponse(
                "Token refreshed", newAccess, newRefresh, userName
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestBody RefreshRequest req) {
        // Chỉ cần revoke refresh token (hoặc xóa tất cả refresh của user nếu muốn “logout all devices”)
        refreshTokenService.revoke(req.getRefreshToken());
        return ResponseEntity.ok("Logged out");
    }
}
