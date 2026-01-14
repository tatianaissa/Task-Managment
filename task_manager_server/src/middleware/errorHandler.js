const errorHandler = (err, req, res, next) => {
  console.error('🚨 Error:', err.message);
  console.error('📍 Stack:', err.stack);

  let statusCode = err.statusCode || 500;
  let message = err.message || 'Internal Server Error';
  let code = err.code || 'INTERNAL_ERROR';

  if (err.code === 'ER_DUP_ENTRY') {
    statusCode = 409;
    message = 'Duplicate entry - resource already exists';
    code = 'DUPLICATE_ENTRY';
  }

  if (err.code === 'ER_NO_REFERENCED_ROW_2') {
    statusCode = 400;
    message = 'Referenced resource does not exist';
    code = 'INVALID_REFERENCE';
  }

  if (err.name === 'ValidationError') {
    statusCode = 400;
    code = 'VALIDATION_ERROR';
  }

  if (err.name === 'CastError') {
    statusCode = 400;
    message = 'Invalid data format';
    code = 'INVALID_FORMAT';
  }

  if (err.details && Array.isArray(err.details)) {
    statusCode = 400;
    message = 'Validation error';
    code = 'VALIDATION_ERROR';
    
    return res.status(statusCode).json({
      success: false,
      message,
      errors: err.details.map(detail => ({
        field: detail.path.join('.'),
        message: detail.message
      })),
      error: {
        code,
        details: process.env.NODE_ENV === 'development' ? err.stack : undefined
      },
      timestamp: new Date().toISOString()
    });
  }

  res.status(statusCode).json({
    success: false,
    message,
    error: {
      code,
      details: process.env.NODE_ENV === 'development' ? err.stack : undefined
    },
    timestamp: new Date().toISOString()
  });
};

const notFound = (req, res, next) => {
  const error = new Error(`Not Found - ${req.originalUrl}`);
  error.statusCode = 404;
  error.code = 'NOT_FOUND';
  next(error);
};

module.exports = {
  errorHandler,
  notFound
};