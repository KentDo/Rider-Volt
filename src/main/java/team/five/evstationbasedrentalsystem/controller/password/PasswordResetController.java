package team.five.evstationbasedrentalsystem.controller.password;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import team.five.evstationbasedrentalsystem.dto.request.password.ResetPasswordRequest;
import team.five.evstationbasedrentalsystem.service.PasswordResetService;

import java.util.Map;

@RestController
@RequestMapping("/api/renter/password")
@Tag(name = "Renter - Password Reset", description = "Đặt lại mật khẩu cho renter (OTP đang tắt trong môi trường phát triển)")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    @PostMapping("/reset")
    @Operation(summary = "Đặt lại mật khẩu", description = "Đặt mật khẩu mới cho renter (OTP đang tắt trong môi trường phát triển)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password reset successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "Account not found")
    })
    public ResponseEntity<Map<String, Object>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        passwordResetService.resetPassword(
                request.getEmail(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(Map.of(
                "message", "Password has been reset successfully"
        ));
    }
}
