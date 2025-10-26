package team.five.evstationbasedrentalsystem.controller;// package: team.five.evstationbasedrentalsystem.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.service.PhoneOtpService;

@RestController
@RequestMapping("/api/profile/phone")
public class PhoneVerificationController {

    private final PhoneOtpService otpService;
    private final AccountRepository accountRepository; // your existing user repo

    public PhoneVerificationController(PhoneOtpService otpService, AccountRepository accountRepository) {
        this.otpService = otpService;
        this.accountRepository = accountRepository;
    }

    // Request OTP
    @PostMapping("/request-otp")
    public ResponseEntity<?> requestOtp(@AuthenticationPrincipal CustomAccountPrincipal principal) {
        Long accountId = principal.getId();
        var accountOpt = accountRepository.findById(accountId);
        if (accountOpt.isEmpty()) return ResponseEntity.status(404).body("Account not found");

        var account = accountOpt.get();
        String phone = account.getPhone();
        if (phone == null || phone.isBlank()) {
            return ResponseEntity.badRequest().body("Phone number not set in profile");
        }

        otpService.requestOtp(accountId, phone);
        return ResponseEntity.ok().body("OTP sent");
    }

    // Verify OTP
    public static class VerifyRequest { public String code; }
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@AuthenticationPrincipal CustomAccountPrincipal principal,
                                       @RequestBody VerifyRequest req) {
        Long accountId = principal.getId();
        boolean ok = otpService.verifyOtp(accountId, req.code);
        if (ok) {
            // set phone_verified true
            var acc = accountRepository.findById(accountId).orElseThrow();
            acc.setPhoneVerified(true);
            accountRepository.save(acc);
            return ResponseEntity.ok().body("Phone verified");
        } else {
            return ResponseEntity.status(400).body("Invalid code");
        }
    }
}
