# Eureka Server

## Overview

This is a Spring Cloud Netflix **Eureka Server** implementation used for service discovery within a microservices architecture. It acts as a registry where microservices register themselves and discover other registered services dynamically, enabling load balancing and fault tolerance.

---

## Prerequisites

- Java 21
- Maven 3.6.3 or later
- Spring Boot 3.4.10
- Spring Cloud 2024.0.2

---

## Getting Started

### Build the Project

```bash
mvn clean install
```

### Run the Application

```bash
mvn spring-boot:run
```

### Access the Eureka Dashboard

Open your browser and go to: [http://localhost:8761](http://localhost:8761)
