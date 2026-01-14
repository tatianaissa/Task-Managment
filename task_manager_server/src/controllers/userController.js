const User = require('../models/userModel');

class UserController {
  static async getAllUsers(req, res, next) {
    try {
      const users = await User.findAll();

      res.status(200).json({
        success: true,
        data: {
          users: users.map(user => user.toPublic())
        },
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }

  static async getUserById(req, res, next) {
    try {
      const { id } = req.params;
      
      const user = await User.findById(id);
      
      if (!user) {
        return res.status(404).json({
          success: false,
          message: 'User not found',
          error: {
            code: 'USER_NOT_FOUND',
            details: `User with ID ${id} does not exist`
          },
          timestamp: new Date().toISOString()
        });
      }

      res.status(200).json({
        success: true,
        data: {
          user: user.toPublic()
        },
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }

  static async updateUser(req, res, next) {
    try {
      const { id } = req.params;
      const updateData = req.body;

      const user = await User.findById(id);
      if (!user) {
        return res.status(404).json({
          success: false,
          message: 'User not found',
          error: {
            code: 'USER_NOT_FOUND',
            details: `User with ID ${id} does not exist`
          },
          timestamp: new Date().toISOString()
        });
      }

      if (updateData.username && updateData.username !== user.username) {
        const usernameExists = await User.usernameExists(updateData.username, id);
        if (usernameExists) {
          return res.status(409).json({
            success: false,
            message: 'Username already exists',
            error: {
              code: 'DUPLICATE_USERNAME',
              details: 'This username is already taken'
            },
            timestamp: new Date().toISOString()
          });
        }
      }

      if (updateData.email && updateData.email !== user.email) {
        const emailExists = await User.emailExists(updateData.email, id);
        if (emailExists) {
          return res.status(409).json({
            success: false,
            message: 'Email already exists',
            error: {
              code: 'DUPLICATE_EMAIL',
              details: 'This email is already taken'
            },
            timestamp: new Date().toISOString()
          });
        }
      }

      const updatedUser = await user.update(updateData);

      res.status(200).json({
        success: true,
        message: 'User updated successfully',
        data: {
          user: updatedUser.toPublic()
        },
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }

  static async deleteUser(req, res, next) {
    try {
      const { id } = req.params;

      const user = await User.findById(id);
      if (!user) {
        return res.status(404).json({
          success: false,
          message: 'User not found',
          error: {
            code: 'USER_NOT_FOUND',
            details: `User with ID ${id} does not exist`
          },
          timestamp: new Date().toISOString()
        });
      }

      if (user.id === req.user.id) {
        return res.status(400).json({
          success: false,
          message: 'Cannot delete your own account',
          error: {
            code: 'SELF_DELETE_FORBIDDEN',
            details: 'Users cannot delete their own accounts'
          },
          timestamp: new Date().toISOString()
        });
      }

      await user.delete();

      res.status(200).json({
        success: true,
        message: 'User deleted successfully',
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }

  static async getUsersByRole(req, res, next) {
    try {
      const { role } = req.params;

      if (!['employee', 'boss'].includes(role)) {
        return res.status(400).json({
          success: false,
          message: 'Invalid role',
          error: {
            code: 'INVALID_ROLE',
            details: 'Role must be either employee or boss'
          },
          timestamp: new Date().toISOString()
        });
      }

      const allUsers = await User.findAll();
      const filteredUsers = allUsers.filter(user => user.role === role);

      res.status(200).json({
        success: true,
        data: {
          users: filteredUsers.map(user => user.toPublic()),
          count: filteredUsers.length
        },
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }

  static async getUserStats(req, res, next) {
    try {
      const stats = await User.getStats();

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
  }

  static async searchUsers(req, res, next) {
    try {
      const { q } = req.query; 

      if (!q || q.trim().length < 2) {
        return res.status(400).json({
          success: false,
          message: 'Search query must be at least 2 characters long',
          error: {
            code: 'INVALID_SEARCH_QUERY',
            details: 'Please provide a search term with at least 2 characters'
          },
          timestamp: new Date().toISOString()
        });
      }

      const allUsers = await User.findAll();
      const searchTerm = q.toLowerCase().trim();
      
      const filteredUsers = allUsers.filter(user => 
        user.username.toLowerCase().includes(searchTerm) ||
        user.email.toLowerCase().includes(searchTerm)
      );

      res.status(200).json({
        success: true,
        data: {
          users: filteredUsers.map(user => user.toPublic()),
          count: filteredUsers.length,
          searchTerm: q
        },
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }

  static async updateProfile(req, res, next) {
    try {
      const userId = req.user.id;
      const updateData = req.body;

      delete updateData.password;
      delete updateData.password_hash;
      delete updateData.role; 

      const user = await User.findById(userId);
      if (!user) {
        return res.status(404).json({
          success: false,
          message: 'User not found',
          timestamp: new Date().toISOString()
        });
      }

      if (updateData.username && updateData.username !== user.username) {
        const usernameExists = await User.usernameExists(updateData.username, userId);
        if (usernameExists) {
          return res.status(409).json({
            success: false,
            message: 'Username already exists',
            timestamp: new Date().toISOString()
          });
        }
      }

      if (updateData.email && updateData.email !== user.email) {
        const emailExists = await User.emailExists(updateData.email, userId);
        if (emailExists) {
          return res.status(409).json({
            success: false,
            message: 'Email already exists',
            timestamp: new Date().toISOString()
          });
        }
      }

      const updatedUser = await user.update(updateData);

      res.status(200).json({
        success: true,
        message: 'Profile updated successfully',
        data: {
          user: updatedUser.toPublic()
        },
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }

  static async updateProfile(req, res, next) {
    try {
      const userId = req.user.id;
      const { username, email, profileImage } = req.body;

      if (username) {
        const existingUser = await User.findByUsername(username);
        if (existingUser && existingUser.id !== userId) {
          return res.status(409).json({
            success: false,
            message: 'Username already taken',
            error: {
              code: 'USERNAME_EXISTS',
              details: 'This username is already in use by another user'
            },
            timestamp: new Date().toISOString()
          });
        }
      }

      if (email) {
        const existingUser = await User.findByEmail(email);
        if (existingUser && existingUser.id !== userId) {
          return res.status(409).json({
            success: false,
            message: 'Email already taken',
            error: {
              code: 'EMAIL_EXISTS',
              details: 'This email is already in use by another user'
            },
            timestamp: new Date().toISOString()
          });
        }
      }

      const updatedUser = await User.updateProfile(userId, {
        username,
        email,
        profile_image: profileImage
      });

      res.status(200).json({
        success: true,
        message: 'Profile updated successfully',
        data: {
          user: updatedUser.toPublic()
        },
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }

  static async changePassword(req, res, next) {
    try {
      const userId = req.user.id;
      const { currentPassword, newPassword } = req.body;

      if (!currentPassword || !newPassword) {
        return res.status(400).json({
          success: false,
          message: 'Current password and new password are required',
          error: {
            code: 'MISSING_FIELDS',
            details: 'Both currentPassword and newPassword must be provided'
          },
          timestamp: new Date().toISOString()
        });
      }

      if (newPassword.length < 8) {
        return res.status(400).json({
          success: false,
          message: 'New password must be at least 8 characters long',
          error: {
            code: 'PASSWORD_TOO_SHORT',
            details: 'Password must contain at least 8 characters'
          },
          timestamp: new Date().toISOString()
        });
      }

      await User.changePassword(userId, currentPassword, newPassword);

      res.status(200).json({
        success: true,
        message: 'Password changed successfully',
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      if (error.message === 'Current password is incorrect') {
        return res.status(401).json({
          success: false,
          message: 'Current password is incorrect',
          error: {
            code: 'INCORRECT_PASSWORD',
            details: 'The current password you entered is incorrect'
          },
          timestamp: new Date().toISOString()
        });
      }
      next(error);
    }
  }

  static async getProfile(req, res, next) {
    try {
      const userId = req.user.id;
      const user = await User.findById(userId);

      if (!user) {
        return res.status(404).json({
          success: false,
          message: 'User not found',
          error: {
            code: 'USER_NOT_FOUND',
            details: 'User profile not found'
          },
          timestamp: new Date().toISOString()
        });
      }

      const stats = await User.getUserStats(userId);

      res.status(200).json({
        success: true,
        data: {
          user: user.toPublic(),
          stats: {
            totalTasks: parseInt(stats.total_tasks),
            assigned: parseInt(stats.assigned),
            inProgress: parseInt(stats.inprogress),
            qa: parseInt(stats.qa),
            completed: parseInt(stats.completed)
          }
        },
        timestamp: new Date().toISOString()
      });
    } catch (error) {
      next(error);
    }
  }
}

module.exports = UserController;