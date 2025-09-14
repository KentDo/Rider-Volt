-- Create users table
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL
);

-- Insert sample users (password is "password123" hashed with BCrypt)
INSERT INTO users (email, phone, password_hash, status) VALUES 
('john.doe@example.com', '+1234567890', '$2a$10$xPPFNmtqXZl.uTPnLCRwQeb2NbqQSFc0qhEjRmPQRxQH.WBuAXLeO', 'ACTIVE');