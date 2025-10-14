package team.five.evstationbasedrentalsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import team.five.evstationbasedrentalsystem.entity.Staff;
import team.five.evstationbasedrentalsystem.repository.StaffRepository;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

@Service
@RequiredArgsConstructor
public class StaffLoginService {
    private final StaffRepository staffRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthResult authenticate(String email, String rawPassword) {
        Staff staff = staffRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        // Accept either bcrypt-hashed or plain text (legacy data)
        if (!encoder.matches(rawPassword, staff.getPassword()) && !staff.getPassword().equals(rawPassword)) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String subject = "STAFF:" + staff.getEmail();
        String accessToken = jwtUtil.generateToken(subject);

        return new AuthResult(accessToken, staff);
    }

    public record AuthResult(String accessToken, Staff staff) {}
}
