# Notification Service

A microservice responsible for handling all notification-related functionality in the TrackWise system. This service manages the creation, delivery, and tracking of various types of notifications including email, SMS, and in-app notifications.

## Features

- **Multi-channel Notifications**: Send notifications via email, SMS, and in-app messaging
- **Templates**: Support for customizable notification templates
- **Scheduling**: Schedule notifications for future delivery
- **Delivery Tracking**: Track notification delivery status and user engagement
- **Retry Mechanism**: Automatic retry for failed notifications
- **Rate Limiting**: Prevent notification spam with configurable rate limits

## Prerequisites

- .NET 6.0 SDK or later
- Docker (for containerized deployment)
- RabbitMQ (for message queuing)
- SMTP server (for email notifications)
- SMS Gateway (for SMS notifications)

## Getting Started

### Environment Variables

Create a `.env` file in the root directory with the following variables:

```env
ASPNETCORE_ENVIRONMENT=Development
ConnectionStrings__DefaultConnection=your_connection_string_here
RabbitMQ__Host=localhost
RabbitMQ__Username=guest
RabbitMQ__Password=guest
SMTP__Host=smtp.example.com
SMTP__Port=587
SMTP__Username=your_email@example.com
SMTP__Password=your_email_password
SMS__ApiKey=your_sms_api_key
```

### Running Locally

1. Clone the repository
2. Navigate to the project directory
3. Restore dependencies:
   ```bash
   dotnet restore
   ```
4. Run the application:
   ```bash
   dotnet run
   ```

### Running with Docker

```bash
docker-compose up --build
```

## API Documentation

API documentation is available at `/swagger` when running in development mode.

## Testing

Run the test suite with:

```bash
dotnet test
```

## Deployment

### Docker

Build and push the Docker image:

```bash
docker build -t trackwise/notification-service:latest .
docker push trackwise/notification-service:latest
```

### Kubernetes

Deploy to Kubernetes:

```bash
kubectl apply -f k8s/
```

## Monitoring

The service exposes metrics on `/metrics` endpoint for Prometheus scraping.

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
