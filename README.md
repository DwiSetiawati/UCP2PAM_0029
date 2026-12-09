# TernakKU - Aplikasi Mobile (Kotlin)

Aplikasi manajemen katalog hewan ternak yang terintegrasi dengan RESTful API Node.js/Express + MySQL
dan diamankan dengan JSON Web Token (JWT).

## Fitur
- **Login & Registrasi** (Authentication) - token JWT disimpan lokal, sesi tetap tersimpan saat aplikasi dibuka ulang.
- **Authorization** - setiap request hewan otomatis membawa header `Authorization: Bearer <token>` (AuthInterceptor).
  Jika token tidak valid/kadaluarsa (401/403), sesi dihapus dan user diarahkan kembali ke halaman Login.
- **CRUDS Katalog Hewan**
  - **C**reate: tambah hewan (nama, jenis, tanggal lahir via DatePicker, harga, status)
  - **R**ead: daftar hewan & detail hewan
  - **U**pdate: edit data hewan
  - **D**elete: hapus hewan dengan dialog konfirmasi
  - **S**earch: cari berdasarkan nama/jenis + filter status (Semua / Tersedia / Terjual)
- **Error handling** - pesan error dari server ditampilkan ke user (validasi, password salah, server mati, timeout, dll).
- **Logout** dengan dialog konfirmasi.

## Arsitektur (MVVM + Navigation Compose)
```
com.example.ternakku
├── apiservice/        -> interface Retrofit (ServiceApiAuth, ServiceApiHewan)
├── modeldata/         -> data class (DataHewan, DataUser, Request/Response)
├── repositori/        -> ContainerApp (DI manual), Repository, SessionManager, AuthInterceptor, PesanError
├── viewmodel/         -> Login, Register, Sesi, Home, Entry, Detail, Edit ViewModel + PenyediaViewModel
├── view/              -> Halaman (Login, Register, Home, Entry, Detail, Edit) + komponen UI
└── uicontroller/      -> PetaNavigasi (NavHost) + route/Destinasi*
```

## Cara Menjalankan
1. Jalankan backend (branch `backend`) terlebih dahulu di port **3000**.
2. Buka project ini di Android Studio, lalu Run ke **emulator**.
   - Base URL: `http://10.0.2.2:3000/api/v1/` (lihat `repositori/ContainerApp.kt`).
   - Jika memakai HP fisik, ganti `10.0.2.2` dengan IP laptop (HP & laptop harus satu jaringan).
3. Daftar akun baru lewat menu **Registrasi**, lalu Login.
