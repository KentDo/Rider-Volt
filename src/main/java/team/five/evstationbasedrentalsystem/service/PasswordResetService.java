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

/**
 * Password reset service (OTP removed version)
 *
 * - Không còn gửi OTP qua SMS
 * - Có thể mở rộng gửi link reset qua email hoặc xác minh giấy tờ
 */
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    public enum RequestResult {
        SENT,
        ACCOUNT_NOT_FOUND,
        PHONE_NOT_AVAILABLE
    }

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Gửi yêu cầu reset mật khẩu (giả lập)
     * @param email email của người dùng
     * @return trạng thái gửi yêu cầu
     */
    public RequestResult sendResetOtp(String email) {
        Optional<Account> accountOpt =
                accountRepository.findByEmailAndRole(email, AccountRole.RENTER.name());

        if (accountOpt.isEmpty()) {
            return RequestResult.ACCOUNT_NOT_FOUND;
        }

        Account account = accountOpt.get();
        if (!StringUtils.hasText(account.getPhone())) {
            return RequestResult.PHONE_NOT_AVAILABLE;
        }

        // ⚠️ OTP đã bị loại bỏ — chỉ ghi log demo
        System.out.println("⚠️ OTP verification disabled. Simulating reset request for " + account.getEmail());
        return RequestResult.SENT;
    }

    /**
     * Đặt lại mật khẩu trực tiếp (OTP bỏ qua)
     */
    public void resetPassword(String email, String ignoredOtp, String newPassword) {
        Account account = accountRepository.findByEmailAndRole(email, AccountRole.RENTER.name())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // ⚠️ OTP không còn dùng — luôn cho phép reset
        System.out.println("⚠️ OTP disabled. Resetting password for " + account.getEmail());

        account.setPassword(passwordEncoder.encode(newPassword));
        accountRepository.save(account);
    }
}
