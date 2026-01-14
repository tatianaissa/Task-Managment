# Task Manager Backend API

A complete RESTful API for task management with user authentication, role-based access control, and comprehensive task tracking.

## 🚀 Quick Start

### Prerequisites
- Node.js (v14 or higher)
- MySQL (v5.7 or higher)
- npm or yarn

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd task_manager_server
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Environment Setup**
   ```bash
   cp .env.example .env
   # Edit .env with your database credentials
   ```

4. **Database Setup**
   ```bash
   # Create database (tables will be created automatically)
   mysql -u root -p -e "CREATE DATABASE taskmanager;"
   ```

5. **Seed Sample Data**
   ```bash
   npm run seed
   ```

6. **Start the server**
   ```bash
   # Development
   npm run dev
   
   # Production
   npm start
   ```

The API will be available at `http://localhost:3000`

## 📚 API Documentation

### Base URL
```
http://localhost:3000/api/v1
```

### Authentication
All protected endpoints require a Bearer token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## 🔐 Authentication Endpoints

### Register User
```http
POST /api/v1/auth/register

Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com", 
  "password": "Password123",
  "role": "employee"
}
```

**Response:**
```json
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
```

### Login
```http
POST /api/v1/auth/login

Content-Type: application/json

{
  "username": "john_doe",
  "password": "Password123"
}
```

### Get Current User
```http
GET /api/v1/auth/me
Authorization: Bearer <token>
```

## 👥 User Management Endpoints

### Get All Users
```http
GET /api/v1/users
Authorization: Bearer <token>
```

### Get User by ID
```http
GET /api/v1/users/:id
Authorization: Bearer <token>
```

### Search Users
```http
GET /api/v1/users/search?q=john
Authorization: Bearer <token>
```

## 📋 Task Management Endpoints

### Get All Tasks
```http
GET /api/v1/tasks?status=todo&priority=high&page=1&limit=10
Authorization: Bearer <token>
```

**Query Parameters:**
- `status`: todo | inprogress | qa | completed
- `assignedTo`: user_id
- `assignedBy`: user_id  
- `priority`: low | medium | high
- `page`: integer (default: 1)
- `limit`: integer (default: 10)

### Create Task
```http
POST /api/v1/tasks
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Design Login Screen",
  "description": "Create responsive login UI",
  "assignedTo": "user_uuid",
  "priority": "high",
  "dueDate": "2024-12-25T18:00:00Z"
}
```

### Update Task
```http
PUT /api/v1/tasks/:id
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Updated title",
  "description": "Updated description",
  "priority": "medium"
}
```

### Update Task Status
```http
PATCH /api/v1/tasks/:id/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "inprogress"
}
```

### Get My Tasks
```http
GET /api/v1/tasks/my-tasks?status=todo&page=1&limit=10
Authorization: Bearer <token>
```

### Get Tasks by Status
```http
GET /api/v1/tasks/status/todo
Authorization: Bearer <token>
```

### Get Task Statistics
```http
GET /api/v1/tasks/stats
Authorization: Bearer <token>
```

**Response:**
```json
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

### Delete Task
```http
DELETE /api/v1/tasks/:id
Authorization: Bearer <token>
```

## 📊 Database Schema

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

## 🛠️ Development Commands

```bash
# Start development server
npm run dev

# Seed database with sample data
npm run seed

# Clear all data from database
npm run db:clear

# Reset database (clear + seed)
npm run db:reset

# Show database commands help
npm run db:help
```

## 🔒 Security Features

- **Password hashing** using bcrypt (12 salt rounds)
- **JWT authentication** with configurable expiration
- **Rate limiting** (1000 requests per 15 minutes globally, 5 requests per 15 minutes for auth)
- **Helmet** for security headers
- **Input validation** using Joi
- **SQL injection protection** using parameterized queries
- **CORS** configuration

## 📝 Error Handling

All API responses follow a consistent format:

**Success Response:**
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2024-11-09T10:00:00Z"
}
```

**Error Response:**
```json
{
  "success": false,
  "message": "Error description",
  "error": {
    "code": "ERROR_CODE",
    "details": "Detailed error information"
  },
  "timestamp": "2024-11-09T10:00:00Z"
}
```



## 🚀 Deployment

### Environment Variables
```bash
# Server Configuration
PORT=3000
NODE_ENV=production

# Database Configuration  
DB_HOST=localhost
DB_USER=your_db_user
DB_PASSWORD=your_db_password
DB_NAME=taskmanager
DB_PORT=3306

# JWT Configuration
JWT_SECRET=your-super-secret-jwt-key-min-256-bits
JWT_EXPIRES_IN=24h

# Email Configuration (optional)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USER=your-email@gmail.com
SMTP_PASS=your-email-password
```

### Production Checklist
- [ ] Update JWT_SECRET to a strong random key
- [ ] Configure proper CORS origins
- [ ] Set up SSL/HTTPS
- [ ] Configure proper logging
- [ ] Set up database backups
- [ ] Configure monitoring and health checks
- [ ] Update rate limiting for production load

## 📞 API Testing

### Using cURL

**Register a user:**
```bash
curl -X POST http://localhost:3000/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"your_username","email":"your_email@domain.com","password":"YourPassword123","role":"employee"}'
```

**Login:**
```bash
curl -X POST http://localhost:3000/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"your_username","password":"YourPassword123"}'
```

**Get tasks:**
```bash
curl -X GET http://localhost:3000/api/v1/tasks \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### Using Postman
1. Import the API endpoints
2. Set up environment variables for `baseUrl` and `token`
3. Use the authentication endpoints to get a token
4. Add the token to the Authorization header for protected routes

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the ISC License.

## 📧 Support

For support, email support@taskmanager.com or create an issue in the repository.