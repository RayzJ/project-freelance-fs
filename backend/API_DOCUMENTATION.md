# Project Microservice API Documentation

## Overview
This microservice manages freelance projects, employee assignments, and payment notifications in a distributed system.

## Base URL
```
http://localhost:8081/api
```

## Authentication
Currently, no authentication is implemented. In production, add JWT or OAuth2.

## API Endpoints

### Project Management

#### Create Project
```http
POST /projects
Content-Type: application/json

{
  "clientCompanyId": 1,
  "vendorCompanyId": 2,
  "projectTitle": "E-commerce Platform",
  "projectDescription": "Build a modern e-commerce platform",
  "projectDomain": [1, 2, 3],
  "requiredMembers": 5,
  "projectBudget": 50000.00,
  "projectDuration": 90,
  "projectStartDate": "2024-01-15",
  "projectEndDate": "2024-04-15",
  "attachments": "requirements.pdf, wireframes.zip"
}
```

#### Get Project Details
```http
GET /projects/{id}
```

#### Update Project
```http
PUT /projects/{id}
Content-Type: application/json
```

#### Update Project Status
```http
PUT /projects/{id}/status?status=IN_PROGRESS
```

#### List Projects with Filters
```http
GET /projects?status=IN_PROGRESS&clientCompanyId=1
GET /projects?startDate=2024-01-01&endDate=2024-12-31
```

#### Search Projects
```http
GET /projects/search?title=ecommerce
GET /projects/search?skillIds=1,2,3
```

### Employee Assignment Management

#### Assign Employee to Project
```http
POST /projects/{projectId}/employees/{employeeId}
```

#### Update Employee Status
```http
PUT /projects/{projectId}/employees/{employeeId}/status?status=WORKING
```

#### Get Project Employees
```http
GET /projects/{projectId}/employees
GET /projects/{projectId}/employees/working
GET /projects/{projectId}/employees/status/SELECTED
```

#### Get Available Employees
```http
GET /projects/{projectId}/employees/available?skillIds=1,2,3
```

#### Remove Employee from Project
```http
DELETE /projects/{projectId}/employees/{employeeId}
```

### Employee Matching

#### Find Matching Employees
```http
GET /projects/{projectId}/matching-employees
```

#### Advanced Employee Search
```http
POST /projects/{projectId}/search-employees?skillIds=1,2,3&minProficiency=7
```

#### Analyze Skill Gaps
```http
GET /projects/{projectId}/skill-gaps?currentEmployeeIds=1,2,3
```

#### Check Employee Availability
```http
GET /employees/{employeeId}/availability
```

### Payment Management

#### Complete Project and Notify Finance
```http
POST /projects/{projectId}/complete
```

#### Get Payment Data
```http
GET /projects/{projectId}/payment-data
```

#### Manual Finance Notification
```http
POST /projects/{projectId}/notify-finance
```

#### Get Completed Projects
```http
GET /projects/completed
```

#### Bulk Finance Notification
```http
POST /projects/bulk-notify-finance
Content-Type: application/json

[1, 2, 3, 4, 5]
```

### Reports and Analytics

#### Project Summary
```http
GET /reports/projects/summary
```

#### Employee Utilization
```http
GET /reports/employees/utilization
```

#### Skill Demand Analysis
```http
GET /reports/skills/demand
```

#### Project Timeline
```http
GET /reports/projects/{projectId}/timeline
```

#### Company Projects
```http
GET /reports/companies/{companyId}/projects?role=client
GET /reports/companies/{companyId}/projects?role=vendor
```

## Status Codes

- `200 OK` - Successful GET requests
- `201 Created` - Successful POST requests
- `204 No Content` - Successful DELETE requests
- `400 Bad Request` - Invalid input data
- `404 Not Found` - Resource not found
- `409 Conflict` - Business rule violation
- `500 Internal Server Error` - Server error
- `503 Service Unavailable` - External service error

## Error Response Format

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid input data",
  "timestamp": "2024-01-15T10:30:00"
}
```

## Data Models

### Project Status Enum
- `YET_TO_START`
- `IN_PROGRESS` 
- `COMPLETED`

### Employee Status Enum
- `INTERVIEWING`
- `SELECTED`
- `WORKING`
- `TERMINATED`

## External Dependencies

### Employee Microservice (Port 8082)
- Employee details and skills
- Employee availability
- Daily rates

### Company Microservice (Port 8083)
- Company information
- Bank details for payments

### Finance Service (Port 8084)
- Payment notifications
- Bulk payment processing

## Configuration

Update `application.properties` for:
- Database connection (MySQL)
- External service URLs
- WebClient timeouts
- Logging levels

## Development

```bash
# Run application
mvn spring-boot:run

# Run tests
mvn test

# Build JAR
mvn clean package
```

## Health Check

The application will be available at `http://localhost:8081` when running.
Check `/actuator/health` for application health status (if actuator is enabled).