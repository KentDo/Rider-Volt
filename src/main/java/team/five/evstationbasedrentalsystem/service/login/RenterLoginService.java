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
public class RenterLoginService {
    private final AccountRepository accountRepository;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthPair authenticate(String email, String password) {

        Account renter = accountRepository.findByEmailAndRole(email, AccountRole.RENTER.name())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!encoder.matches(password, renter.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        // Create JWT token with 'RENTER:' prefix to distinguish from staff tokens
        String accessToken = jwtUtil.generateToken("RENTER:" + email);
        RefreshToken refreshToken = refreshTokenService.create(renter);

        return new AuthPair(accessToken, refreshToken.getToken(), renter);
    }

    public record AuthPair(String accessToken, String refreshToken, Account renter) {}
}
