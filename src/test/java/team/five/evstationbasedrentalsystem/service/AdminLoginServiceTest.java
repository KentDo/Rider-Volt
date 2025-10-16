package team.five.evstationbasedrentalsystem.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.RefreshToken;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.service.login.AdminLoginService;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class AdminLoginServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AdminLoginService adminLoginService;

    private Account adminAccount;
    private RefreshToken refreshToken;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup test data
        adminAccount = new Account();
        adminAccount.setId(3L);
        adminAccount.setEmail("admin@example.com");
        adminAccount.setPassword(encoder.encode("adminpass123"));
        adminAccount.setName("Test Admin");
        adminAccount.setRole(AccountRole.ADMIN);
        adminAccount.setStatus(AccountStatus.ACTIVE);

        refreshToken = new RefreshToken();
        refreshToken.setToken("admin_refresh_token_123");
        refreshToken.setAccount(adminAccount);
    }

    @Test
    void authenticateAdminSuccess() {
        // Arrange
        when(accountRepository.findByEmailAndRole("admin@example.com", AccountRole.ADMIN))
                .thenReturn(Optional.of(adminAccount));
        when(jwtUtil.generateToken(anyString())).thenReturn("admin_jwt_token_123");
        when(refreshTokenService.create(any(Account.class))).thenReturn(refreshToken);

        // Act
        AdminLoginService.AuthPair result = adminLoginService.authenticate("admin@example.com", "adminpass123");

        // Assert
        assertNotNull(result);
        assertEquals("admin_jwt_token_123", result.accessToken());
        assertEquals("admin_refresh_token_123", result.refreshToken());
        assertEquals(adminAccount, result.admin());
    }

    @Test
    void authenticateAdminInvalidEmail() {
        // Arrange
        when(accountRepository.findByEmailAndRole("invalid@example.com", AccountRole.ADMIN))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BadCredentialsException.class, () ->
            adminLoginService.authenticate("invalid@example.com", "adminpass123")
        );
    }

    @Test
    void authenticateAdminInvalidPassword() {
        // Arrange
        when(accountRepository.findByEmailAndRole("admin@example.com", AccountRole.ADMIN))
                .thenReturn(Optional.of(adminAccount));

        // Act & Assert
        assertThrows(BadCredentialsException.class, () ->
            adminLoginService.authenticate("admin@example.com", "wrongpassword")
        );
    }
}
