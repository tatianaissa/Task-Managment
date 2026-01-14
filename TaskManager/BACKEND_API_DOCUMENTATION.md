# Task Manager Backend API Documentation

## Project Overview

The Task Manager is a mobile application that allows bosses to assign tasks to employees and track their progress through different statuses. This document provides complete backend requirements including database models, API endpoints, authentication, and business logic.

## Technology Stack Recommendations

### Backend Framework
- **Node.js** with Express.js (Recommended)
- **Alternative**: Spring Boot (Java), Django (Python), or ASP.NET Core (C#)

### Database
- **MySQL** (Primary requirement as specified)
- **Alternative**: PostgreSQL

### Authentication
- **JWT (JSON Web Tokens)** for stateless authentication
- **bcrypt** for password hashing

### Additional Tools
- **Postman/Swagger** for API documentation
- **Joi/Yup** for request validation
- **CORS** for cross-origin requests
- **dotenv** for environment variables

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('employee', 'boss') NOT NULL DEFAULT 'employee',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### Tasks Table
```sql
CREATE TABLE tasks (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    assigned_by VARCHAR(36) NOT NULL,
    assigned_to VARCHAR(36) NOT NULL,
    status ENUM('todo', 'inprogress', 'qa', 'completed') NOT NULL DEFAULT 'todo',
    priority ENUM('low', 'medium', 'high') NOT NULL DEFAULT 'medium',
    assigned_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (assigned_by) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_to) REFERENCES users(id) ON DELETE CASCADE
);
```

### Task History Table (Optional - for audit trail)
```sql
CREATE TABLE task_history (
    id VARCHAR(36) PRIMARY KEY,
    task_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    old_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

## Data Models (JSON Format)

### User Model
```json
{
    "id": "string (UUID)",
    "username": "string (required, unique)",
    "email": "string (required, unique, email format)",
    "role": "enum: employee | boss",
    "createdAt": "ISO 8601 timestamp",
    "updatedAt": "ISO 8601 timestamp"
}
```

### Task Model
```json
{
    "id": "string (UUID)",
    "title": "string (required, max 255 chars)",
    "description": "string (optional, text)",
    "assignedBy": "string (UUID, foreign key to users)",
    "assignedTo": "string (UUID, foreign key to users)",
    "status": "enum: todo | inprogress | qa | completed",
    "priority": "enum: low | medium | high",
    "assignedDate": "ISO 8601 timestamp",
    "dueDate": "ISO 8601 timestamp (required)",
    "createdAt": "ISO 8601 timestamp",
    "updatedAt": "ISO 8601 timestamp"
}
```

### Task with User Details (Response Model)
```json
{
    "id": "string (UUID)",
    "title": "string",
    "description": "string",
    "assignedBy": {
        "id": "string",
        "username": "string",
        "email": "string"
    },
    "assignedTo": {
        "id": "string",
        "username": "string",
        "email": "string"
    },
    "status": "enum: todo | inprogress | qa | completed",
    "priority": "enum: low | medium | high",
    "assignedDate": "ISO 8601 timestamp",
    "dueDate": "ISO 8601 timestamp",
    "createdAt": "ISO 8601 timestamp",
    "updatedAt": "ISO 8601 timestamp"
}
```

## API Endpoints

### Base URL
```
https://api.taskmanager.com/api/v1
```

### Authentication Endpoints

#### 1. User Registration
```http
POST /auth/register
Content-Type: application/json

Request Body:
{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "securePassword123",
    "role": "employee"
}

Response (201 Created):
{
    "success": true,
    "message": "User registered successfully",
    "data": {
        "user": {
            "id": "uuid",
            "username": "john_doe",
            "email": "john@example.com",
            "role": "employee"
        },
        "token": "jwt_token_here"
    }
}

Error Response (400 Bad Request):
{
    "success": false,
    "message": "Validation error",
    "errors": [
        {
            "field": "email",
            "message": "Email already exists"
        }
    ]
}
```

#### 2. User Login
```http
POST /auth/login
Content-Type: application/json

Request Body:
{
    "username": "john_doe",
    "password": "securePassword123"
}

Response (200 OK):
{
    "success": true,
    "message": "Login successful",
    "data": {
        "user": {
            "id": "uuid",
            "username": "john_doe",
            "email": "john@example.com",
            "role": "employee"
        },
        "token": "jwt_token_here"
    }
}

Error Response (401 Unauthorized):
{
    "success": false,
    "message": "Invalid credentials"
}
```

#### 3. Get Current User
```http
GET /auth/me
Authorization: Bearer jwt_token_here

Response (200 OK):
{
    "success": true,
    "data": {
        "user": {
            "id": "uuid",
            "username": "john_doe",
            "email": "john@example.com",
            "role": "employee"
        }
    }
}
```

### User Management Endpoints

#### 4. Get All Users
```http
GET /users
Authorization: Bearer jwt_token_here

Response (200 OK):
{
    "success": true,
    "data": {
        "users": [
            {
                "id": "uuid",
                "username": "john_doe",
                "email": "john@example.com",
                "role": "employee"
            }
        ]
    }
}
```

#### 5. Get User by ID
```http
GET /users/:id
Authorization: Bearer jwt_token_here

Response (200 OK):
{
    "success": true,
    "data": {
        "user": {
            "id": "uuid",
            "username": "john_doe",
            "email": "john@example.com",
            "role": "employee"
        }
    }
}
```

### Task Management Endpoints

#### 6. Get All Tasks
```http
GET /tasks
Authorization: Bearer jwt_token_here

Query Parameters:
- status (optional): todo | inprogress | qa | completed
- assignedTo (optional): user_id
- assignedBy (optional): user_id
- priority (optional): low | medium | high
- page (optional): integer (default: 1)
- limit (optional): integer (default: 10)

Response (200 OK):
{
    "success": true,
    "data": {
        "tasks": [
            {
                "id": "uuid",
                "title": "Design Login Screen",
                "description": "Create responsive login UI",
                "assignedBy": {
                    "id": "uuid",
                    "username": "jane_smith",
                    "email": "jane@example.com"
                },
                "assignedTo": {
                    "id": "uuid",
                    "username": "john_doe",
                    "email": "john@example.com"
                },
                "status": "todo",
                "priority": "high",
                "assignedDate": "2024-10-20T10:00:00Z",
                "dueDate": "2024-10-25T18:00:00Z",
                "createdAt": "2024-10-20T10:00:00Z",
                "updatedAt": "2024-10-20T10:00:00Z"
            }
        ],
        "pagination": {
            "page": 1,
            "limit": 10,
            "total": 25,
            "totalPages": 3
        }
    }
}
```

#### 7. Get Tasks by Status
```http
GET /tasks/status/:status
Authorization: Bearer jwt_token_here

Parameters:
- status: todo | inprogress | qa | completed

Response (200 OK):
{
    "success": true,
    "data": {
        "tasks": [...],
        "count": 5
    }
}
```

#### 8. Get User's Tasks
```http
GET /tasks/my-tasks
Authorization: Bearer jwt_token_here

Query Parameters:
- status (optional): filter by status
- page (optional): integer (default: 1)
- limit (optional): integer (default: 10)

Response (200 OK):
{
    "success": true,
    "data": {
        "tasks": [...],
        "pagination": {...}
    }
}
```

#### 9. Create New Task
```http
POST /tasks
Authorization: Bearer jwt_token_here
Content-Type: application/json

Request Body:
{
    "title": "Design Login Screen",
    "description": "Create responsive login UI with proper validation",
    "assignedTo": "user_uuid",
    "priority": "high",
    "dueDate": "2024-10-25T18:00:00Z"
}

Response (201 Created):
{
    "success": true,
    "message": "Task created successfully",
    "data": {
        "task": {
            "id": "uuid",
            "title": "Design Login Screen",
            "description": "Create responsive login UI with proper validation",
            "assignedBy": {
                "id": "uuid",
                "username": "jane_smith",
                "email": "jane@example.com"
            },
            "assignedTo": {
                "id": "uuid",
                "username": "john_doe",
                "email": "john@example.com"
            },
            "status": "todo",
            "priority": "high",
            "assignedDate": "2024-10-20T10:00:00Z",
            "dueDate": "2024-10-25T18:00:00Z",
            "createdAt": "2024-10-20T10:00:00Z",
            "updatedAt": "2024-10-20T10:00:00Z"
        }
    }
}
```

#### 10. Update Task Status
```http
PATCH /tasks/:id/status
Authorization: Bearer jwt_token_here
Content-Type: application/json

Request Body:
{
    "status": "inprogress"
}

Response (200 OK):
{
    "success": true,
    "message": "Task status updated successfully",
    "data": {
        "task": {
            "id": "uuid",
            "status": "inprogress",
            "updatedAt": "2024-10-20T12:00:00Z"
        }
    }
}
```

#### 11. Update Task
```http
PUT /tasks/:id
Authorization: Bearer jwt_token_here
Content-Type: application/json

Request Body:
{
    "title": "Updated title",
    "description": "Updated description",
    "assignedTo": "user_uuid",
    "priority": "medium",
    "dueDate": "2024-10-30T18:00:00Z"
}

Response (200 OK):
{
    "success": true,
    "message": "Task updated successfully",
    "data": {
        "task": {...}
    }
}
```

#### 12. Delete Task
```http
DELETE /tasks/:id
Authorization: Bearer jwt_token_here

Response (200 OK):
{
    "success": true,
    "message": "Task deleted successfully"
}
```

#### 13. Get Task Statistics
```http
GET /tasks/stats
Authorization: Bearer jwt_token_here

Response (200 OK):
{
    "success": true,
    "data": {
        "stats": {
            "total": 25,
            "todo": 5,
            "inprogress": 8,
            "qa": 7,
            "completed": 5,
            "byPriority": {
                "high": 10,
                "medium": 10,
                "low": 5
            },
            "overdue": 3
        }
    }
}
```

## Authentication & Authorization

### JWT Token Structure
```json
{
    "header": {
        "alg": "HS256",
        "typ": "JWT"
    },
    "payload": {
        "userId": "uuid",
        "username": "john_doe",
        "role": "employee",
        "iat": 1635724800,
        "exp": 1635811200
    }
}
```

### Authorization Rules
1. **All endpoints require authentication** except `/auth/register` and `/auth/login`
2. **Task Creation**: Only authenticated users can create tasks
3. **Task Assignment**: Anyone can assign tasks to anyone (as per requirement)
4. **Task Updates**: Users can update status of tasks assigned to them
5. **Task Deletion**: Only the task creator or assigned user can delete tasks
6. **User Management**: All users can view other users for task assignment

## Error Handling

### Standard Error Response Format
```json
{
    "success": false,
    "message": "Error description",
    "error": {
        "code": "ERROR_CODE",
        "details": "Detailed error information"
    },
    "timestamp": "2024-10-20T10:00:00Z"
}
```

### HTTP Status Codes
- `200` - Success
- `201` - Created
- `400` - Bad Request (validation errors)
- `401` - Unauthorized (authentication required)
- `403` - Forbidden (insufficient permissions)
- `404` - Not Found
- `409` - Conflict (duplicate data)
- `422` - Unprocessable Entity (validation errors)
- `500` - Internal Server Error

## Validation Rules

### User Registration
- `username`: 3-50 characters, alphanumeric + underscore
- `email`: valid email format, unique
- `password`: minimum 8 characters, at least 1 uppercase, 1 lowercase, 1 number
- `role`: must be 'employee' or 'boss'

### Task Creation
- `title`: required, max 255 characters
- `description`: optional, max 1000 characters
- `assignedTo`: required, must be valid user ID
- `priority`: must be 'low', 'medium', or 'high'
- `dueDate`: required, must be future date

### Task Status Update
- `status`: must be 'todo', 'inprogress', 'qa', or 'completed'
- Only specific transitions allowed:
  - todo → inprogress
  - inprogress → qa
  - qa → completed
  - Any status can go back to previous status

## Security Requirements

### Password Security
- Hash passwords using bcrypt with salt rounds ≥ 12
- Never store plain text passwords
- Implement password complexity requirements

### JWT Security
- Use strong secret key (minimum 256 bits)
- Set appropriate expiration time (recommended: 24 hours)
- Implement token refresh mechanism
- Store tokens securely on client side

### Input Validation
- Validate all input data
- Sanitize user inputs to prevent SQL injection
- Use parameterized queries
- Implement rate limiting for authentication endpoints

### CORS Configuration
```javascript
{
    origin: ['http://localhost:3000', 'https://yourdomain.com'],
    credentials: true,
    methods: ['GET', 'POST', 'PUT', 'PATCH', 'DELETE'],
    allowedHeaders: ['Content-Type', 'Authorization']
}
```

## Environment Variables

```bash
# Database Configuration
DB_HOST=localhost
DB_PORT=3306
DB_NAME=taskmanager
DB_USER=your_db_user
DB_PASSWORD=your_db_password

# JWT Configuration
JWT_SECRET=your-super-secret-jwt-key-min-256-bits
JWT_EXPIRES_IN=24h

# Server Configuration
PORT=3000
NODE_ENV=development

# Email Configuration (for notifications)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USER=your-email@gmail.com
SMTP_PASS=your-email-password
```



## Implementation Checklist

### Phase 1: Basic Setup
- [ ] Set up Node.js/Express server
- [ ] Configure MySQL database connection
- [ ] Implement basic CORS and middleware
- [ ] Set up environment variables

### Phase 2: Authentication
- [ ] Implement user registration endpoint
- [ ] Implement user login endpoint
- [ ] Set up JWT token generation and validation
- [ ] Create authentication middleware

### Phase 3: User Management
- [ ] Create user model and database schema
- [ ] Implement get all users endpoint
- [ ] Implement get user by ID endpoint
- [ ] Add user validation

### Phase 4: Task Management
- [ ] Create task model and database schema
- [ ] Implement create task endpoint
- [ ] Implement get tasks endpoints (all, by status, by user)
- [ ] Implement update task endpoint
- [ ] Implement delete task endpoint
- [ ] Add task validation

### Phase 5: Advanced Features
- [ ] Implement task statistics endpoint
- [ ] Add pagination to task listings
- [ ] Implement task history/audit trail
- [ ] Add search and filtering capabilities

### Phase 6: Testing & Deployment
- [ ] Write unit tests for all endpoints
- [ ] Write integration tests
- [ ] Set up deployment configuration
- [ ] Configure production environment variables
- [ ] Deploy to production server

## Additional Recommendations

### Performance Optimization
- Implement database indexing on frequently queried fields
- Use connection pooling for database connections
- Implement caching for frequently accessed data
- Optimize database queries to avoid N+1 problems

### Monitoring & Logging
- Implement comprehensive logging
- Set up error tracking (e.g., Sentry)
- Monitor API performance and usage
- Set up health check endpoints

### Scalability Considerations
- Design database schema for horizontal scaling
- Implement proper database migrations
- Consider using Redis for session storage
- Plan for load balancing if needed

### Mobile App Integration
- Ensure all API responses are mobile-friendly
- Implement proper error handling for network issues
- Consider implementing offline capability
- Add push notification support

This documentation provides everything needed to implement a complete backend server for the Task Manager mobile application. The backend team can use this as a comprehensive guide to build a robust, secure, and scalable API server.