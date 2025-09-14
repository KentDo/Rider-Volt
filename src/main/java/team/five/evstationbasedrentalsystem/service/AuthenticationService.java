package team.five.evstationbasedrentalsystem.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.LoginRequest;
import team.five.evstationbasedrentalsystem.dto.LoginResponse;
import team.five.evstationbasedrentalsystem.dto.UserDTO;
import team.five.evstationbasedrentalsystem.exception.UnauthorizedException;
import team.five.evstationbasedrentalsystem.model.User;
import team.five.evstationbasedrentalsystem.repository.UserRepository;
import team.five.evstationbasedrentalsystem.security.JwtUtil;

import java.util.Optional;

@Service
public class AuthenticationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public LoginResponse authenticate(LoginRequest loginRequest) {
        // Find user by email
        Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());
        
        if (userOptional.isEmpty()) {
            throw new UnauthorizedException("Invalid email or password");
        }
        
        User user = userOptional.get();
        
        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user);
        
        // Create user DTO for response
        UserDTO userDTO = UserDTO.builder()
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus())
                .build();
        
        // Create and return the login response
        return LoginResponse.builder()
                .token(token)
                .user(userDTO)
                .build();
    }
}