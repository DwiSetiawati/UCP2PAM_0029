const HewanService = require('../services/hewan.service');

// Error diteruskan ke global error handler (middlewares/error.middleware.js)
exports.getMany = async (req, res, next) => {
  try {
    const data = await HewanService.getAll(req.query);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    next(err);
  }
};

exports.getOne = async (req, res, next) => {
  try {
    const data = await HewanService.getById(req.params.id);
    res.json({ success: true, message: 'Data berhasil diambil!', data });
  } catch (err) {
    next(err);
  }
};

exports.create = async (req, res, next) => {
  try {
    const data = await HewanService.create(req.body);
    res.status(201).json({ success: true, message: 'Data berhasil ditambahkan!', data });
  } catch (err) {
    next(err);
  }
};

exports.update = async (req, res, next) => {
  try {
    const data = await HewanService.update(req.params.id, req.body);
    res.json({ success: true, message: 'Update berhasil', data });
  } catch (err) {
    next(err);
  }
};

exports.remove = async (req, res, next) => {
  try {
    const result = await HewanService.delete(req.params.id);
    res.json({ success: true, ...result });
  } catch (err) {
    next(err);
  }
};
