package team.five.evstationbasedrentalsystem.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.response.AccountResponse;
import team.five.evstationbasedrentalsystem.dto.response.RenterInfoResponse;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;
import team.five.evstationbasedrentalsystem.exception.ConflictException;
import team.five.evstationbasedrentalsystem.exception.ResourceNotFoundException;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;

    /**
     * Update account status for customer accounts by staff members
     * Staff can only update RENTER accounts, not other staff or admin accounts
     */
    @Transactional
    public AccountResponse updateAccountStatusForStaff(Long accountId, AccountStatus status, Long staffId) {
        // Verify staff exists
        accountRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id: " + staffId));

        // Get the target account

        Account targetAccount = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        // Staff can only update RENTER accounts, not other staff or admin accounts
        if (targetAccount.getRole() != AccountRole.RENTER) {
            throw new ConflictException("Staff can only update customer (RENTER) accounts");
        }

        // Prevent staff from updating their own account through this endpoint
        if (targetAccount.getId().equals(staffId)) {
            throw new ConflictException("Staff cannot update their own account status");
        }

        // Update the account status
        targetAccount.setStatus(status);
        Account updatedAccount = accountRepository.save(targetAccount);
        return new AccountResponse(updatedAccount);
    }
    public List<Account> getRiskyCustomers() {
        return accountRepository.findRiskyCustomers();
    }

    /**
     * Get all renter accounts (for staff use)
     * Returns all users with RENTER role excluding password and role information
     */
    public List<RenterInfoResponse> getAllRenters() {
        List<Account> renters = accountRepository.findAllRenters();
        return renters.stream()
                .map(RenterInfoResponse::new)
                .toList();
    }
}
