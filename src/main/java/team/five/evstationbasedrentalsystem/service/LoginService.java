package team.five.evstationbasedrentalsystem.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.BadCredentialsException;

import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.repository.UserRepository;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

@Service
public class LoginService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    // public String authenticate(String email, String password) {
    //     Optional<User> userOptional = userRepository.findByEmail(email);
        
    //     if (userOptional.isEmpty()) {
    //         System.out.println("User not found with email: " + email);
    //         return null; // User not found
    //     }
        
    //     User user = userOptional.get();
        
    //     // Verify password using BCrypt
        
    //     if (passwordEncoder.matches(password, user.getPasswordHash())) {
    //         // Generate and return JWT token
    //         return jwtUtil.generateToken(email);
    //     }
    //     return null; // Invalid password
    public String authenticate(String email, String password) throws BadCredentialsException {
    
    Optional<User> userOptional = userRepository.findByEmail(email);

    if (userOptional.isEmpty()) {
        throw new BadCredentialsException("Invalid email or password");
    }

    User user = userOptional.get();


        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
        throw new BadCredentialsException("Invalid email or password");
    }

    return jwtUtil.generateToken(email);
}

}