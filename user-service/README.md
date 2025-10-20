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
Update the properties in `src/main/resources/application.yaml`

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
