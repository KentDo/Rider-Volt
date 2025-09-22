package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.BlacklistedToken;
import team.five.evstationbasedrentalsystem.repository.BlacklistedTokenRepository;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class LogoutService {
    private final BlacklistedTokenRepository blacklistRepo;

    public void logout(String token, OffsetDateTime expiry) {
        BlacklistedToken bt = new BlacklistedToken();
        bt.setToken(token);
        bt.setExpiredAt(expiry);
        blacklistRepo.save(bt);
    }

    public boolean isBlacklisted(String token) {
        return blacklistRepo.existsByToken(token);
    }
}
