package team.five.evstationbasedrentalsystem.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Utility class for password operations using BCrypt.
 * This demonstrates how to hash passwords before storing them in the database.
 */
@Component
public class PasswordUtil {
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * Hash a plain text password using BCrypt.
     * Use this method when creating or updating user passwords.
     * 
     * @param plainPassword the plain text password
     * @return the BCrypt hashed password
     */
    public String hashPassword(String plainPassword) {
        return passwordEncoder.encode(plainPassword);
    }
    
    /**
     * Verify a plain text password against a BCrypt hash.
     * This is used during login authentication.
     * 
     * @param plainPassword the plain text password to verify
     * @param hashedPassword the BCrypt hash from the database
     * @return true if the password matches, false otherwise
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        return passwordEncoder.matches(plainPassword, hashedPassword);
    }
    
    /**
     * Example of how to create a hashed password for database insertion.
     * This method demonstrates the proper way to store passwords.
     */
    public void demonstratePasswordHashing() {
        String plainPassword = "userPassword123";
        String hashedPassword = hashPassword(plainPassword);
        
        System.out.println("Plain password: " + plainPassword);
        System.out.println("Hashed password: " + hashedPassword);
        System.out.println("Password verification: " + verifyPassword(plainPassword, hashedPassword));
        
        // When inserting into database, you would store 'hashedPassword' in the password_hash column
        // INSERT INTO users (email, password_hash) VALUES ('user@example.com', '$2a$10$...');
    }
}