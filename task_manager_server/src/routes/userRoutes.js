const express = require('express');
const router = express.Router();
const UserController = require('../controllers/userController');
const { authenticateToken } = require('../middleware/auth');

router.use(authenticateToken);

router.get('/profile', UserController.getProfile);

router.put('/profile', UserController.updateProfile);

router.post('/change-password', UserController.changePassword);

router.get('/', UserController.getAllUsers);

router.get('/stats', UserController.getUserStats);

router.get('/search', UserController.searchUsers);

router.get('/role/:role', UserController.getUsersByRole);

router.get('/:id', UserController.getUserById);

router.put('/:id', UserController.updateUser);

router.delete('/:id', UserController.deleteUser);

module.exports = router;