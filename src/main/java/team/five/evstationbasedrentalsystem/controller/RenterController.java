package team.five.evstationbasedrentalsystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.five.evstationbasedrentalsystem.dto.LoginRequest;
import team.five.evstationbasedrentalsystem.dto.LoginResponse;
import team.five.evstationbasedrentalsystem.exception.ForbiddenException;
import team.five.evstationbasedrentalsystem.exception.UnauthorizedException;
import team.five.evstationbasedrentalsystem.service.AuthenticationService;

@RestController
@RequestMapping("/api/renter")
public class RenterController {

    @Autowired
    private AuthenticationService authenticationService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authenticationService.authenticateRenter(loginRequest);
            return ResponseEntity.ok(response);
        } catch (UnauthorizedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Invalid email or password"));
        } catch (ForbiddenException e) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse("Access denied"));
        }
    }

    // Inner class for error response
    private static class ErrorResponse {
        private final String error;

        public ErrorResponse(String error) {
            this.error = error;
        }

        public String getError() {
            return error;
        }
    }
}