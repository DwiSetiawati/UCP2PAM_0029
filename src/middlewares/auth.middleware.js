const jwt = require('jsonwebtoken');

// Layer Authorization: hanya request dengan JWT valid yang boleh mengakses resource
const authMiddleware = (req, res, next) => {
  const authHeader = req.headers.authorization;

  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({ success: false, message: 'Akses ditolak, token tidak ada' });
  }

  const token = authHeader.split(' ')[1];

  try {
    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    req.user = decoded;
    next();
  } catch (error) {
    const message = error.name === 'TokenExpiredError'
      ? 'Sesi telah berakhir, silakan login kembali'
      : 'Token tidak valid atau kadaluarsa';
    res.status(403).json({ success: false, message });
  }
};

module.exports = authMiddleware;
