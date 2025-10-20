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
sequenceDiagram
    participant UI as TrackWise UI
    participant G as API Gateway
    participant US as User Service
    participant TS as Task Service
    participant SS as Storage Service
    participant NS as Notification Service
    participant E as Eureka Server
    participant DB_User as User DB (SQL)
    participant DB_Task as Task DB (H2)
    participant GCS as Google Cloud Storage
    participant K as Kafka

    %% Service Registration
    activate E
    US->>E: Register Service
    TS->>E: Register Service
    SS->>E: Register Service
    NS->>E: Register Service
    deactivate E

    %% User Registration Flow
    UI->>G: POST /api/register (user details)
    G->>US: Forward registration
    US->>DB_User: Save user details
    DB_User-->>US: User created
    US-->>G: Success response
    G-->>UI: Registration successful

    %% User Login Flow
    UI->>G: POST /api/login (credentials)
    G->>US: Forward login
    US->>DB_User: Validate credentials
    alt Valid credentials
        US->>US: Generate JWT
        US-->>G: JWT token
        G-->>UI: Login successful + JWT
    else Invalid credentials
        US-->>G: Invalid credentials
        G-->>UI: Login failed
    end

    %% Get Tasks Flow
    UI->>G: GET /api/tasks (with JWT)
    G->>US: Validate JWT
    alt JWT valid
        G->>TS: Get tasks
        TS->>DB_Task: Query tasks
        DB_Task-->>TS: Task list
        TS-->>G: Task list
        G-->>UI: Display tasks
    else JWT invalid
        G-->>UI: Unauthorized
    end

    %% Create Task with File Attachment
    UI->>G: POST /api/tasks (with file + JWT)
    G->>US: Validate JWT
    alt JWT valid
        G->>TS: Create task
        TS->>SS: Upload file
        SS->>GCS: Store file
        GCS-->>SS: File metadata
        SS-->>TS: File URL
        TS->>DB_Task: Save task with file URL
        TS->>K: Publish task_created event
        K->>NS: Consume task_created
        NS->>US: Get user details
        US-->>NS: User emails
        NS->>NS: Send email notifications
        DB_Task-->>TS: Task saved
        TS-->>G: Task created
        G-->>UI: Task created
    else JWT invalid
        G-->>UI: Unauthorized
    end

    %% Service Discovery
    note over G: For each request:
    G->>E: Discover service
    E-->>G: Return service instance
    G->>Service: Forward request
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
