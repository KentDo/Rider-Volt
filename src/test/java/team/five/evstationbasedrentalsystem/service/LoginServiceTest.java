package team.five.evstationbasedrentalsystem.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.repository.UserRepository;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

class LoginServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private LoginService loginService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAuthenticateWithValidCredentials() {
        // Arrange
        String email = "test@example.com";
        String plainPassword = "password123";
        String hashedPassword = passwordEncoder.encode(plainPassword);
        String expectedToken = "jwt-token";

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(hashedPassword);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(email)).thenReturn(expectedToken);

        // Act
        String result = loginService.authenticate(email, plainPassword);

        // Assert
        assertNotNull(result);
        assertEquals(expectedToken, result);
        verify(userRepository).findByEmail(email);
        verify(jwtUtil).generateToken(email);
    }

    @Test
    void testAuthenticateWithInvalidPassword() {
        // Arrange
        String email = "test@example.com";
        String plainPassword = "wrongpassword";
        String hashedPassword = passwordEncoder.encode("correctpassword");

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(hashedPassword);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // Act
        String result = loginService.authenticate(email, plainPassword);

        // Assert
        assertNull(result);
        verify(userRepository).findByEmail(email);
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void testAuthenticateWithNonexistentUser() {
        // Arrange
        String email = "nonexistent@example.com";
        String password = "password123";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act
        String result = loginService.authenticate(email, password);

        // Assert
        assertNull(result);
        verify(userRepository).findByEmail(email);
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void testBCryptPasswordMatching() {
        // This test demonstrates that BCrypt verification works correctly
        String plainPassword = "mySecretPassword";
        String hashedPassword = passwordEncoder.encode(plainPassword);
        
        // Verify that the plain password matches the hash
        assertTrue(passwordEncoder.matches(plainPassword, hashedPassword));
        
        // Verify that a wrong password doesn't match the hash
        assertFalse(passwordEncoder.matches("wrongPassword", hashedPassword));
    }
}