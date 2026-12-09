# TernakKU - RESTful Backend (Node.js / Express / MySQL)

## Menjalankan
1. Buat database MySQL bernama `ternak` (tabel dibuat otomatis oleh Sequelize `sync()`).
2. Sesuaikan `.env` (DB_USER, DB_PASSWORD, PORT, JWT_SECRET).
3. Install dependencies lalu jalankan:
   ```bash
   npm install
   npm run dev     # atau: npm start
   ```
4. Cek server: `GET http://localhost:3000/health`

## Struktur Database (model Sequelize)
- **Accounts** (tabel User): `id (UUID)`, `username`, `email`, `password (bcrypt)`
- **Hewans** (tabel Katalog): `id`, `nama`, `jenis`, `tanggal_lahir`, `harga`, `status (tersedia|terjual)`

## Endpoint (`/api/v1`)
| Method | Endpoint | Auth | Keterangan |
|---|---|---|---|
| POST | `/auth/register` | - | Registrasi akun |
| POST | `/auth/login` | - | Login, mengembalikan token JWT |
| GET | `/hewan?search=&status=` | JWT | Daftar hewan + pencarian (nama/jenis) & filter status |
| GET | `/hewan/:id` | JWT | Detail hewan |
| POST | `/hewan` | JWT | Tambah hewan |
| PUT | `/hewan/:id` | JWT | Update hewan |
| DELETE | `/hewan/:id` | JWT | Hapus hewan |

## Keamanan & Penanganan Error
- **Authentication**: login dengan email + password (bcrypt) -> token JWT (berlaku 1 hari).
- **Authorization**: `auth.middleware.js` memverifikasi `Authorization: Bearer <token>` pada semua endpoint hewan
  (401 jika token tidak ada, 403 jika token tidak valid/kadaluarsa).
- **Validasi input** (`express-validator`) untuk register, login, create/update hewan, parameter id, dan query search.
- **Global error handler** (`error.middleware.js`): format JSON konsisten `{ success, message, errors? }` untuk
  404 endpoint tidak ditemukan, JSON body rusak, error validasi Sequelize, duplikasi data (409),
  koneksi database gagal (503), dan error server (500).
