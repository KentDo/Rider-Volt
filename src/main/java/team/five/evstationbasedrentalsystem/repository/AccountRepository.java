package team.five.evstationbasedrentalsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;


import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByEmail(String email);

    // Use native SQL query with explicit type casting to handle PostgreSQL enum comparison
    @Query(value = "SELECT * FROM accounts WHERE email = :email AND role = CAST(:role AS accounts_role)",
           nativeQuery = true)
    Optional<Account> findByEmailAndRole(@Param("email") String email, @Param("role") String role);
    Long countByStatus(AccountStatus status);
    @Query("SELECT a FROM Account a WHERE a.role = 'RENTER' AND a.riskScore > 0")
    List<Account> findRiskyCustomers();

    @Query("SELECT a FROM Account a WHERE a.role = 'RENTER'")
    List<Account> findAllRenters();
}
