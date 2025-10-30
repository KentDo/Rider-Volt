package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    public enum RequestResult {
        SENT,
        ACCOUNT_NOT_FOUND,
        PHONE_NOT_AVAILABLE
    }

    private final AccountRepository accountRepository;
    private final PhoneOtpService phoneOtpService;
    private final PasswordEncoder passwordEncoder;

    public RequestResult sendResetOtp(String email) {
        Optional<Account> accountOpt = accountRepository.findByEmailAndRole(email, AccountRole.RENTER.name());
        if (accountOpt.isEmpty()) {
            return RequestResult.ACCOUNT_NOT_FOUND;
        }

        Account account = accountOpt.get();
        if (!StringUtils.hasText(account.getPhone())) {
            return RequestResult.PHONE_NOT_AVAILABLE;
        }

        phoneOtpService.requestOtp(account.getId(), account.getPhone(), PhoneOtpService.PURPOSE_PASSWORD_RESET);
        return RequestResult.SENT;
    }

    public void resetPassword(String email, String otp, String newPassword) {
        Account account = accountRepository.findByEmailAndRole(email, AccountRole.RENTER.name())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        boolean valid = phoneOtpService.verifyOtp(account.getId(), otp, PhoneOtpService.PURPOSE_PASSWORD_RESET);
        if (!valid) {
            throw new InvalidOtpException("Invalid OTP code");
        }

        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepository.save(account);
    }
}
