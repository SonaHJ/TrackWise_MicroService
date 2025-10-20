# User Service

## Overview
The User Service is a microservice responsible for user management, authentication, and authorization in the TrackWise application. It provides RESTful APIs for user registration, authentication, and profile management.

## Features
- User registration and authentication
- JWT-based authentication
- User profile management
- Service discovery with Eureka
- RESTful API endpoints
- Input validation
- Role-based access control

## Tech Stack
- **Java 21**
- **Spring Boot 3.4.10**
- **Spring Security**
- **Spring Data JPA**
- **MySQL Database**
- **Spring Cloud Netflix Eureka Client**
- **JWT (JSON Web Tokens)**
- **Maven**

## Prerequisites
- Java 21 or later
- MySQL Server
- Maven 3.6.0 or later
- Eureka Server (for service discovery)

## Configuration
Update the following properties in `src/main/resources/application.yaml`:

```yaml
server:
  port: 8081

spring:
  application:
    name: user-service
  datasource:
    url: jdbc:mysql://localhost:3306/user
    username: your_username
    password: your_password

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/

jwt:
  secret: your-jwt-secret-key
  expiration: 1800000  # 30 minutes in milliseconds
```

## API Endpoints

### Authentication
- `POST /auth/register` - Register a new user
- `POST /auth/login` - Authenticate and get JWT token
- `POST /auth/validate` - Validate JWT token

### User Management
- `GET /users/profile` - Get current user profile
- `GET /users` - Get all users (Admin only)
- `GET /users/{id}` - Get user by ID
- `POST /users/batch` - Get multiple users by IDs

## Running the Application

1. Start the Eureka Server
2. Start the MySQL database
3. Build the application:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The service will be available at `http://localhost:8081`

## Authentication
All endpoints except `/auth/register` and `/auth/login` require a valid JWT token in the `Authorization` header:
```
Authorization: Bearer <your-jwt-token>
```

## Database
By default, the application uses H2 in-memory database for development. For production, configure a MySQL database in `application.yaml`.

## Contributing
1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details
