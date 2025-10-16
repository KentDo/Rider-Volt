package team.five.evstationbasedrentalsystem.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.entity.Station;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.enums.AccountStatus;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.service.login.StaffLoginService;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class StaffLoginServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private StaffLoginService staffLoginService;

    private Account staffAccount;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup test data
        staffAccount = new Account();
        staffAccount.setId(2L);
        staffAccount.setEmail("staff@example.com");
        staffAccount.setPassword(encoder.encode("staffpass123"));
        staffAccount.setName("Test Staff");
        staffAccount.setRole(AccountRole.STAFF);
        staffAccount.setStatus(AccountStatus.ACTIVE);

        Station station = new Station();
        station.setId(1L);
        station.setName("Test Station");
        staffAccount.setStation(station);
    }

    @Test
    void authenticateStaffSuccess() {
        // Arrange
        when(accountRepository.findByEmailAndRole("staff@example.com", AccountRole.STAFF))
                .thenReturn(Optional.of(staffAccount));
        when(jwtUtil.generateToken(anyString())).thenReturn("staff_jwt_token_123");

        // Act
        StaffLoginService.AuthResult result = staffLoginService.authenticate("staff@example.com", "staffpass123");

        // Assert
        assertNotNull(result);
        assertEquals("staff_jwt_token_123", result.accessToken());
        assertEquals(staffAccount, result.staff());
    }

    @Test
    void authenticateStaffInvalidEmail() {
        // Arrange
        when(accountRepository.findByEmailAndRole("invalid@example.com", AccountRole.STAFF))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BadCredentialsException.class, () ->
            staffLoginService.authenticate("invalid@example.com", "staffpass123")
        );
    }

    @Test
    void authenticateStaffInvalidPassword() {
        // Arrange
        when(accountRepository.findByEmailAndRole("staff@example.com", AccountRole.STAFF))
                .thenReturn(Optional.of(staffAccount));

        // Act & Assert
        assertThrows(BadCredentialsException.class, () ->
            staffLoginService.authenticate("staff@example.com", "wrongpassword")
        );
    }
}
