package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.five.evstationbasedrentalsystem.entity.BlacklistedToken;

public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, Long> {
    boolean existsByToken(String token); // check token có trong blacklist chưa
}
