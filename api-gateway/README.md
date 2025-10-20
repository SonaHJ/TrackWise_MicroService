# API Gateway - TrackWise Microservices

## Overview
This is the API Gateway service for the TrackWise Microservices architecture. It acts as a single entry point for all client requests, handling routing, authentication, and request/response transformation between clients and microservices.

## Features
- **Request Routing**: Routes requests to appropriate microservices
- **Authentication & Authorization**: Handles JWT validation and role-based access control
- **Load Balancing**: Distributes traffic across multiple service instances
- **Rate Limiting**: Protects services from excessive requests
- **Request/Response Transformation**: Modifies requests/responses as needed
- **CORS Support**: Handles Cross-Origin Resource Sharing
- **Request Logging**: Logs all incoming requests for monitoring and debugging

## Prerequisites
- Node.js (v16.x or later)
- npm (v8.x or later) or Yarn
- Docker (optional, for containerization)
- Redis (for rate limiting and caching)

## Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/TrackWise_MicroService.git
   cd api-gateway
   ```

2. Install dependencies:
   ```bash
   npm install
   # or
   yarn install
   ```

3. Set up environment variables (see [Environment Variables](#environment-variables))

## Configuration

### Environment Variables
Create a `.env` file in the root directory with the following variables:

```env
NODE_ENV=development
PORT=3000
JWT_SECRET=your_jwt_secret
REDIS_URL=redis://localhost:6379
SERVICE_TIMEOUT=5000
RATE_LIMIT_WINDOW_MS=900000  # 15 minutes
RATE_LIMIT_MAX=100           # Max requests per window
```

## Running the Application

### Development Mode
```bash
npm run dev
# or
yarn dev
```

### Production Mode
```bash
npm start
# or
yarn start
```

### Using Docker
```bash
docker-compose up --build
```

## API Documentation
API documentation is available at `/api-docs` when running in development mode.

## Testing

### Unit Tests
```bash
npm test
# or
yarn test
```

### Integration Tests
```bash
npm run test:integration
# or
yarn test:integration
```

## Deployment

### Prerequisites
- Docker and Docker Compose
- Cloud provider account (AWS/GCP/Azure)
- CI/CD pipeline setup (GitHub Actions/GitLab CI)

### Steps
1. Build the Docker image:
   ```bash
   docker build -t trackwise/api-gateway .
   ```

2. Push to container registry:
   ```bash
   docker push trackwise/api-gateway:latest
   ```

3. Deploy using your preferred orchestration tool (Kubernetes, Docker Swarm, etc.)

## Contributing
1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License
Distributed under the MIT License. See `LICENSE` for more information.

## Support
For support, please open an issue in the GitHub repository.
