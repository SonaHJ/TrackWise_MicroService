# TrackWise API Gateway

## Overview

The **TrackWise API Gateway** serves as the centralized entry point to the TrackWise microservices architecture. It routes client requests to appropriate microservices, handles JWT authentication, performs load balancing, and manages cross-cutting concerns such as logging, metrics, and API documentation aggregation.

---

## Features

- **Request Routing:** Routes client requests based on URL patterns to backend microservices.
- **JWT Authentication:** Validates JSON Web Tokens for secure access control.
- **Load Balancing:** Supports distribution of requests across multiple service instances using service discovery.
---

## Technology Stack

- Java 21
- Spring Boot 3.4.10
- Spring Cloud Gateway
- Spring Security (JWT)
- Spring Boot Actuator
- Springdoc OpenAPI / Swagger UI
- Spring Cloud Discovery Client (Eureka/Consul)
- Maven (build tool)

---

## Prerequisites

- Java Development Kit (JDK) 21+
- Maven 3.8+
- Running backend microservices registered in service discovery or accessible via fixed URLs

---

