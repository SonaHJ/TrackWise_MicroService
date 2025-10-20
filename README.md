# TrackWise Microservices Architecture

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

TrackWise is a comprehensive microservices-based application with both frontend and backend services, designed for efficient resource tracking and management.

## 🏗️ Architecture Overview

TrackWise follows a microservices architecture with the following components:

### Backend Services

1. **API Gateway** (`/api-gateway`)
   - Single entry point for all client requests
   - Request routing and load balancing
   - Authentication and authorization
   - Rate limiting and circuit breaking

2. **Eureka Server** (`/eureka-server`)
   - Service registry and discovery
   - Load balancing and failover
   - Service health monitoring

3. **User Service** (`/user-service`)
   - User authentication and authorization
   - User profile management
   - Role-based access control

4. **Task Service** (`/task-service`)
   - Task creation and management
   - Task assignment and tracking
   - Task status updates

5. **Storage Solution Service** (`/storagesolution-service`)
   - File upload and management
   - Document storage and retrieval
   - Asset versioning

6. **Notification Service** (`/notification-service`)
   - Real-time notifications
   - Email/SMS alerts
   - In-app messaging

### Frontend

1. **TrackWise UI** (`/trackwise-ui`)
   - Modern React.js based user interface
   - Responsive design for all devices
   - Real-time updates using WebSockets
   - Interactive dashboards and reporting

```mermaid
graph TD
    subgraph Frontend
        UI[TrackWise UI] -->|API Calls| APIGateway
    end
    
    subgraph Backend [Backend Services]
        APIGateway[API Gateway] -->|Service Discovery| Eureka[Eureka Server]
        
        subgraph Core Services
            UserS[User Service]
            TaskS[Task Service]
            StorageS[Storage Service]
            NotifS[Notification Service]
        end
        
        APIGateway -->|Routes| UserS
        APIGateway -->|Routes| TaskS
        APIGateway -->|Routes| StorageS
        APIGateway -->|Routes| NotifS
        
        UserS -->|MongoDB| UserDB[(User DB)]
        TaskS -->|MongoDB| TaskDB[(Task DB)]
        StorageS -->|MongoDB| StorageDB[(Storage DB)]
    end
    
    subgraph Infrastructure
        Eureka
        UserDB
        TaskDB
        StorageDB
    end
    
    style Frontend fill:#e1f5fe,stroke:#01579b
    style Backend fill:#e8f5e9,stroke:#2e7d32
    style Infrastructure fill:#f3e5f5,stroke:#7b1fa2
```

## 🚀 Getting Started

### Prerequisites

- Java 17+ (for backend services)
- Node.js 16+ (for frontend)
- npm 8+ or yarn
- Docker & Docker Compose (for containerization)
- MongoDB (or use Docker to run a containerized version)
- Eureka Server (for service discovery)

## 🛠️ Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/TrackWise_MicroService.git
   cd TrackWise_MicroService
   ```

2. Start the infrastructure (MongoDB, Eureka Server, etc.):
   ```bash
   docker-compose up -d
   ```

3. Build and run services:
   ```bash
   # Build all services
   ./mvnw clean install
   
   # Or build individual services
   cd service-name
   ./mvnw spring-boot:run
   ```

4. Start the frontend:
   ```bash
   cd trackwise-ui
   npm install
   npm start
   ```

## 🔧 Configuration

Each service has its own `application.yml` or `application.properties` for configuration. Common configurations include:

- Database connections
- Service ports
- Eureka server URL
- JWT secret keys
- External service endpoints

## 🌐 API Documentation

API documentation is available through Swagger UI for each service:
- API Gateway: `http://localhost:8080/swagger-ui.html`
- User Service: `http://localhost:8081/swagger-ui.html`
- Task Service: `http://localhost:8082/swagger-ui.html`
- (Update ports as per your configuration)

## 🧪 Testing

Run tests for each service:
```bash
# For backend services
./mvnw test

# For frontend
cd trackwise-ui
npm test
```

## 🚀 Deployment

### Using Docker
```bash
# Build all services
docker-compose build

# Start all services
docker-compose up -d
```

### Kubernetes
Kubernetes deployment files are available in the `k8s/` directory of each service.

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [Spring Boot](https://spring.io/projects/spring-boot)
- [React](https://reactjs.org/)
- [MongoDB](https://www.mongodb.com/)
- [Docker](https://www.docker.com/)
- [Netflix Eureka](https://github.com/Netflix/eureka)
