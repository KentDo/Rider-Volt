## Renter Login API Documentation

### API Endpoint
```
POST /api/renter/login
```

### Request Headers
```
Content-Type: application/json
```

### Request Body
```json
{
  "email": "john.doe@example.com",
  "password": "password123"
}
```

### Successful Response (200 OK)
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "email": "john.doe@example.com",
    "phone": "+1234567890",
    "role": "RENTER",
    "status": "ACTIVE"
  }
}
```

### Authentication Failure Response (401 Unauthorized)
```json
{
  "error": "Invalid email or password"
}
```

### Authorization Failure Response (403 Forbidden)
```json
{
  "error": "Access denied"
}
```

## Postman Testing Instructions

1. Create a new request in Postman
2. Set the HTTP method to **POST**
3. Enter the URL: `http://localhost:8080/api/renter/login`
4. Go to the **Headers** tab and add:
   - Key: `Content-Type`
   - Value: `application/json`
5. Go to the **Body** tab:
   - Select **raw**
   - Select **JSON** from the dropdown
   - Enter the JSON request body:
   ```json
   {
     "email": "john.doe@example.com",
     "password": "password123"
   }
   ```
6. Click **Send** to execute the request

## Database Setup

Ensure you have a PostgreSQL database with the following tables:

```sql
-- Create roles table
CREATE TABLE roles (
    role_id INT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL
);

-- Create users table
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    role_id INT REFERENCES roles(role_id)
);

-- Insert roles
INSERT INTO roles (role_id, role_name) VALUES (1, 'ADMIN'), (2, 'RENTER'), (3, 'STAFF');

-- Insert sample users (password is "password123" hashed with BCrypt)
INSERT INTO users (email, phone, password_hash, status, role_id) VALUES 
('john.doe@example.com', '+1234567890', '$2a$10$xPPFNmtqXZl.uTPnLCRwQeb2NbqQSFc0qhEjRmPQRxQH.WBuAXLeO', 'ACTIVE', 2);
```

## Environment Setup

To run the application with environment variables, you can use the following:

```bash
# Database connection
export DATABASE_URL=jdbc:postgresql://localhost:5432/evstation
export DATABASE_USERNAME=postgres
export DATABASE_PASSWORD=your_password

# JWT configuration
export JWT_SECRET=5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437
export JWT_EXPIRATION=86400000

# Run the application
./mvnw spring-boot:run
```