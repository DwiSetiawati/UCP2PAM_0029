const { Op } = require('sequelize');
const { db } = require('../models');
const AppError = require('../utils/AppError');

// Hanya field ini yang boleh diisi dari client (mencegah overwrite id/createdAt)
const pickFields = (payload) => {
  const allowed = ['nama', 'jenis', 'tanggal_lahir', 'harga', 'status'];
  const data = {};
  allowed.forEach((key) => {
    if (payload[key] !== undefined) data[key] = payload[key];
  });
  if (data.tanggal_lahir === '') data.tanggal_lahir = null;
  return data;
};

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(pickFields(payload), { transaction: t });

      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  // Read + Search: ?search=kata (nama/jenis) & ?status=tersedia|terjual
  static async getAll({ search, status } = {}) {
    const where = {};
    if (search) {
      where[Op.or] = [
        { nama: { [Op.like]: `%${search}%` } },
        { jenis: { [Op.like]: `%${search}%` } }
      ];
    }
    if (status) where.status = status;

    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) throw new AppError('Hewan tidak ditemukan', 404);
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);

      const updatedHewan = await hewan.update(pickFields(payload), { transaction: t });

      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });

      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;
