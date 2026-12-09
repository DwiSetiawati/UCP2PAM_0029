const { ValidationError, UniqueConstraintError, DatabaseError, ConnectionError } = require('sequelize');

// Handler untuk route yang tidak terdaftar
const notFound = (req, res) => {
  res.status(404).json({
    success: false,
    message: `Endpoint ${req.method} ${req.originalUrl} tidak ditemukan`
  });
};

// Global error handler: semua error dikembalikan dalam format JSON yang konsisten
// eslint-disable-next-line no-unused-vars
const errorHandler = (err, req, res, next) => {
  // Body JSON tidak valid (malformed JSON)
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ success: false, message: 'Format JSON pada body request tidak valid' });
  }

  // Error dari validasi Sequelize (allowNull, isIn, dll)
  if (err instanceof UniqueConstraintError) {
    return res.status(409).json({
      success: false,
      message: 'Data sudah terdaftar',
      errors: err.errors.map((e) => ({ path: e.path, msg: e.message }))
    });
  }
  if (err instanceof ValidationError) {
    return res.status(400).json({
      success: false,
      message: 'Validasi data gagal',
      errors: err.errors.map((e) => ({ path: e.path, msg: e.message }))
    });
  }

  // Database tidak bisa dihubungi
  if (err instanceof ConnectionError) {
    return res.status(503).json({ success: false, message: 'Database tidak dapat dihubungi' });
  }

  // Error query database (mis. nilai ENUM tidak valid / tipe data salah)
  if (err instanceof DatabaseError) {
    return res.status(400).json({ success: false, message: 'Data yang dikirim tidak sesuai dengan struktur database' });
  }

  const statusCode = err.statusCode || 500;
  if (statusCode === 500) console.error(err);

  res.status(statusCode).json({
    success: false,
    message: statusCode === 500 ? 'Terjadi kesalahan pada server' : err.message
  });
};

module.exports = { notFound, errorHandler };
