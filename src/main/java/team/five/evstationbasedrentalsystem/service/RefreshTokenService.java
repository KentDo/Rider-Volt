package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.RefreshToken;
import team.five.evstationbasedrentalsystem.repository.RefreshTokenRepository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository repo;

    // 30 ngày – có thể đưa vào application.properties nếu muốn tuỳ biến
    private static final int REFRESH_DAYS = 30;

    @Transactional
    public RefreshToken create(Account account) {
        RefreshToken rt = new RefreshToken();
        rt.setAccount(account);
        rt.setToken("rt_" + UUID.randomUUID()); // prefix để phân biệt loại token khi debug
        rt.setExpiresAt(OffsetDateTime.now().plusDays(REFRESH_DAYS));
        return repo.save(rt);
    }

    public Optional<RefreshToken> validate(String token) {
        return repo.findByToken(token)
                .filter(rt -> !rt.isRevoked())
                .filter(rt -> rt.getExpiresAt().isAfter(OffsetDateTime.now()));
    }

    @Transactional
    public void revoke(String token) {
        repo.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            repo.save(rt);
        });
    }

    @Transactional
    public void revokeAllForAccount(Long accountId) {
        repo.deleteByAccount_Id(accountId);
    }
}
