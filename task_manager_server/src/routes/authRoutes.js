const express = require('express');
const router = express.Router();
const AuthController = require('../controllers/authController');
const { validate } = require('../middleware/validation');
const { userRegistrationSchema, userLoginSchema } = require('../middleware/validation');

router.post('/register', validate(userRegistrationSchema), AuthController.register);

router.post('/login', validate(userLoginSchema), AuthController.login);

router.get('/me', require('../middleware/auth').authenticateToken, AuthController.getMe);

router.post('/refresh', AuthController.refreshToken);

router.post('/logout', require('../middleware/auth').authenticateToken, AuthController.logout);

router.post('/change-password', require('../middleware/auth').authenticateToken, AuthController.changePassword);

module.exports = router;