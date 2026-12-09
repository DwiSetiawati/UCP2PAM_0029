const { body, param, query } = require('express-validator');

const STATUS = ['tersedia', 'terjual'];

exports.idParam = [
  param('id').isInt({ min: 1 }).withMessage('ID hewan harus berupa angka positif'),
];

exports.search = [
  query('search').optional().trim().isLength({ max: 100 }).withMessage('Kata kunci pencarian terlalu panjang'),
  query('status').optional({ values: 'falsy' }).isIn(STATUS).withMessage('Status harus tersedia atau terjual'),
];

exports.createHewan = [
  body('nama').trim().notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis').trim().notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka lebih dari 0')
    .toInt(),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true }).withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status').optional().isIn(STATUS).withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = [
  ...exports.idParam,
  body('nama').optional().trim().notEmpty().withMessage('Nama hewan tidak boleh kosong'),
  body('jenis').optional().trim().notEmpty().withMessage('Jenis hewan tidak boleh kosong'),
  body('harga')
    .optional()
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka lebih dari 0')
    .toInt(),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true }).withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status').optional().isIn(STATUS).withMessage('Status harus tersedia atau terjual'),
];
