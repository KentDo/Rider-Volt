package team.five.evstationbasedrentalsystem.service.login;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

@Service
@RequiredArgsConstructor
public class StaffLoginService {
    private final AccountRepository accountRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthResult authenticate(String email, String password) {
        Account staff = accountRepository.findByEmailAndRole(email, AccountRole.STAFF.name())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        // Accept either bcrypt-hashed or plain text (legacy data)
        if (!encoder.matches(password, staff.getPassword()) && !staff.getPassword().equals(password)) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String subject = "STAFF:" + staff.getEmail();
        String accessToken = jwtUtil.generateToken(subject);

        return new AuthResult(accessToken, staff);
    }

    public record AuthResult(String accessToken, Account staff) {}
}
