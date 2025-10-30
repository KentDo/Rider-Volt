package team.five.evstationbasedrentalsystem.service;// package: team.five.evstationbasedrentalsystem.service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.PhoneOtp;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.repository.PhoneOtpRepository;

import java.time.Instant;
import java.time.Duration;
import java.util.List;
import java.util.Random;

@Service
public class PhoneOtpService {

    private final PhoneOtpRepository otpRepository;
    private final SmsSender smsSender;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    // simple in-memory rate-limit per account (accountId -> (lastWindowStart, count))
    private final java.util.concurrent.ConcurrentHashMap<Long, RateLimit> sendRate = new java.util.concurrent.ConcurrentHashMap<>();

    private static final int OTP_LENGTH = 6;
    private static final Duration OTP_TTL = Duration.ofMinutes(5);
    private static final int MAX_SEND_PER_HOUR = 5;
    private static final int MAX_ATTEMPTS_PER_OTP = 5;

    public static final String PURPOSE_PHONE_VERIFICATION = "PHONE_VERIFICATION";
    public static final String PURPOSE_PASSWORD_RESET = "PASSWORD_RESET";

    private final AccountRepository accountRepository;

    public PhoneOtpService(
            PhoneOtpRepository otpRepository,
            AccountRepository accountRepository,   // ✅ inject vào constructor
            SmsSender smsSender
    ) {
        this.otpRepository = otpRepository;
        this.accountRepository = accountRepository; // ✅ gán instance
        this.smsSender = smsSender;
    }


    private String generateNumericOtp(int length) {
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) sb.append(rnd.nextInt(10));
        return sb.toString();
    }

    private boolean canSend(Long accountId) {
        RateLimit r = sendRate.computeIfAbsent(accountId, k -> new RateLimit(Instant.now(), 0));
        Instant now = Instant.now();
        if (Duration.between(r.windowStart, now).toHours() >= 1) {
            r.windowStart = now;
            r.count = 0;
        }
        if (r.count >= MAX_SEND_PER_HOUR) return false;
        r.count++;
        return true;
    }

    @Transactional
    public void requestOtp(Long accountId, String phoneNumber) {
        requestOtp(accountId, phoneNumber, PURPOSE_PHONE_VERIFICATION);
    }

    @Transactional
    public void requestOtp(Long accountId, String phoneNumber, String purpose) {
        if (!canSend(accountId)) {
            throw new TooManyRequestsException("Too many OTP requests. Please try later.");
        }
        String effectivePurpose = (purpose == null || purpose.isBlank()) ? PURPOSE_PHONE_VERIFICATION : purpose;

        String otp = generateNumericOtp(OTP_LENGTH);
        String otpHash = passwordEncoder.encode(otp);

        PhoneOtp phoneOtp = new PhoneOtp();
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        phoneOtp.setAccount(account);

        phoneOtp.setOtpHash(otpHash);
        phoneOtp.setCreatedAt(Instant.now());
        phoneOtp.setExpiresAt(Instant.now().plus(OTP_TTL));
        phoneOtp.setUsed(false);
        phoneOtp.setAttempts(0);
        phoneOtp.setPurpose(effectivePurpose);
        otpRepository.save(phoneOtp);

        String smsText = String.format("Your verification code is %s. It will expire in %d minutes.", otp, OTP_TTL.toMinutes());
        try {
            smsSender.sendSms(phoneNumber, smsText);
        } catch (Exception e) {
            // optional: delete OTP if SMS failed
            otpRepository.delete(phoneOtp);
            throw new SmsSendException("Unable to send OTP", e);
        }
    }

    @Transactional
    public boolean verifyOtp(Long accountId, String code) {
        return verifyOtp(accountId, code, PURPOSE_PHONE_VERIFICATION);
    }

    @Transactional
    public boolean verifyOtp(Long accountId, String code, String purpose) {
        String effectivePurpose = (purpose == null || purpose.isBlank()) ? PURPOSE_PHONE_VERIFICATION : purpose;
        PhoneOtp otp = otpRepository.findTopByAccountIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(accountId, effectivePurpose)
                .orElseThrow(() -> new InvalidOtpException("No OTP found"));

        if (otp.isUsed()) throw new InvalidOtpException("OTP already used");
        if (Instant.now().isAfter(otp.getExpiresAt())) throw new InvalidOtpException("OTP expired");
        if (otp.getAttempts() >= MAX_ATTEMPTS_PER_OTP) throw new InvalidOtpException("Max attempts reached");

        otp.setAttempts(otp.getAttempts() + 1);

        if (passwordEncoder.matches(code, otp.getOtpHash())) {
            otp.setUsed(true);
            otpRepository.save(otp);

            if (PURPOSE_PHONE_VERIFICATION.equals(effectivePurpose)) {
                // ✅ cập nhật trạng thái phone_verified
                Account acc = accountRepository.findById(accountId)
                        .orElseThrow(() -> new RuntimeException("Account not found"));
                acc.setPhoneVerified(true);
                accountRepository.save(acc);
            }

            return true;
        } else {
            otpRepository.save(otp);
            return false;
        }
    }


    private static class RateLimit {
        Instant windowStart;
        int count;
        RateLimit(Instant s, int c) { windowStart = s; count = c; }
    }
}
