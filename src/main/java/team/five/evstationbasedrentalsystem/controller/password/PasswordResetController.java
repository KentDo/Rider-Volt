package team.five.evstationbasedrentalsystem.controller.password;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.five.evstationbasedrentalsystem.dto.request.password.ForgotPasswordRequest;
import team.five.evstationbasedrentalsystem.dto.request.password.ResetPasswordRequest;
import team.five.evstationbasedrentalsystem.service.PasswordResetService;
import team.five.evstationbasedrentalsystem.service.PasswordResetService.RequestResult;
import team.five.evstationbasedrentalsystem.service.RecaptchaService;

import java.util.Map;

@RestController
@RequestMapping("/api/renter/password")
@Tag(name = "Renter - Password Reset", description = "Forgot and reset password workflows for renters")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;
    private final RecaptchaService recaptchaService;

    @PostMapping("/forgot")
    @Operation(summary = "Request password reset OTP", description = "Send an OTP to the renter's verified phone to reset password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OTP request processed"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "429", description = "Too many OTP requests")
    })
    public ResponseEntity<Map<String, Object>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = getClientIp(servletRequest);
        if (!recaptchaService.verify(request.getRecaptchaToken(), clientIp)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Invalid reCAPTCHA verification"
            ));
        }

        RequestResult result = passwordResetService.sendResetOtp(request.getEmail());
        if (result == RequestResult.PHONE_NOT_AVAILABLE) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "message", "Account does not have a verified phone number"
            ));
        }

        return ResponseEntity.ok(Map.of(
                "message", "If the email is registered, an OTP has been sent to the associated phone number"
        ));
    }

    @PostMapping("/reset")
    @Operation(summary = "Reset password with OTP", description = "Reset renter password using the OTP sent to their phone")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password reset successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid OTP or request data"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<Map<String, Object>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        passwordResetService.resetPassword(
                request.getEmail(),
                request.getOtp(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(Map.of(
                "message", "Password has been reset successfully"
        ));
    }

    private String getClientIp(HttpServletRequest request) {
        String header = request.getHeader("X-Forwarded-For");
        if (header != null && !header.isBlank()) {
            return header.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
