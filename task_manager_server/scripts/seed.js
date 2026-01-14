#!/usr/bin/env node

const { seedDatabase, clearDatabase } = require('../src/utils/seeder');

const args = process.argv.slice(2);
const command = args[0];

const showHelp = () => {
  console.log(`
📋 Task Manager Database Seeder

Usage: node scripts/seed.js [command]

Commands:
  seed    - Seed database with sample data
  clear   - Clear all data from database  
  reset   - Clear database and then seed with sample data
  help    - Show this help message

Examples:
  node scripts/seed.js seed
  node scripts/seed.js reset
  npm run seed
  npm run db:reset
  `);
};

const main = async () => {
  try {
    switch (command) {
      case 'seed':
        await seedDatabase();
        break;
        
      case 'clear':
        await clearDatabase();
        break;
        
      case 'reset':
        await clearDatabase();
        await seedDatabase();
        break;
        
      case 'help':
      case '--help':
      case '-h':
        showHelp();
        break;
        
      default:
        console.log('❌ Unknown command:', command || '(none)');
        showHelp();
        process.exit(1);
    }
    
    console.log('✅ Operation completed successfully');
    process.exit(0);
  } catch (error) {
    console.error('💥 Operation failed:', error.message);
    process.exit(1);
  }
};

main();