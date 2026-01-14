const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const { errorHandler, notFound } = require('./middleware/errorHandler');

const app = express();

app.use(helmet({
  contentSecurityPolicy: {
    directives: {
      defaultSrc: ["'self'"],
      styleSrc: ["'self'", "'unsafe-inline'"],
      scriptSrc: ["'self'"],
      imgSrc: ["'self'", "data:", "https:"]
    }
  }
}));

app.use(cors({
  origin: process.env.NODE_ENV === 'production' 
    ? ['https://yourdomain.com'] 
    : ['http://localhost:3000', 'http://localhost:3001', 'http://127.0.0.1:3000'],
  credentials: true,
  methods: ['GET', 'POST', 'PUT', 'PATCH', 'DELETE', 'OPTIONS'],
  allowedHeaders: ['Content-Type', 'Authorization', 'X-Requested-With']
}));

app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true, limit: '10mb' }));

app.use((req, res, next) => {
  console.log(`${req.method} ${req.originalUrl} - ${new Date().toISOString()}`);
  next();
});

app.get('/', (req, res) => {
  res.status(200).json({
    success: true,
    message: 'Welcome to Task Manager API',
    version: '1.0.0',
    documentation: {
      baseUrl: '/api/v1',
      endpoints: {
        auth: {
          register: 'POST /api/v1/auth/register',
          login: 'POST /api/v1/auth/login',
          me: 'GET /api/v1/auth/me'
        },
        users: {
          getAll: 'GET /api/v1/users',
          getById: 'GET /api/v1/users/:id',
          search: 'GET /api/v1/users/search?q=term'
        },
        tasks: {
          getAll: 'GET /api/v1/tasks',
          getById: 'GET /api/v1/tasks/:id',
          getByStatus: 'GET /api/v1/tasks/status/:status',
          getMyTasks: 'GET /api/v1/tasks/my-tasks',
          getStats: 'GET /api/v1/tasks/stats',
          create: 'POST /api/v1/tasks',
          update: 'PUT /api/v1/tasks/:id',
          updateStatus: 'PATCH /api/v1/tasks/:id/status',
          delete: 'DELETE /api/v1/tasks/:id'
        }
      }
    },
    timestamp: new Date().toISOString()
  });
});

app.get('/health', (req, res) => {
  res.status(200).json({ 
    status: 'OK',
    service: 'Task Manager API',
    version: '1.0.0',
    environment: process.env.NODE_ENV || 'development',
    timestamp: new Date().toISOString(),
    uptime: process.uptime()
  });
});

const API_PREFIX = '/api/v1';

const authRoutes = require('./routes/authRoutes');
const userRoutes = require('./routes/userRoutes');
const taskRoutes = require('./routes/taskRoutes');

app.use(`${API_PREFIX}/auth`, authRoutes);
app.use(`${API_PREFIX}/users`, userRoutes);
app.use(`${API_PREFIX}/tasks`, taskRoutes);

app.use(notFound);

app.use(errorHandler);

module.exports = app;