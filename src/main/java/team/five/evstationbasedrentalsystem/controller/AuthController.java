package team.five.evstationbasedrentalsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.*;
import team.five.evstationbasedrentalsystem.service.AuthService;
import team.five.evstationbasedrentalsystem.service.LoginService;
import team.five.evstationbasedrentalsystem.service.LogoutService;
import team.five.evstationbasedrentalsystem.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;

import java.time.OffsetDateTime;
import java.util.Date;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins="*")
public class AuthController {

    private final AuthService authService;
    private final LoginService loginService;
    private final LogoutService logoutService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest req) {
        Long id = authService.register(req);
        return ResponseEntity.ok(new RegisterResponse("Registered successfully", id));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req) {
        String token = loginService.authenticate(req.getEmail(), req.getPassword());
        return ResponseEntity.ok(new LoginResponse("Login successful", token));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);

            // Lấy expiry từ JwtUtil
            Date exp = jwtUtil.getExpirationFromToken(token);

            // Lưu token vào blacklist
            logoutService.logout(token, exp.toInstant().atOffset(OffsetDateTime.now().getOffset()));

            return ResponseEntity.ok("Logged out successfully");
        }
        return ResponseEntity.badRequest().body("No token found");
    }
}
