package team.five.evstationbasedrentalsystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import team.five.evstationbasedrentalsystem.dto.LoginRequest;
import team.five.evstationbasedrentalsystem.dto.LoginResponse;
import team.five.evstationbasedrentalsystem.service.LoginService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LoginController {
    
    @Autowired
    private LoginService loginService;
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        String token = loginService.authenticate(loginRequest.getEmail(), loginRequest.getPassword());
        
        if (token != null) {
            LoginResponse response = new LoginResponse("Login successful", token);
            return ResponseEntity.ok(response);
        } else {
            LoginResponse response = new LoginResponse("Invalid email or password", null);
            return ResponseEntity.status(401).body(response);
        }
    }
}