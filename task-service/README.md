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

## Configuration

Application properties can be configured in `src/main/resources/application.yml`:
