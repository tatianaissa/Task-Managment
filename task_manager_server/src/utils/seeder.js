const User = require('../models/userModel');
const Task = require('../models/taskModel');

const sampleUsers = [];

const seedUsers = async () => {
  try {
    console.log('Seeding users...');
    
    const createdUsers = [];
    
    for (const userData of sampleUsers) {
      const existingUser = await User.findByUsername(userData.username);
      if (!existingUser) {
        const user = await User.create(userData);
        createdUsers.push(user);
        console.log(`Created user: ${user.username} (${user.role})`);
      } else {
        createdUsers.push(existingUser);
        console.log(`ℹUser already exists: ${userData.username}`);
      }
    }
    
    console.log(`Users seeding completed. ${createdUsers.length} users available.`);
    return createdUsers;
  } catch (error) {
    console.error(' Error seeding users:', error.message);
    throw error;
  }
};

const seedTasks = async (users) => {
  try {
    console.log(' Seeding tasks...');
    
    const boss = users.find(u => u.role === 'boss');
    const employees = users.filter(u => u.role === 'employee');
    
    if (!boss || employees.length === 0) {
      console.log('⚠️  Skipping task seeding - need at least 1 boss and 1 employee');
      return [];
    }
    
    const sampleTasks = [];
    
    const createdTasks = [];
    
    for (const taskData of sampleTasks) {
      try {
        const task = await Task.create({
          title: taskData.title,
          description: taskData.description,
          assignedTo: taskData.assignedTo,
          priority: taskData.priority,
          dueDate: taskData.dueDate
        }, taskData.assignedBy);
        
        if (taskData.status !== 'todo') {
          const taskInstance = await Task.findById(task.id);
          if (taskInstance && taskInstance.updateStatus) {
            await taskInstance.updateStatus(taskData.status, taskData.assignedBy);
          }
        }
        
        createdTasks.push(task);
        console.log(`Created task: ${task.title} (${taskData.status})`);
      } catch (error) {
        console.error(`Error creating task "${taskData.title}":`, error.message);
      }
    }
    
    console.log(`Tasks seeding completed. ${createdTasks.length} tasks created.`);
    return createdTasks;
  } catch (error) {
    console.error('Error seeding tasks:', error.message);
    throw error;
  }
};

const seedDatabase = async () => {
  try {
    console.log('🚀 Starting database seeding...');
    
    const users = await seedUsers();
    
    const tasks = await seedTasks(users);
    
    console.log('Database seeding completed successfully!');
    console.log(`Summary: ${users.length} users, ${tasks.length} tasks`);
    
    return { users, tasks };
  } catch (error) {
    console.error('Database seeding failed:', error.message);
    throw error;
  }
};

const clearDatabase = async () => {
  try {
    console.log('🧹 Clearing database...');
    
    const db = require('../config/database');
    
    await db.execute('SET FOREIGN_KEY_CHECKS = 0');
    await db.execute('DELETE FROM task_history');
    await db.execute('DELETE FROM tasks');
    await db.execute('DELETE FROM users');
    await db.execute('SET FOREIGN_KEY_CHECKS = 1');
    
    console.log('Database cleared successfully');
  } catch (error) {
    console.error('Error clearing database:', error.message);
    throw error;
  }
};

module.exports = {
  seedDatabase,
  seedUsers,
  seedTasks,
  clearDatabase
};