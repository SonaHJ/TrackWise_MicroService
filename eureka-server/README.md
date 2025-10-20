# Eureka Server

This is a Spring Cloud Netflix Eureka Server implementation for service discovery in a microservices architecture. It serves as a registry where microservices can register themselves and discover other services.

## Prerequisites

- Java 21
- Maven 3.6.3 or later
- Spring Boot 3.4.10
- Spring Cloud 2024.0.2

## Getting Started

### Building the Project

```bash
mvn clean install
```

### Running the Application

1. Start the Eureka Server:
```bash
mvn spring-boot:run
```

2. Access the Eureka Dashboard:
   - Open your browser and go to: [http://localhost:8761](http://localhost:8761)

## Configuration

The default configuration includes:
- Server port: 8761
- Eureka server self-preservation mode: enabled
- Default zone: http://localhost:8761/eureka/

## Features

- Service registration and discovery
- High availability support (when deployed in multiple instances)
- Dashboard for monitoring registered instances
- Self-preservation mode to prevent service registration issues during network problems

## Dependencies

- Spring Cloud Netflix Eureka Server
- Spring Boot Starter Web
- Spring Boot Starter Test (for testing)

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
