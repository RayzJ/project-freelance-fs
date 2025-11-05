# Project Microservice

A Spring Boot microservice for managing freelance projects, employee matching, and payment notifications.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+ (for production)

## Setup

### 1. Database Setup
```bash
# Create MySQL database
mysql -u root -p
CREATE DATABASE project_microservice_db;

# Option A: Use provided SQL files (Recommended)
mysql -u root -p project_microservice_db < src/main/resources/schema.sql
mysql -u root -p project_microservice_db < src/main/resources/data.sql

# Option B: Let Spring Boot create tables automatically
# Uncomment SQL initialization in application.properties
```

### 2. Configuration
Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build and Run
```bash
# Build the project
mvn clean compile

# Run tests
mvn test

# Run the application
mvn spring-boot:run
```

## Configuration

The application uses the following external services:
- Employee Microservice (port 8082)
- Company Microservice (port 8083)
- Finance Service (port 8084)

Update the service URLs in `application.properties` as needed.

## Project Structure

```
src/
├── main/java/com/freelance/project/
│   ├── ProjectMicroserviceApplication.java
│   ├── config/          # Configuration classes
│   ├── entity/          # JPA entities
│   ├── repository/      # Data repositories
│   ├── service/         # Business logic
│   ├── controller/      # REST controllers
│   ├── dto/             # Data transfer objects
│   ├── client/          # External service clients
│   └── exception/       # Custom exceptions
└── test/                # Test classes
```

## API Documentation

The application will be available at `http://localhost:8081` when running.

## Database Schema

The application uses three main tables:

- **projects** - Main project information with status tracking
- **project_skill_requirements** - Many-to-many relationship between projects and required skills  
- **project_employees** - Employee assignments with status transitions and working days calculation

See `DATABASE_SETUP.md` for detailed schema information and setup instructions.

## Sample Data

The `data.sql` file includes:
- 10 sample projects across different domains (e-commerce, banking, healthcare, etc.)
- Various project statuses (YET_TO_START, IN_PROGRESS, COMPLETED)
- Employee assignments with different statuses
- Skill requirements mapping to demonstrate matching functionality

## Testing

The application includes:
- Unit tests with H2 in-memory database
- Test data automatically loaded from `src/test/resources/data.sql`
- Integration tests for all major functionality
- Comprehensive error handling validation