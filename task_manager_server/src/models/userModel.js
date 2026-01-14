const db = require('../config/database');
const bcrypt = require('bcryptjs');
const { v4: uuidv4 } = require('uuid');

class User {
  constructor(userData) {
    this.id = userData.id;
    this.username = userData.username;
    this.email = userData.email;
    this.password_hash = userData.password_hash;
    this.role = userData.role;
    this.created_at = userData.created_at;
    this.updated_at = userData.updated_at;
  }

  // Create a new user
  static async create(userData) {
    const { username, email, password, role = 'employee' } = userData;
    
    const saltRounds = 12;
    const password_hash = await bcrypt.hash(password, saltRounds);
    
    const id = uuidv4();
    
    const [result] = await db.execute(
      `INSERT INTO users (id, username, email, password_hash, role) 
       VALUES (?, ?, ?, ?, ?)`,
      [id, username, email, password_hash, role]
    );

    return await User.findById(id);
  }

  // Find user by ID
  static async findById(id) {
    const [rows] = await db.execute(
      'SELECT id, username, email, role, created_at, updated_at FROM users WHERE id = ?',
      [id]
    );
    
    return rows.length > 0 ? new User(rows[0]) : null;
  }

  // Find user by username
  static async findByUsername(username) {
    const [rows] = await db.execute(
      'SELECT * FROM users WHERE username = ?',
      [username]
    );
    
    return rows.length > 0 ? new User(rows[0]) : null;
  }

  // Find user by email
  static async findByEmail(email) {
    const [rows] = await db.execute(
      'SELECT * FROM users WHERE email = ?',
      [email]
    );
    
    return rows.length > 0 ? new User(rows[0]) : null;
  }

  // Get all users (without passwords)
  static async findAll() {
    const [rows] = await db.execute(
      'SELECT id, username, email, role, created_at, updated_at FROM users ORDER BY created_at DESC'
    );
    
    return rows.map(row => new User(row));
  }

  async verifyPassword(password) {
    return await bcrypt.compare(password, this.password_hash);
  }

  async update(updateData) {
    const { username, email, role } = updateData;
    
    await db.execute(
      `UPDATE users SET username = ?, email = ?, role = ?, updated_at = CURRENT_TIMESTAMP 
       WHERE id = ?`,
      [username, email, role, this.id]
    );

    return await User.findById(this.id);
  }

  async delete() {
    await db.execute('DELETE FROM users WHERE id = ?', [this.id]);
  }

  // Check if username exists
  static async usernameExists(username, excludeId = null) {
    let query = 'SELECT COUNT(*) as count FROM users WHERE username = ?';
    let params = [username];
    
    if (excludeId) {
      query += ' AND id != ?';
      params.push(excludeId);
    }
    
    const [rows] = await db.execute(query, params);
    return rows[0].count > 0;
  }

  // Check if email exists
  static async emailExists(email, excludeId = null) {
    let query = 'SELECT COUNT(*) as count FROM users WHERE email = ?';
    let params = [email];
    
    if (excludeId) {
      query += ' AND id != ?';
      params.push(excludeId);
    }
    
    const [rows] = await db.execute(query, params);
    return rows[0].count > 0;
  }

  // Get user stats
  static async getStats() {
    const [totalRows] = await db.execute('SELECT COUNT(*) as total FROM users');
    const [roleRows] = await db.execute(`
      SELECT role, COUNT(*) as count 
      FROM users 
      GROUP BY role
    `);
    
    const stats = {
      total: totalRows[0].total,
      byRole: {}
    };
    
    roleRows.forEach(row => {
      stats.byRole[row.role] = row.count;
    });
    
    return stats;
  }

  // Update user profile
  static async updateProfile(userId, updates) {
    const { username, email, profile_image } = updates;
    const fieldsToUpdate = [];
    const values = [];

    if (username) {
      fieldsToUpdate.push('username = ?');
      values.push(username);
    }
    if (email) {
      fieldsToUpdate.push('email = ?');
      values.push(email);
    }
    if (profile_image !== undefined) {
      fieldsToUpdate.push('profile_image = ?');
      values.push(profile_image);
    }

    if (fieldsToUpdate.length === 0) {
      throw new Error('No fields to update');
    }

    fieldsToUpdate.push('updated_at = CURRENT_TIMESTAMP');
    values.push(userId);

    await db.execute(
      `UPDATE users SET ${fieldsToUpdate.join(', ')} WHERE id = ?`,
      values
    );

    return await User.findById(userId);
  }

  // Change user password
  static async changePassword(userId, oldPassword, newPassword) {
    const [rows] = await db.execute(
      'SELECT password_hash FROM users WHERE id = ?',
      [userId]
    );

    if (rows.length === 0) {
      throw new Error('User not found');
    }

    const isMatch = await bcrypt.compare(oldPassword, rows[0].password_hash);
    if (!isMatch) {
      throw new Error('Current password is incorrect');
    }

    const saltRounds = 12;
    const newPasswordHash = await bcrypt.hash(newPassword, saltRounds);

    await db.execute(
      'UPDATE users SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?',
      [newPasswordHash, userId]
    );

    return true;
  }

  // Get user statistics
  static async getUserStats(userId) {
    const [taskStats] = await db.execute(
      `SELECT 
        COUNT(*) as total_tasks,
        SUM(CASE WHEN status = 'assigned' THEN 1 ELSE 0 END) as assigned,
        SUM(CASE WHEN status = 'inprogress' THEN 1 ELSE 0 END) as inprogress,
        SUM(CASE WHEN status = 'qa' THEN 1 ELSE 0 END) as qa,
        SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed
       FROM tasks 
       WHERE assigned_to = ?`,
      [userId]
    );

    return taskStats[0];
  }

  toJSON() {
    const { password_hash, ...userWithoutPassword } = this;
    return {
      ...userWithoutPassword,
      createdAt: this.created_at,
      updatedAt: this.updated_at
    };
  }

  toPublic() {
    return {
      id: this.id,
      username: this.username,
      email: this.email,
      role: this.role,
      profileImage: this.profile_image,
      createdAt: this.created_at,
      updatedAt: this.updated_at
    };
  }
}

module.exports = User;