# JWT Authentication System

A stateless REST API authentication system built with Spring Boot 4.1.0 and Spring Security 7.

## Tech Stack

- Java 23
- Spring Boot 4.1.0
- Spring Security 7
- Spring Data JPA
- MySQL
- JWT (jjwt 0.12.6)
- Lombok

## Project Structure

```
src/main/java/com/prathamesh/JWT/
├── controller/
│   ├── AuthController.java       # /auth/register, /auth/login endpoints
│   └── ProfileController.java    # /api/profile protected endpoint
├── dto/
│   ├── RegisterRequest.java      # Request body for registration
│   ├── LoginRequest.java         # Request body for login
│   └── AuthResponse.java         # Response body containing JWT
├── model/
│   └── User.java                 # User entity mapped to MySQL
├── repository/
│   └── UserRepository.java       # JPA repository with findByEmail
├── security/
│   ├── JwtUtil.java              # JWT generation, extraction, validation
│   ├── JwtAuthFilter.java        # Custom filter - intercepts every request
│   ├── CustomUserDetailsService.java  # Loads user from DB for Spring Security
│   └── SecurityConfig.java       # Security rules, filter chain, beans
└── service/
    └── AuthService.java          # Register and login business logic
```

## How It Works

### Authentication Flow

```
POST /auth/register or /auth/login
         ↓
   AuthController
         ↓
   AuthService
         ↓ (login only)
   AuthenticationManager
         ↓
   DaoAuthenticationProvider
         ↓
   CustomUserDetailsService → fetches user from DB
         ↓
   BCryptPasswordEncoder → verifies password
         ↓
   JwtUtil → generates token
         ↓
   Returns { "token": "eyJhbGc..." }
```

### Protected Request Flow

```
GET /api/profile
   Authorization: Bearer <token>
         ↓
   JwtAuthFilter (runs on every request)
         ↓
   Extracts token from Authorization header
         ↓
   JwtUtil.extractEmail() → verifies signature
         ↓
   Loads user from DB
         ↓
   Sets authentication in SecurityContextHolder
         ↓
   authorizeHttpRequests checks authentication
         ↓
   ProfileController → returns user info
```

## JWT Structure

A JWT has three parts separated by dots:

```
header.payload.signature

eyJhbGciOiJIUzI1NiJ9          → Header (algorithm: HS256)
.eyJzdWIiOiJ1c2VyQGdtYWlsLmNvbSIsImlhdCI6...  → Payload (email, issued at, expiry)
.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c  → Signature (HMAC-SHA256 with secret key)
```

The payload is Base64 encoded (not encrypted) — never store sensitive data in it.
The signature ensures the payload cannot be tampered with.

## API Endpoints

### Register
```
POST /auth/register
Content-Type: application/json

{
  "name": "Prathamesh",
  "email": "user@example.com",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGc..."
}
```

### Login
```
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGc..."
}
```

### Protected Route
```
GET /api/profile
Authorization: Bearer eyJhbGc...

Response:
Hello, user@example.com! you are authenticated.
```

## Setup

### Prerequisites
- Java 17+
- MySQL 8.0+
- Maven

### Database Setup
```sql
CREATE DATABASE auth_db;
```

### Configuration
Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/auth_db
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update

app.jwt.secret=your-256-bit-secret-key-here-make-it-long-enough
app.jwt.expiration=86400000
```

### Run
```bash
./mvnw spring-boot:run
```

The `users` table is auto-created by Hibernate on first run.

## Security Design Decisions

| Decision | Reason |
|---|---|
| Stateless sessions (`STATELESS`) | No server-side session storage needed — JWT carries identity |
| BCrypt password hashing | Salted hashing prevents rainbow table attacks |
| JWT signed with HS256 | Tampered payloads fail signature verification |
| `OncePerRequestFilter` | Guarantees filter runs exactly once per request |
| DTO separation | Prevents exposing internal entity fields (e.g. password) in responses |
| `/auth/**` public, all else protected | Login/register must be accessible before a token exists |

## Key Concepts for Interviews

**Why JWT over sessions?**
Sessions require server-side storage — problematic with multiple servers (load balancing). JWT is self-contained; any server can verify it using the shared secret, no DB lookup needed.

**What happens if the JWT secret leaks?**
An attacker can sign arbitrary tokens and impersonate any user. The secret must be stored in environment variables, never in source code or pushed to GitHub.

**Why is the payload not encrypted?**
JWT is designed for identity verification, not data hiding. The signature proves the payload is authentic; encryption is a separate concern. Never put passwords or sensitive data in the payload.

**Authentication vs Authorization in this project**
- Authentication (JwtAuthFilter): "Who are you?" — validates the JWT and identifies the user
- Authorization (authorizeHttpRequests): "Are you allowed here?" — checks if the authenticated user can access the requested route#   s p r i n g - b o o t - j w t - a u t h 
 
 
