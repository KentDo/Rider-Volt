package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByEmail(String email);
    Optional<Account> findByEmailAndRole(String email, AccountRole role);
}
