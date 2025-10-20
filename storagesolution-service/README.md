# Storage Solution Service

A microservice for handling file storage operations with support for multiple storage backends including local storage, Google Cloud Storage, and database storage.

## Features

- **Multiple Storage Options**:
  - Local file system storage
  - Google Cloud Storage integration
  - Database storage for small files
- **RESTful API**: Easy integration with other services
- **Cross-Origin Support**: Pre-configured for frontend development
- **File Management**: Upload, download, and delete files
- **Scalable**: Built with Spring Boot for easy scaling

## API Endpoints

### File Operations (Local/Google Cloud Storage)
- `POST /upload` - Upload one or multiple files
  - Parameters:
    - `files`: List of files to upload (required)
    - `isGoogleStorage`: Boolean flag to use Google Cloud Storage (default: false)

- `GET /files` - Get list of all uploaded files
- `GET /files/{filename:.+}` - Download a specific file
- `DELETE /files/{filename:.+}` - Delete a specific file

### Database Storage Operations
- `POST /db/upload` - Upload files to database
- `GET /db/files` - Get list of all files in database
- `GET /db/files/{id}` - Download a specific file from database
- `DELETE /db/files/{id}` - Delete a specific file from database

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- For Google Cloud Storage:
  - Google Cloud SDK installed and configured
  - Appropriate service account credentials
- For database storage:
  - MySQL/PostgreSQL database (configured in `application.properties`)

## Configuration

Update the following properties in `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration (for database storage)
spring.datasource.url=jdbc:mysql://localhost:3306/your_database
spring.datasource.username=your_username
spring.datasource.password=your_password

# File Storage Configuration
file.upload-dir=uploads/

# Google Cloud Storage Configuration
google.cloud.storage.bucket-name=your-bucket-name
google.cloud.storage.project-id=your-project-id
```

## Building and Running

1. Clone the repository
2. Configure the application properties
3. Build the project:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The service will be available at `http://localhost:8080`

## Usage Examples

### Upload Files
```bash
# Upload to local storage
curl -X POST -F "files=@file1.txt" -F "files=@file2.jpg" http://localhost:8080/upload

# Upload to Google Cloud Storage
curl -X POST -F "files=@file1.txt" -F "isGoogleStorage=true" http://localhost:8080/upload
```

### List Files
```bash
# List all files
curl http://localhost:8080/files

# List all files in database
curl http://localhost:8080/db/files
```

### Download a File
```bash
# Download from local/Google Cloud Storage
curl -o downloaded_file.txt http://localhost:8080/files/example.txt

# Download from database
curl -o downloaded_file.txt http://localhost:8080/db/files/1
```

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details
