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
import team.five.evstationbasedrentalsystem.service.login.RenterLoginService;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class RenterLoginServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private RenterLoginService renterLoginService;

    private Account renterAccount;
    private RefreshToken refreshToken;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup test data
        renterAccount = new Account();
        renterAccount.setId(1L);
        renterAccount.setEmail("renter@example.com");
        renterAccount.setPassword(encoder.encode("12345"));
        renterAccount.setName("Test Renter");
        renterAccount.setRole(AccountRole.RENTER);
        renterAccount.setStatus(AccountStatus.ACTIVE);

        refreshToken = new RefreshToken();
        refreshToken.setToken("refresh_token_123");
        refreshToken.setAccount(renterAccount);
    }

    @Test
    void authenticateRenterSuccess() {
        String email = "renter@example.com";
        // Arrange
        when(accountRepository.findByEmailAndRole(email, AccountRole.RENTER))
                .thenReturn(Optional.of(renterAccount));
        when(jwtUtil.generateToken(anyString())).thenReturn("jwt_token_123");
        when(refreshTokenService.create(any(Account.class))).thenReturn(refreshToken);

        // Act
        RenterLoginService.AuthPair result = renterLoginService.authenticate(email, "12345");

        // Assert
        assertNotNull(result);
        assertEquals("jwt_token_123", result.accessToken());
        assertEquals("refresh_token_123", result.refreshToken());
        assertEquals(renterAccount, result.renter());
    }

    @Test
    void authenticateRenterInvalidEmail() {
        // Arrange
        when(accountRepository.findByEmailAndRole("invalid@example.com", AccountRole.RENTER))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BadCredentialsException.class, () ->
            renterLoginService.authenticate("invalid@example.com", "password123")
        );
    }

    @Test
    void authenticateRenterInvalidPassword() {
        // Arrange
        when(accountRepository.findByEmailAndRole("renter@example.com", AccountRole.RENTER))
                .thenReturn(Optional.of(renterAccount));

        // Act & Assert
        assertThrows(BadCredentialsException.class, () ->
            renterLoginService.authenticate("renter@example.com", "wrongpassword")
        );
    }
}
