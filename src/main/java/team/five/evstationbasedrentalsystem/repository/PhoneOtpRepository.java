package team.five.evstationbasedrentalsystem.repository;// package: team.five.evstationbasedrentalsystem.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import team.five.evstationbasedrentalsystem.entity.PhoneOtp;

import java.util.Optional;
import java.util.List;

public interface PhoneOtpRepository extends JpaRepository<PhoneOtp, Long> {
    List<PhoneOtp> findByAccountIdOrderByCreatedAtDesc(Long accountId);
    Optional<PhoneOtp> findTopByAccountIdAndUsedFalseOrderByCreatedAtDesc(Long accountId);
    Optional<PhoneOtp> findTopByAccountIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(Long accountId, String purpose);
}
