const express = require('express');
const router = express.Router();
const taskController = require('../controllers/taskController');
const { authenticateToken } = require('../middleware/auth');
const { validate } = require('../middleware/validation');
const { 
  taskCreationSchema, 
  taskUpdateSchema, 
  taskStatusUpdateSchema,
  taskFiltersSchema
} = require('../middleware/validation');

router.use(authenticateToken);

router.get('/', validate(taskFiltersSchema, 'query'), taskController.getAllTasks);

router.get('/stats', taskController.getTaskStats);

router.get('/my-tasks', validate(taskFiltersSchema, 'query'), taskController.getMyTasks);

router.get('/assigned-by-me', validate(taskFiltersSchema, 'query'), taskController.getTasksAssignedByMe);

router.get('/status/:status', taskController.getTasksByStatus);

router.post('/', validate(taskCreationSchema), taskController.createTask);

router.get('/:id', taskController.getTaskById);

router.put('/:id', validate(taskUpdateSchema), taskController.updateTask);

router.patch('/:id/status', validate(taskStatusUpdateSchema), taskController.updateTaskStatus);

router.get('/:id/history', taskController.getTaskHistory);

router.delete('/:id', taskController.deleteTask);

module.exports = router;