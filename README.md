# TrackWise Microservices Architecture

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

TrackWise is a comprehensive microservices-based application with both frontend and backend services, designed for efficient task tracking and management.

## Architecture Overview

TrackWise follows a microservices architecture with the following components:

### Backend Services

1. **API Gateway** (`/api-gateway`)
   - Single entry point for all client requests
   - Request routing and load balancing
   - Authentication

2. **Eureka Server** (`/eureka-server`)
   - Service registry and discovery
   - Load balancing and failover
   - Service health monitoring

3. **User Service** (`/user-service`)
   - User authentication
   - User profile management

4. **Task Service** (`/task-service`)
   - Task creation and management
   - Task assignment and tracking
   - Task status updates - sending events

5. **Storage Solution Service** (`/storagesolution-service`)
   - File upload and management
   - Document storage and retrieval
   - Migrating files from DB to GCS

6. **Notification Service** (`/notification-service`)
   - Real-time notifications
   - Sending mail based on Kafka events

### Frontend

1. **TrackWise UI** (`/trackwise-ui`)
   - Modern Angular based user interface

---

## Sequence Diagram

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
````

---

## Description of the Sequence Flow

### User Login/Registration:

* User enters credentials on the UI.
* UI sends login/register request to **API Gateway**.
* Gateway forwards the request *without authentication* to **User Service**.
* User Service validates credentials.

    * If valid, returns a JWT token.
    * If invalid, returns an error message.
* UI displays tasks if login is successful.

### Fetching Tasks:

* UI sends request to API Gateway with JWT token.
* Gateway authenticates the token.
* Gateway forwards the request to **Task Service**.
* Task Service returns the list of tasks.

### Creating a New Task with Attachments:

* UI submits a new task creation request with attached file(s).
* For each file:

    * UI uploads file to **Storage Service** (Google Cloud Storage).
    * Storage Service stores the file, sends upload event (via Kafka), and returns metadata (attachment URL).
* UI sends task creation request (including attachment metadata) to API Gateway.
* Gateway authenticates and forwards the request to Task Service.
* Task Service creates the task, associates attachment URLs.
* Task Service publishes notifications (via Kafka) for:

    * The user who created the task.
    * The user assigned to the task.
* Notification Service consumes notification events from Kafka and sends emails accordingly.

### Service Discovery:

* All microservices (Gateway, User Service, Task Service, Notification Service, Storage Service) register themselves with **Eureka**.
* Services discover each other through Eureka for load balancing and routing.

---

## 🚀 Getting Started

### Prerequisites

* Java 21+ (for backend services)
* Angular 20 (for frontend)
* H2-Console (For Task DB)
* SQL Server (For User DB)
* Kafka (For Event Driven Architecture)
* Google Cloud Storage (For File Storage)
  * create project, bucket and service account
* Eureka Server (for service discovery)

---

##  Configuration

Each service has its own `application.yml` for configuration. 

Common configurations include:

* Database connections
* Service ports
* Eureka server URL
* JWT secret keys
* External service endpoints

---

## API Documentation

API documentation is available through Swagger UI for each service:

* User Service: `http://localhost:8080/swagger-ui.html`
* Task Service: `http://localhost:8081/swagger-ui.html`
* Storage Solution Service: `http://localhost:8085/swagger-ui.html`

---