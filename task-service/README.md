# Task Service

## Overview
Task Service is a core microservice in the TrackWise application ecosystem, responsible for managing tasks, their assignments, and related operations. Built with Spring Boot and following microservices architecture principles, it provides a robust and scalable solution for task management.

## Features

- **Task Management**: Create, read, update, and delete tasks
- **Task Assignment**: Assign tasks to users and track their status
- **RESTful API**: Comprehensive API for task operations
- **Service Discovery**: Integrated with Eureka for service discovery
- **API Documentation**: Auto-generated OpenAPI/Swagger documentation
- **Security**: Spring Security integration for authentication and authorization
- **Asynchronous Processing**: Support for async operations with `@EnableAsync`
- **Feign Client**: For inter-service communication

## Tech Stack

- **Java 21**
- **Spring Boot 3.4.10**
- **Spring Cloud 2024.0.2**
- **Spring Data JPA**
- **H2 Database** (for development)
- **MapStruct** for object mapping
- **Lombok** for reducing boilerplate code
- **Springdoc OpenAPI** for API documentation
- **Kafka** for event-driven architecture

## Getting Started

### Prerequisites

- Java 21 JDK
- Maven 3.6.0 or later
- Eureka Server (for service discovery)
- Kafka (if using event-driven features)

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/SonaHJ/TrackWise_MicroService.git
   cd TrackWise_MicroService/task-service
   ```

2. Build the project:
   ```bash
   mvn clean install
   ```

3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The service will start on the default port (8080) and register itself with the Eureka server.

## API Documentation

Once the service is running, you can access the API documentation at:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI docs: http://localhost:8080/v3/api-docs

## Configuration

Application properties can be configured in `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  application:
    name: task-service
  datasource:
    url: jdbc:h2:mem:taskdb
    username: sa
    password: password
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

# Eureka Client Configuration
eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
```

## Development

### Code Style

This project follows the Google Java Style Guide with some modifications. Please ensure your code adheres to the following:
- 4 spaces for indentation
- 120 character line length
- K&R style braces

### Building

```bash
mvn clean package
```

### Testing

Run all tests:

```bash
mvn test
```

Run a specific test:

```bash
mvn test -Dtest=YourTestClass
```

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Contact

For any questions or feedback, please open an issue in the repository.
