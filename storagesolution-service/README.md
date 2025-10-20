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
  - MySQL database

## Configuration

Update the properties in `src/main/resources/application.yaml`