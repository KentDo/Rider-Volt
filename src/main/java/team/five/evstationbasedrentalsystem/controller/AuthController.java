package team.five.evstationbasedrentalsystem.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.five.evstationbasedrentalsystem.dto.*;
import team.five.evstationbasedrentalsystem.service.AuthService;
import team.five.evstationbasedrentalsystem.service.LoginService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins="*")
public class AuthController {
    private final AuthService authService;
    private final LoginService loginService;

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
}
