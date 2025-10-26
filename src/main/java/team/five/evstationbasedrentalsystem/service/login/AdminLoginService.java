package team.five.evstationbasedrentalsystem.service.login;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.RefreshToken;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.service.RefreshTokenService;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

@Service
@RequiredArgsConstructor
public class AdminLoginService {
    private final AccountRepository accountRepository;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthPair authenticate(String email, String password) {

        Account admin = accountRepository.findByEmailAndRole(email, AccountRole.ADMIN.name())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!encoder.matches(password, admin.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        // Create JWT token with 'ADMIN:' prefix
        String accessToken = jwtUtil.generateToken("ADMIN:" + email);
        RefreshToken refreshToken = refreshTokenService.create(admin);

        return new AuthPair(accessToken, refreshToken.getToken(), admin);
    }

    public record AuthPair(String accessToken, String refreshToken, Account admin) {}
}
