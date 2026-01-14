const Joi = require('joi');

const userRegistrationSchema = Joi.object({
  username: Joi.string()
    .alphanum()
    .min(3)
    .max(50)
    .required()
    .messages({
      'string.alphanum': 'Username must contain only alphanumeric characters',
      'string.min': 'Username must be at least 3 characters long',
      'string.max': 'Username must not exceed 50 characters',
      'any.required': 'Username is required'
    }),
  
  email: Joi.string()
    .email()
    .max(100)
    .required()
    .messages({
      'string.email': 'Email must be a valid email address',
      'string.max': 'Email must not exceed 100 characters',
      'any.required': 'Email is required'
    }),
  
  password: Joi.string()
    .min(8)
    .pattern(new RegExp('^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])'))
    .required()
    .messages({
      'string.min': 'Password must be at least 8 characters long',
      'string.pattern.base': 'Password must contain at least one uppercase letter, one lowercase letter, and one number',
      'any.required': 'Password is required'
    }),
  
  role: Joi.string()
    .valid('employee', 'boss')
    .default('employee')
    .messages({
      'any.only': 'Role must be either employee or boss'
    })
});

const userLoginSchema = Joi.object({
  username: Joi.string()
    .required()
    .messages({
      'any.required': 'Username is required'
    }),
  
  password: Joi.string()
    .required()
    .messages({
      'any.required': 'Password is required'
    })
});

const taskCreationSchema = Joi.object({
  title: Joi.string()
    .min(1)
    .max(255)
    .required()
    .messages({
      'string.min': 'Title cannot be empty',
      'string.max': 'Title must not exceed 255 characters',
      'any.required': 'Title is required'
    }),
  
  description: Joi.string()
    .max(1000)
    .allow('')
    .optional()
    .messages({
      'string.max': 'Description must not exceed 1000 characters'
    }),
  
  assignedTo: Joi.string()
    .uuid()
    .required()
    .messages({
      'string.uuid': 'Assigned to must be a valid user ID',
      'any.required': 'Assigned to user is required'
    }),
  
  priority: Joi.string()
    .valid('low', 'medium', 'high')
    .default('medium')
    .messages({
      'any.only': 'Priority must be low, medium, or high'
    }),
  
  dueDate: Joi.date()
    .iso()
    .min('now')
    .required()
    .messages({
      'date.iso': 'Due date must be a valid ISO date',
      'date.min': 'Due date must be in the future',
      'any.required': 'Due date is required'
    })
});

const taskUpdateSchema = Joi.object({
  title: Joi.string()
    .min(1)
    .max(255)
    .messages({
      'string.min': 'Title cannot be empty',
      'string.max': 'Title must not exceed 255 characters'
    }),
  
  description: Joi.string()
    .max(1000)
    .allow('')
    .messages({
      'string.max': 'Description must not exceed 1000 characters'
    }),
  
  assignedTo: Joi.string()
    .uuid()
    .messages({
      'string.uuid': 'Assigned to must be a valid user ID'
    }),
  
  priority: Joi.string()
    .valid('low', 'medium', 'high')
    .messages({
      'any.only': 'Priority must be low, medium, or high'
    }),
  
  dueDate: Joi.date()
    .iso()
    .min('now')
    .messages({
      'date.iso': 'Due date must be a valid ISO date',
      'date.min': 'Due date must be in the future'
    })
}).min(1);

const taskStatusUpdateSchema = Joi.object({
  status: Joi.string()
    .valid('assigned', 'inprogress', 'qa', 'completed')
    .required()
    .messages({
      'any.only': 'Status must be assigned, inprogress, qa, or completed',
      'any.required': 'Status is required'
    })
});

const paginationSchema = Joi.object({
  page: Joi.number()
    .integer()
    .min(1)
    .default(1)
    .messages({
      'number.base': 'Page must be a number',
      'number.integer': 'Page must be an integer',
      'number.min': 'Page must be at least 1'
    }),
  
  limit: Joi.number()
    .integer()
    .min(1)
    .max(100)
    .default(10)
    .messages({
      'number.base': 'Limit must be a number',
      'number.integer': 'Limit must be an integer',
      'number.min': 'Limit must be at least 1',
      'number.max': 'Limit must not exceed 100'
    })
});

const taskFiltersSchema = paginationSchema.keys({
  status: Joi.string()
    .valid('assigned', 'inprogress', 'qa', 'completed')
    .messages({
      'any.only': 'Status filter must be assigned, inprogress, qa, or completed'
    }),
  
  assignedTo: Joi.string()
    .uuid()
    .messages({
      'string.uuid': 'Assigned to filter must be a valid user ID'
    }),
  
  assignedBy: Joi.string()
    .uuid()
    .messages({
      'string.uuid': 'Assigned by filter must be a valid user ID'
    }),
  
  priority: Joi.string()
    .valid('low', 'medium', 'high')
    .messages({
      'any.only': 'Priority filter must be low, medium, or high'
    })
});

const validate = (schema, property = 'body') => {
  return (req, res, next) => {
    const { error, value } = schema.validate(req[property], { 
      abortEarly: false,
      stripUnknown: true
    });
    
    if (error) {
      return next(error);
    }
    
    req[property] = value;
    next();
  };
};

module.exports = {
  userRegistrationSchema,
  userLoginSchema,
  taskCreationSchema,
  taskUpdateSchema,
  taskStatusUpdateSchema,
  paginationSchema,
  taskFiltersSchema,
  validate
};