package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByEmail(String email);

    @Query(value = "SELECT a.* FROM accounts a WHERE a.email = :email AND a.role = CAST(:role AS accounts_role)", nativeQuery = true)
    Optional<Account> findByEmailAndRole(@Param("email") String email, @Param("role") String role);
}
