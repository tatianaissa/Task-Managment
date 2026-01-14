const Task = require('../models/taskModel');
const User = require('../models/userModel');

exports.getAllTasks = async (req, res, next) => {
  try {
    const filters = {};
    if (req.query.status) filters.status = req.query.status;
    if (req.query.assignedTo) filters.assignedTo = req.query.assignedTo;
    if (req.query.assignedBy) filters.assignedBy = req.query.assignedBy;
    if (req.query.priority) filters.priority = req.query.priority;

    const pagination = {
      page: parseInt(req.query.page) || 1,
      limit: parseInt(req.query.limit) || 10
    };

    const result = await Task.findAll(filters, pagination);

    res.status(200).json({
      success: true,
      data: result,
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.getTaskById = async (req, res, next) => {
  try {
    const { id } = req.params;
    
    const task = await Task.findByIdWithUsers(id);
    
    if (!task) {
      return res.status(404).json({
        success: false,
        message: 'Task not found',
        error: {
          code: 'TASK_NOT_FOUND',
          details: `Task with ID ${id} does not exist`
        },
        timestamp: new Date().toISOString()
      });
    }

    res.status(200).json({
      success: true,
      data: {
        task
      },
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.createTask = async (req, res, next) => {
  try {
    const { title, description, assignedTo, priority, dueDate } = req.body;
    const assignedBy = req.user.id;

    const assignedUser = await User.findById(assignedTo);
    if (!assignedUser) {
      return res.status(400).json({
        success: false,
        message: 'Assigned user not found',
        error: {
          code: 'USER_NOT_FOUND',
          details: `User with ID ${assignedTo} does not exist`
        },
        timestamp: new Date().toISOString()
      });
    }

    const task = await Task.create(
      { title, description, assignedTo, priority, dueDate },
      assignedBy
    );

    res.status(201).json({
      success: true,
      message: 'Task created successfully',
      data: {
        task
      },
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.updateTask = async (req, res, next) => {
  try {
    const { id } = req.params;
    const updateData = req.body;

    const task = await Task.findById(id);
    if (!task) {
      return res.status(404).json({
        success: false,
        message: 'Task not found',
        error: {
          code: 'TASK_NOT_FOUND',
          details: `Task with ID ${id} does not exist`
        },
        timestamp: new Date().toISOString()
      });
    }

    if (task.assigned_by !== req.user.id && task.assigned_to !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: 'Insufficient permissions to update this task',
        error: {
          code: 'INSUFFICIENT_PERMISSIONS',
          details: 'Only task creator or assigned user can update the task'
        },
        timestamp: new Date().toISOString()
      });
    }

    if (updateData.assignedTo) {
      const assignedUser = await User.findById(updateData.assignedTo);
      if (!assignedUser) {
        return res.status(400).json({
          success: false,
          message: 'Assigned user not found',
          error: {
            code: 'USER_NOT_FOUND',
            details: `User with ID ${updateData.assignedTo} does not exist`
          },
          timestamp: new Date().toISOString()
        });
      }
    }

    const updatedTask = await task.update(updateData);

    res.status(200).json({
      success: true,
      message: 'Task updated successfully',
      data: {
        task: updatedTask
      },
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.updateTaskStatus = async (req, res, next) => {
  try {
    const { id } = req.params;
    const { status } = req.body;

    const task = await Task.findById(id);
    if (!task) {
      return res.status(404).json({
        success: false,
        message: 'Task not found',
        error: {
          code: 'TASK_NOT_FOUND',
          details: `Task with ID ${id} does not exist`
        },
        timestamp: new Date().toISOString()
      });
    }

    if (task.assigned_to !== req.user.id && task.assigned_by !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: 'Insufficient permissions to update task status',
        error: {
          code: 'INSUFFICIENT_PERMISSIONS',
          details: 'Only assigned user or task creator can update task status'
        },
        timestamp: new Date().toISOString()
      });
    }

    const updatedTask = await task.updateStatus(status, req.user.id);

    res.status(200).json({
      success: true,
      message: 'Task status updated successfully',
      data: {
        task: updatedTask
      },
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.deleteTask = async (req, res, next) => {
  try {
    const { id } = req.params;

    const task = await Task.findById(id);
    if (!task) {
      return res.status(404).json({
        success: false,
        message: 'Task not found',
        error: {
          code: 'TASK_NOT_FOUND',
          details: `Task with ID ${id} does not exist`
        },
        timestamp: new Date().toISOString()
      });
    }

    if (task.assigned_by !== req.user.id && task.assigned_to !== req.user.id) {
      return res.status(403).json({
        success: false,
        message: 'Insufficient permissions to delete this task',
        error: {
          code: 'INSUFFICIENT_PERMISSIONS',
          details: 'Only task creator or assigned user can delete the task'
        },
        timestamp: new Date().toISOString()
      });
    }

    await task.delete();

    res.status(200).json({
      success: true,
      message: 'Task deleted successfully',
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.getTasksByStatus = async (req, res, next) => {
  try {
    const { status } = req.params;

    const validStatuses = ['todo', 'inprogress', 'qa', 'completed'];
    if (!validStatuses.includes(status)) {
      return res.status(400).json({
        success: false,
        message: 'Invalid status',
        error: {
          code: 'INVALID_STATUS',
          details: `Status must be one of: ${validStatuses.join(', ')}`
        },
        timestamp: new Date().toISOString()
      });
    }

    const result = await Task.findByStatus(status);

    res.status(200).json({
      success: true,
      data: result,
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.getMyTasks = async (req, res, next) => {
  try {
    const userId = req.user.id;
    const filters = {};
    if (req.query.status) filters.status = req.query.status;

    const pagination = {
      page: parseInt(req.query.page) || 1,
      limit: parseInt(req.query.limit) || 10
    };

    const result = await Task.findByAssignedUser(userId, filters, pagination);

    res.status(200).json({
      success: true,
      data: result,
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.getTaskStats = async (req, res, next) => {
  try {
    const stats = await Task.getStats();

    res.status(200).json({
      success: true,
      data: {
        stats
      },
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.getTaskHistory = async (req, res, next) => {
  try {
    const { id } = req.params;

    const task = await Task.findById(id);
    if (!task) {
      return res.status(404).json({
        success: false,
        message: 'Task not found',
        error: {
          code: 'TASK_NOT_FOUND',
          details: `Task with ID ${id} does not exist`
        },
        timestamp: new Date().toISOString()
      });
    }

    const history = await Task.getHistory(id);

    res.status(200).json({
      success: true,
      data: {
        history
      },
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};

exports.getTasksAssignedByMe = async (req, res, next) => {
  try {
    const userId = req.user.id;
    const filters = { assignedBy: userId };
    if (req.query.status) filters.status = req.query.status;
    if (req.query.assignedTo) filters.assignedTo = req.query.assignedTo;
    if (req.query.priority) filters.priority = req.query.priority;

    const pagination = {
      page: parseInt(req.query.page) || 1,
      limit: parseInt(req.query.limit) || 10
    };

    const result = await Task.findAll(filters, pagination);

    res.status(200).json({
      success: true,
      data: result,
      timestamp: new Date().toISOString()
    });
  } catch (error) {
    next(error);
  }
};