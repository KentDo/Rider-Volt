## Login API Documentation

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

Ensure you have a PostgreSQL database with the following table:

```sql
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
```

## Running the Application

To run the application:

```bash
./mvnw spring-boot:run
```