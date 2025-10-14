package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.LoginRequest;
import team.five.evstationbasedrentalsystem.dto.request.RefreshRequest;
import team.five.evstationbasedrentalsystem.dto.request.RegisterRequest;
import team.five.evstationbasedrentalsystem.dto.request.StaffLoginRequest;
import team.five.evstationbasedrentalsystem.dto.response.AuthTokensResponse;
import team.five.evstationbasedrentalsystem.dto.response.RegisterResponse;
import team.five.evstationbasedrentalsystem.dto.response.StaffAuthResponse;
import team.five.evstationbasedrentalsystem.entity.RefreshToken;
import team.five.evstationbasedrentalsystem.service.AuthService;
import team.five.evstationbasedrentalsystem.service.LoginService;
import team.five.evstationbasedrentalsystem.service.RefreshTokenService;
import team.five.evstationbasedrentalsystem.service.StaffLoginService;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "APIs for user authentication and authorization")
public class AuthController {

    private final AuthService authService;
    private final LoginService loginService;
    private final StaffLoginService staffLoginService;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid registration data")
    })
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest req) {
        Long id = authService.register(req);
        return ResponseEntity.ok(new RegisterResponse("Registered successfully", id));
    }

    @PostMapping("/staff/login")
    @Operation(summary = "Staff login", description = "Authenticate staff member and return access token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Staff login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<StaffAuthResponse> staffLogin(@RequestBody StaffLoginRequest req) {
        var result = staffLoginService.authenticate(req.getEmail(), req.getPassword());
        var staff = result.staff();
        return ResponseEntity.ok(new StaffAuthResponse(
                "Login successful",
                result.accessToken(),
                staff.getName(),
                staff.getId(),
                staff.getStation().getId()
        ));
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return access and refresh tokens")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<AuthTokensResponse> login(@RequestBody LoginRequest req) {
        var pair = loginService.authenticate(req.getEmail(), req.getPassword());
        return ResponseEntity.ok(new AuthTokensResponse(
                "Login successful", pair.accessToken(), pair.refreshToken(), pair.user().getFullName()
        ));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Get new access and refresh tokens using refresh token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    })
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
    @Operation(summary = "User logout", description = "Revoke refresh token and logout user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logged out successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid refresh token")
    })
    public ResponseEntity<String> logout(@RequestBody RefreshRequest req) {
        // Chỉ cần revoke refresh token (hoặc xóa tất cả refresh của user nếu muốn "logout all devices")
        refreshTokenService.revoke(req.getRefreshToken());
        return ResponseEntity.ok("Logged out");
    }
}
