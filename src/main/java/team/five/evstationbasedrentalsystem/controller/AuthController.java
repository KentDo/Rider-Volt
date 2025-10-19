package team.five.evstationbasedrentalsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.request.login.AdminLoginRequest;
import team.five.evstationbasedrentalsystem.dto.request.login.RenterLoginRequest;
import team.five.evstationbasedrentalsystem.dto.request.RefreshRequest;
import team.five.evstationbasedrentalsystem.dto.request.RegisterRequest;
import team.five.evstationbasedrentalsystem.dto.request.login.StaffLoginRequest;
import team.five.evstationbasedrentalsystem.dto.response.login.AdminAuthResponse;
import team.five.evstationbasedrentalsystem.dto.response.login.RenterAuthResponse;
import team.five.evstationbasedrentalsystem.dto.response.RegisterResponse;
import team.five.evstationbasedrentalsystem.dto.response.login.StaffAuthResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.RefreshToken;
<<<<<<< HEAD
import team.five.evstationbasedrentalsystem.service.login.AdminLoginService;
import team.five.evstationbasedrentalsystem.service.AuthService;
import team.five.evstationbasedrentalsystem.service.login.RenterLoginService;
import team.five.evstationbasedrentalsystem.service.RefreshTokenService;
import team.five.evstationbasedrentalsystem.service.login.StaffLoginService;
=======
import team.five.evstationbasedrentalsystem.service.*;
>>>>>>> 17102080e9474d43959114f83b7190342cd9a492
import team.five.evstationbasedrentalsystem.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import team.five.evstationbasedrentalsystem.service.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "APIs for user authentication and authorization")
public class AuthController {

    private final AuthService authService;
    private final RenterLoginService renterLoginService;
    private final StaffLoginService staffLoginService;
    private final AdminLoginService adminLoginService;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtil jwtUtil;
    private final RecaptchaService recaptchaService; // 👈 thêm dòng này

    // 🔹 Register
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account (with reCAPTCHA verification)")
    @ApiResponses(value = {
<<<<<<< HEAD
            @ApiResponse(responseCode = "200", description = "Renter registered successfully"),
=======
            @ApiResponse(responseCode = "200", description = "User registered successfully"),
>>>>>>> 17102080e9474d43959114f83b7190342cd9a492
            @ApiResponse(responseCode = "400", description = "Invalid registration data or reCAPTCHA failed")
    })
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest req, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        boolean validCaptcha = recaptchaService.verify(req.getRecaptchaToken(), clientIp);

        if (!validCaptcha) {
            return ResponseEntity.badRequest().body(
                    new RegisterResponse("Invalid reCAPTCHA", null)
            );
        }

        Long id = authService.register(req);
        return ResponseEntity.ok(new RegisterResponse("Registered successfully", id));
    }

    // 🔹 Staff Login (không cần reCAPTCHA)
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
                staff.getStation() != null ? staff.getStation().getId() : null
        ));
    }

    // 🔹 User Login
<<<<<<< HEAD
    @PostMapping("/renter/login")
    @Operation(summary = "Renter login", description = "Authenticate renter and return access and refresh tokens (with reCAPTCHA verification)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Invalid reCAPTCHA"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<RenterAuthResponse> renterLogin(@RequestBody RenterLoginRequest req, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        boolean validCaptcha = recaptchaService.verify(req.getRecaptchaToken(), clientIp);

        if (!validCaptcha) {
            return ResponseEntity.badRequest().body(
                    new RenterAuthResponse("Invalid reCAPTCHA", null, null, null,null)
            );
        }
        var pair = renterLoginService.authenticate(req.getEmail(), req.getPassword());
        Account renter = pair.renter();
        return ResponseEntity.ok(new RenterAuthResponse(
                "Login successful",
                pair.accessToken(),
                pair.refreshToken(),
                renter.getName(),
                renter.getStatus()
        ));
    }

    @PostMapping("/admin/login")
    @Operation(summary = "Admin login", description = "Authenticate admin and return access and refresh tokens")
=======
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return access and refresh tokens (with reCAPTCHA verification)")
>>>>>>> 17102080e9474d43959114f83b7190342cd9a492
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Invalid reCAPTCHA"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
<<<<<<< HEAD
    public ResponseEntity<AdminAuthResponse> adminLogin(@RequestBody AdminLoginRequest req) {
        var pair = adminLoginService.authenticate(req.getEmail(), req.getPassword());
        Account admin = pair.admin();
        return ResponseEntity.ok(new AdminAuthResponse(
                "Login successful",
                pair.accessToken(),
                pair.refreshToken(),
                admin.getName(),
                admin.getId()
=======
    public ResponseEntity<AuthTokensResponse> login(@RequestBody LoginRequest req, HttpServletRequest request) {
        String clientIp = getClientIp(request);
        boolean validCaptcha = recaptchaService.verify(req.getRecaptchaToken(), clientIp);

        if (!validCaptcha) {
            return ResponseEntity.badRequest().body(
                    new AuthTokensResponse("Invalid reCAPTCHA", null, null, null)
            );
        }

        var pair = loginService.authenticate(req.getEmail(), req.getPassword());
        return ResponseEntity.ok(new AuthTokensResponse(
                "Login successful", pair.accessToken(), pair.refreshToken(), pair.user().getFullName()
>>>>>>> 17102080e9474d43959114f83b7190342cd9a492
        ));
    }

    // 🔹 Refresh token
    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Get new access and refresh tokens using refresh token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token")
    })
    public ResponseEntity<RenterAuthResponse> refresh(@RequestBody RefreshRequest req) {
        RefreshToken rt = refreshTokenService.validate(req.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Invalid or expired refresh token"));

<<<<<<< HEAD
        Account account = rt.getAccount();
=======
        refreshTokenService.revoke(rt.getToken());
        String newAccess = jwtUtil.generateToken(rt.getUser().getEmail());
        String newRefresh = refreshTokenService.create(rt.getUser()).getToken();
        String userName = jwtUtil.generateToken(rt.getUser().getFullName());
>>>>>>> 17102080e9474d43959114f83b7190342cd9a492

        // Revoke old refresh token and create new ones
        refreshTokenService.revoke(rt.getToken());
        String newAccessToken = jwtUtil.generateToken("RENTER:" + account.getEmail());
        String newRefreshToken = refreshTokenService.create(account).getToken();

        return ResponseEntity.ok(new RenterAuthResponse(
                "Token refreshed",
                newAccessToken,
                newRefreshToken,
                account.getName(),
                account.getStatus()
        ));
    }

    // 🔹 Logout
    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Revoke refresh token and logout user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logged out successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid refresh token")
    })
    public ResponseEntity<String> logout(@RequestBody RefreshRequest req) {
<<<<<<< HEAD
        // Revoke refresh token
=======
>>>>>>> 17102080e9474d43959114f83b7190342cd9a492
        refreshTokenService.revoke(req.getRefreshToken());
        return ResponseEntity.ok("Logged out");
    }

    private String getClientIp(HttpServletRequest request) {
        String header = request.getHeader("X-Forwarded-For");
        if (header != null && !header.isBlank()) return header.split(",")[0].trim();
        return request.getRemoteAddr();
    }
}
