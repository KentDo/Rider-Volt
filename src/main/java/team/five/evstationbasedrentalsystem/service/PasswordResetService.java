package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;

/**
 * Password reset service (OTP disabled - development only)
 *
 * Hiện hệ thống chỉ kiểm tra email và cho phép đặt lại mật khẩu trực tiếp.
 * Khi triển khai production cần bổ sung cơ chế xác thực (email token, OTP, v.v.).
 */
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Reset password directly (OTP bypass - development only)
     * @param email user email
     * @param newPassword new password to set
     */
    @Transactional
    public void resetPassword(String email, String newPassword) {
        Account account = accountRepository.findByEmailAndRole(email, AccountRole.RENTER.name())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // ⚠️ OTP verification disabled (development only)
        System.out.println("⚠️ OTP disabled. Resetting password for: " + account.getEmail());

        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepository.save(account);
    }
}
