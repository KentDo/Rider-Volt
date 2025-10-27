package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.request.RegisterRequest;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AccountRepository accountRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Long register(RegisterRequest req) {
        if (accountRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        Account account = new Account();
        account.setName(req.getFullName());
        account.setEmail(req.getEmail());
        account.setPhone(req.getPhone());
        account.setPassword(encoder.encode(req.getPassword()));
        account.setStatus(AccountStatus.INACTIVE);
        // Luôn set role là RENTER khi đăng ký
        account.setRole(AccountRole.RENTER);
        account.setStatus(AccountStatus.INACTIVE);
        accountRepository.save(account);
        return account.getId();
    }
}
