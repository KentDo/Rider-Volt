package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.dto.request.RegisterRequest;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public Long register(RegisterRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        User u = new User();
        u.setFullName(req.getFullName());
        u.setEmail(req.getEmail());
        u.setPhone(req.getPhone());
        u.setPasswordHash(encoder.encode(req.getPassword()));
        userRepository.save(u);
        return u.getId();
    }
}
