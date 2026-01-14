const db = require('../config/database');
const { v4: uuidv4 } = require('uuid');

class Task {
  constructor(taskData) {
    this.id = taskData.id;
    this.title = taskData.title;
    this.description = taskData.description;
    this.assigned_by = taskData.assigned_by;
    this.assigned_to = taskData.assigned_to;
    this.status = taskData.status;
    this.priority = taskData.priority;
    this.assigned_date = taskData.assigned_date;
    this.due_date = taskData.due_date;
    this.created_at = taskData.created_at;
    this.updated_at = taskData.updated_at;
  }

  // Create a new task
  static async create(taskData, assignedBy) {
    const { title, description, assignedTo, priority = 'medium', dueDate } = taskData;
    
    const id = uuidv4();
    
    const [result] = await db.execute(
      `INSERT INTO tasks (id, title, description, assigned_by, assigned_to, priority, due_date) 
       VALUES (?, ?, ?, ?, ?, ?, ?)`,
      [id, title, description, assignedBy, assignedTo, priority, dueDate]
    );

    return await Task.findByIdWithUsers(id);
  }

  // Find task by ID
  static async findById(id) {
    const [rows] = await db.execute(
      'SELECT * FROM tasks WHERE id = ?',
      [id]
    );
    
    return rows.length > 0 ? new Task(rows[0]) : null;
  }

  // Find task by ID with user details
  static async findByIdWithUsers(id) {
    const [rows] = await db.execute(
      `SELECT 
        t.*,
        u1.id as assigned_by_id, u1.username as assigned_by_username, u1.email as assigned_by_email,
        u2.id as assigned_to_id, u2.username as assigned_to_username, u2.email as assigned_to_email
       FROM tasks t
       JOIN users u1 ON t.assigned_by = u1.id
       JOIN users u2 ON t.assigned_to = u2.id
       WHERE t.id = ?`,
      [id]
    );
    
    if (rows.length === 0) return null;
    
    return Task.formatTaskWithUsers(rows[0]);
  }

  // Get all tasks with filters and pagination
  static async findAll(filters = {}, pagination = {}) {
    const { status, assignedTo, assignedBy, priority } = filters;
    const { page = 1, limit = 10 } = pagination;
    
    let whereClause = '';
    let params = [];
    
    // Build WHERE clause
    const conditions = [];
    
    if (status) {
      conditions.push('t.status = ?');
      params.push(status);
    }
    
    if (assignedTo) {
      conditions.push('t.assigned_to = ?');
      params.push(assignedTo);
    }
    
    if (assignedBy) {
      conditions.push('t.assigned_by = ?');
      params.push(assignedBy);
    }
    
    if (priority) {
      conditions.push('t.priority = ?');
      params.push(priority);
    }
    
    if (conditions.length > 0) {
      whereClause = 'WHERE ' + conditions.join(' AND ');
    }
    
    // Get total count
    const [countRows] = await db.execute(
      `SELECT COUNT(*) as total FROM tasks t ${whereClause}`,
      params
    );
    
    const total = countRows[0].total;
    const totalPages = Math.ceil(total / limit);
    const offset = (page - 1) * limit;
    
    // Get tasks with user details
    const query = `SELECT 
        t.*,
        u1.id as assigned_by_id, u1.username as assigned_by_username, u1.email as assigned_by_email,
        u2.id as assigned_to_id, u2.username as assigned_to_username, u2.email as assigned_to_email
       FROM tasks t
       JOIN users u1 ON t.assigned_by = u1.id
       JOIN users u2 ON t.assigned_to = u2.id
       ${whereClause}
       ORDER BY t.created_at DESC
       LIMIT ${limit} OFFSET ${offset}`;
    
    const [rows] = await db.execute(query, params);
    
    const tasks = rows.map(row => Task.formatTaskWithUsers(row));
    
    return {
      tasks,
      pagination: {
        page,
        limit,
        total,
        totalPages
      }
    };
  }

  // Get tasks by status
  static async findByStatus(status) {
    const [rows] = await db.execute(
      `SELECT 
        t.*,
        u1.id as assigned_by_id, u1.username as assigned_by_username, u1.email as assigned_by_email,
        u2.id as assigned_to_id, u2.username as assigned_to_username, u2.email as assigned_to_email
       FROM tasks t
       JOIN users u1 ON t.assigned_by = u1.id
       JOIN users u2 ON t.assigned_to = u2.id
       WHERE t.status = ?
       ORDER BY t.created_at DESC`,
      [status]
    );
    
    return {
      tasks: rows.map(row => Task.formatTaskWithUsers(row)),
      count: rows.length
    };
  }

  // Get user's assigned tasks
  static async findByAssignedUser(userId, filters = {}, pagination = {}) {
    const { status } = filters;
    const { page = 1, limit = 10 } = pagination;
    
    console.log('findByAssignedUser params:', { userId, status, page, limit, pagination });
    
    let whereClause = 'WHERE t.assigned_to = ?';
    let params = [userId];
    
    if (status) {
      whereClause += ' AND t.status = ?';
      params.push(status);
    }
    
    console.log('SQL params before execute:', params, 'limit:', limit, 'offset:', (page - 1) * limit);
    
    // Get total count
    const [countRows] = await db.execute(
      `SELECT COUNT(*) as total FROM tasks t ${whereClause}`,
      params
    );
    
    const total = countRows[0].total;
    const totalPages = Math.ceil(total / limit);
    const offset = (page - 1) * limit;
    
    // Get tasks
    const query = `SELECT 
        t.*,
        u1.id as assigned_by_id, u1.username as assigned_by_username, u1.email as assigned_by_email,
        u2.id as assigned_to_id, u2.username as assigned_to_username, u2.email as assigned_to_email
       FROM tasks t
       JOIN users u1 ON t.assigned_by = u1.id
       JOIN users u2 ON t.assigned_to = u2.id
       ${whereClause}
       ORDER BY t.created_at DESC
       LIMIT ${parseInt(limit)} OFFSET ${parseInt(offset)}`;
    
    const [rows] = await db.execute(query, params);
    
    return {
      tasks: rows.map(row => Task.formatTaskWithUsers(row)),
      pagination: {
        page,
        limit,
        total,
        totalPages
      }
    };
  }

  // Update task
  async update(updateData) {
    const { title, description, assignedTo, priority, dueDate } = updateData;
    
    const fields = [];
    const params = [];
    
    if (title !== undefined) {
      fields.push('title = ?');
      params.push(title);
    }
    
    if (description !== undefined) {
      fields.push('description = ?');
      params.push(description);
    }
    
    if (assignedTo !== undefined) {
      fields.push('assigned_to = ?');
      params.push(assignedTo);
    }
    
    if (priority !== undefined) {
      fields.push('priority = ?');
      params.push(priority);
    }
    
    if (dueDate !== undefined) {
      fields.push('due_date = ?');
      params.push(dueDate);
    }
    
    if (fields.length === 0) {
      throw new Error('No fields to update');
    }
    
    fields.push('updated_at = CURRENT_TIMESTAMP');
    params.push(this.id);
    
    await db.execute(
      `UPDATE tasks SET ${fields.join(', ')} WHERE id = ?`,
      params
    );

    return await Task.findByIdWithUsers(this.id);
  }

  // Update task status with history tracking
  async updateStatus(newStatus, userId) {
    const oldStatus = this.status;
    
    const connection = await db.getConnection();
    await connection.beginTransaction();
    
    try {
      await connection.execute(
        'UPDATE tasks SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?',
        [newStatus, this.id]
      );
      
      const historyId = uuidv4();
      await connection.execute(
        `INSERT INTO task_history (id, task_id, user_id, old_status, new_status) 
         VALUES (?, ?, ?, ?, ?)`,
        [historyId, this.id, userId, oldStatus, newStatus]
      );
      
      await connection.commit();
      connection.release();
      
      return await Task.findByIdWithUsers(this.id);
    } catch (error) {
      await connection.rollback();
      connection.release();
      throw error;
    }
  }

  // Delete task
  async delete() {
    await db.execute('DELETE FROM tasks WHERE id = ?', [this.id]);
  }

  static async getStats() {
    const [totalRows] = await db.execute('SELECT COUNT(*) as total FROM tasks');
    
    const [statusRows] = await db.execute(`
      SELECT status, COUNT(*) as count 
      FROM tasks 
      GROUP BY status
    `);
    
    const [priorityRows] = await db.execute(`
      SELECT priority, COUNT(*) as count 
      FROM tasks 
      GROUP BY priority
    `);
    
    const [overdueRows] = await db.execute(`
      SELECT COUNT(*) as count 
      FROM tasks 
      WHERE due_date < NOW() AND status != 'completed'
    `);
    
    const stats = {
      total: totalRows[0].total,
      overdue: overdueRows[0].count,
      byPriority: {},
      todo: 0,
      inprogress: 0,
      qa: 0,
      completed: 0
    };
    
    statusRows.forEach(row => {
      stats[row.status] = row.count;
    });
    
    priorityRows.forEach(row => {
      stats.byPriority[row.priority] = row.count;
    });
    
    return stats;
  }

  // Get task history
  static async getHistory(taskId) {
    const [rows] = await db.execute(
      `SELECT 
        th.*,
        u.username, u.email
       FROM task_history th
       JOIN users u ON th.user_id = u.id
       WHERE th.task_id = ?
       ORDER BY th.changed_at DESC`,
      [taskId]
    );
    
    return rows.map(row => ({
      id: row.id,
      taskId: row.task_id,
      user: {
        id: row.user_id,
        username: row.username,
        email: row.email
      },
      oldStatus: row.old_status,
      newStatus: row.new_status,
      changedAt: row.changed_at
    }));
  }

  // Helper method to format task with user details
  static formatTaskWithUsers(row) {
    return {
      id: row.id,
      title: row.title,
      description: row.description,
      assignedBy: {
        id: row.assigned_by_id,
        username: row.assigned_by_username,
        email: row.assigned_by_email
      },
      assignedTo: {
        id: row.assigned_to_id,
        username: row.assigned_to_username,
        email: row.assigned_to_email
      },
      status: row.status,
      priority: row.priority,
      assignedDate: row.assigned_date,
      dueDate: row.due_date,
      createdAt: row.created_at,
      updatedAt: row.updated_at
    };
  }

  toJSON() {
    return {
      id: this.id,
      title: this.title,
      description: this.description,
      assignedBy: this.assigned_by,
      assignedTo: this.assigned_to,
      status: this.status,
      priority: this.priority,
      assignedDate: this.assigned_date,
      dueDate: this.due_date,
      createdAt: this.created_at,
      updatedAt: this.updated_at
    };
  }
}

module.exports = Task;