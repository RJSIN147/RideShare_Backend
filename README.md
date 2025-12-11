# Ride-Sharing Backend API

A robust Spring Boot REST API designed for managing ride-sharing services. This backend provides secure user authentication, authorization based on user roles, and comprehensive trip management capabilities for passengers and drivers.

## 🚀 Key Features

- **User Authentication & Authorization**

  - JWT-based authentication system
  - User registration and login endpoints
  - Support for multiple user roles (Passenger and Driver)
  - Secure password storage using BCrypt encryption

- **Trip Management System**

  - Passengers can create new trip requests
  - Drivers can view available trip requests
  - Drivers can accept and confirm trip bookings
  - Both users and drivers can mark trips as completed
  - Passengers can retrieve their trip history

- **Security Features**

  - JWT token-based authentication
  - Spring Security framework implementation
  - Stateless architecture for better scalability
  - Role-based access control for API endpoints

- **Data Validation & Error Handling**
  - Jakarta Bean Validation for input validation
  - Centralized exception handling system
  - Custom exception classes for business logic errors

## 🛠️ Tech Stack

- **Framework**: Spring Boot 4.0.0
- **Language**: Java 17
- **Database**: MongoDB
- **Security**: Spring Security with JWT (JJWT 0.11.5)
- **Build Tool**: Maven
- **Additional Libraries**:
  - Lombok (code simplification)
  - Jackson (JSON processing)
  - Jakarta Bean Validation (input validation)

## 📋 Prerequisites

Before running this application, ensure you have:

- **Java Development Kit (JDK) 17** or higher
- **Apache Maven 3.6** or higher
- **MongoDB** (local or remote instance)
- **Git** (optional, for version control)

## 🔧 Installation & Setup

### Step 1: Clone Repository

```bash
git clone <repository-url>
cd SpringBoot-Project
```

### Step 2: Configure MongoDB

Start MongoDB on your machine:

```bash
# For local MongoDB installation
mongod
```

Alternatively, configure a remote MongoDB instance by updating the connection string in `application.properties`.

### Step 3: Configure Application

Update `src/main/resources/application.properties` with your configuration:

```properties
spring.application.name=rideshare-backend
server.port=8081

# MongoDB Connection Settings
spring.data.mongodb.uri=mongodb://localhost:27017/rideshare
spring.data.mongodb.database=rideshare

# JWT Security Settings
jwt.secret=YourVerySecureJWTSecretKeyMustBeAtLeast32BytesLong!
jwt.expiration=86400000
```

**Important**: Replace `jwt.secret` with a strong random string (minimum 32 characters) for production use.

### Step 4: Build Project

```bash
mvn clean install
```

### Step 5: Run Application

```bash
mvn spring-boot:run
```

Or run the compiled JAR file:

```bash
java -jar target/SpringBoot_project-0.0.1-SNAPSHOT.jar
```

The API will be available at `http://localhost:8081`

## 📚 API Documentation

### Base URL

```
http://localhost:8081
```

### Authentication Endpoints

#### Register New User

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123",
  "role": "ROLE_USER"
}
```

**Response:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john_doe",
  "role": "ROLE_USER"
}
```

#### User Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}
```

**Response:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john_doe",
  "role": "ROLE_USER"
}
```

### Trip Management Endpoints

#### Create New Trip (Passengers Only)

```http
POST /api/v1/rides
Authorization: Bearer <token>
Content-Type: application/json

{
  "pickupLocation": "123 Main St, City",
  "dropLocation": "456 Oak Ave, City"
}
```

**Response:**

```json
{
  "id": "507f1f77bcf86cd799439011",
  "userId": "john_doe",
  "driverId": null,
  "pickupLocation": "123 Main St, City",
  "dropLocation": "456 Oak Ave, City",
  "status": "REQUESTED",
  "createdAt": "2024-01-15T10:30:00.000Z"
}
```

#### Get User's Trips (Passengers Only)

```http
GET /api/v1/user/rides
Authorization: Bearer <token>
```

**Response:**

```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "userId": "john_doe",
    "driverId": "driver123",
    "pickupLocation": "123 Main St, City",
    "dropLocation": "456 Oak Ave, City",
    "status": "ACCEPTED",
    "createdAt": "2024-01-15T10:30:00.000Z"
  }
]
```

#### View Available Trip Requests (Drivers Only)

```http
GET /api/v1/driver/rides/requests
Authorization: Bearer <token>
```

**Response:**

```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "userId": "john_doe",
    "driverId": null,
    "pickupLocation": "123 Main St, City",
    "dropLocation": "456 Oak Ave, City",
    "status": "REQUESTED",
    "createdAt": "2024-01-15T10:30:00.000Z"
  }
]
```

#### Accept Trip Request (Drivers Only)

```http
POST /api/v1/driver/rides/{rideId}/accept
Authorization: Bearer <token>
```

**Response:**

```json
{
  "id": "507f1f77bcf86cd799439011",
  "userId": "john_doe",
  "driverId": "driver123",
  "pickupLocation": "123 Main St, City",
  "dropLocation": "456 Oak Ave, City",
  "status": "ACCEPTED",
  "createdAt": "2024-01-15T10:30:00.000Z"
}
```

#### Complete Trip (Passengers or Drivers)

```http
POST /api/v1/rides/{rideId}/complete
Authorization: Bearer <token>
```

**Response:**

```json
{
  "id": "507f1f77bcf86cd799439011",
  "userId": "john_doe",
  "driverId": "driver123",
  "pickupLocation": "123 Main St, City",
  "dropLocation": "456 Oak Ave, City",
  "status": "COMPLETED",
  "createdAt": "2024-01-15T10:30:00.000Z"
}
```

### Error Response Format

All error responses follow this structure:

```json
{
  "error": "ERROR_CODE",
  "message": "Error description",
  "timestamp": "2024-01-15T10:30:00.000Z"
}
```

**Common Error Codes:**

- `VALIDATION_ERROR` - Input validation failed
- `BAD_REQUEST` - Invalid request parameters
- `NOT_FOUND` - Resource not found
- `AUTHENTICATION_ERROR` - Authentication failed
- `INTERNAL_ERROR` - Server error

## 🔐 Security Implementation

- **Token Authentication**: Protected endpoints require valid JWT in `Authorization` header
- **Password Security**: BCrypt hashing algorithm for password storage
- **Role-Based Access**: Endpoints protected based on user roles (Passenger/Driver)
- **Stateless Design**: No server-side session storage for scalability

### Authentication Flow

1. **Get Token** by registering or logging in
2. **Include Token** in subsequent requests:
   ```
   Authorization: Bearer <your-jwt-token>
   ```

## 📁 Project Structure

```
SpringBoot-Project/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/example/rideshare/
│   │   │       ├── config/
│   │   │       │   └── SecurityConfig.java          # Security configuration
│   │   │       ├── controller/
│   │   │       │   ├── AuthController.java          # Auth endpoints
│   │   │       │   ├── RideController.java          # Trip endpoints
│   │   │       │   ├── DriverController.java        # Driver endpoints
│   │   │       │   └── UserController.java         # User endpoints
│   │   │       ├── dto/
│   │   │       │   ├── AuthResponse.java           # Auth response model
│   │   │       │   ├── LoginRequest.java            # Login request model
│   │   │       │   ├── RegisterRequest.java        # Registration request model
│   │   │       │   ├── CreateRideRequest.java      # Trip creation model
│   │   │       │   ├── RideResponse.java            # Trip response model
│   │   │       │   └── ErrorResponse.java           # Error response model
│   │   │       ├── exception/
│   │   │       │   ├── BadRequestException.java     # Bad request exception
│   │   │       │   ├── NotFoundException.java       # Not found exception
│   │   │       │   └── GlobalExceptionHandler.java  # Exception handler
│   │   │       ├── model/
│   │   │       │   ├── User.java                    # User model
│   │   │       │   └── Ride.java                    # Trip model
│   │   │       ├── repository/
│   │   │       │   ├── UserRepository.java          # User repository
│   │   │       │   └── RideRepository.java          # Trip repository
│   │   │       ├── service/
│   │   │       │   ├── AuthService.java             # Auth logic
│   │   │       │   └── RideService.java             # Trip logic
│   │   │       ├── util/
│   │   │       │   ├── JwtUtil.java                 # JWT utilities
│   │   │       │   └── JwtAuthenticationFilter.java # JWT filter
│   │   │       └── RideShareApplication.java        # Main application
│   │   └── resources/
│   │       └── application.properties               # Configuration
│   └── test/
│       └── java/
│           └── org/example/springboot_project/
│               └── SpringBootProjectApplicationTests.java
├── pom.xml                                          # Maven configuration
└── README.md                                        # Documentation
```

## 🧪 Testing

Run tests using Maven:

```bash
mvn test
```

## 🔄 Trip Status Flow

1. **REQUESTED** - Trip created by passenger
2. **ACCEPTED** - Driver accepted the trip
3. **COMPLETED** - Trip finished

## 💡 Example Usage

1. **Register Passenger**:

   ```bash
   curl -X POST http://localhost:8081/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"username":"john","password":"pass123","role":"ROLE_USER"}'
   ```

2. **Register Driver**:

   ```bash
   curl -X POST http://localhost:8081/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{"username":"driver1","password":"pass123","role":"ROLE_DRIVER"}'
   ```

3. **Login as Passenger**:

   ```bash
   curl -X POST http://localhost:8081/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"username":"john","password":"pass123"}'
   ```

4. **Create Trip** (use token from login):

   ```bash
   curl -X POST http://localhost:8081/api/v1/rides \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer <token>" \
     -d '{"pickupLocation":"Location A","dropLocation":"Location B"}'
   ```

5. **Driver Accepts Trip**:
   ```bash
   curl -X POST http://localhost:8081/api/v1/driver/rides/{rideId}/accept \
     -H "Authorization: Bearer <driver-token>"
   ```

## 🛡️ Production Recommendations

- Use HTTPS in production environments
- Store JWT secrets in environment variables, never hardcode
- Implement rate limiting on authentication endpoints
- Rotate JWT secrets periodically
- Enforce strong password policies
- Consider implementing token refresh mechanisms

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/NewFeature`)
3. Commit your changes (`git commit -m 'Add NewFeature'`)
4. Push to the branch (`git push origin feature/NewFeature`)
5. Open a Pull Request

## 📜 License

This project is licensed under the MIT License. See LICENSE file for details.

## 👨‍💻 Author

**Your Name**

- GitHub: [@yourusername](https://github.com/yourusername)

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- MongoDB for scalable database solutions
- JJWT project for JWT libraries

---

**Note**: This is a backend REST API service. A frontend application is needed to provide user interface functionality.
