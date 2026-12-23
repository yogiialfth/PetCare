# PetCare - Sistem Reservasi Layanan Penitipan dan Perawatan Hewan

Struktur:
- `backend/petcare_api/`  -> REST API (PHP + MySQL): `config.php`, `api.php`, `database.sql`
- `android/`              -> Aplikasi Android native (Kotlin + XML + Retrofit)

## 1. Pasang backend (server)
1. Buat database dengan mengimpor `backend/petcare_api/database.sql` (phpMyAdmin > Import).
2. Salin folder `petcare_api` ke server:
   - Lokal (XAMPP): `C:\xampp\htdocs\petcare_api`
   - Online: unggah ke `public_html/petcare_api` lewat File Manager/FTP.
3. Edit `config.php` (host, nama database, user, password).
4. Uji di browser: `http://localhost/petcare_api/api.php?action=services` -> harus tampil JSON daftar layanan.

## 2. Jalankan aplikasi Android
1. Buka folder `android/` di Android Studio, tunggu Gradle sync.
   (Jika sync gagal: buat proyek "Empty Views Activity" bernama PetCare, package `com.petcare.app`,
   lalu salin isi `app/src/main`, `app/build.gradle.kts`, dan dependensinya.)
2. Buka `Net.kt`, ubah `BASE_URL`:
   - Emulator + XAMPP di PC : `http://10.0.2.2/petcare_api/`
   - HP asli, satu WiFi     : `http://IP-KOMPUTER/petcare_api/`
   - Server online          : `https://domainanda.com/petcare_api/`
3. Run di emulator/HP.

## Akun contoh (password: `password`)
- Admin     : admin@petcare.com
- Pelanggan : rina@email.com

## Alur aplikasi
Splash -> Login/Registrasi -> (role pelanggan) Beranda | Layanan | Reservasi | Profil
Layanan -> Detail -> Pesan Sekarang -> Formulir Reservasi -> Riwayat -> Detail Reservasi
(role admin) Dashboard | Reservasi (Konfirmasi/Mulai/Selesai) | Layanan (tambah, edit, hapus) | Pelanggan | Jadwal

## Catatan keamanan untuk server online
- Gunakan HTTPS, lalu hapus `android:usesCleartextTraffic="true"` di AndroidManifest.xml.
- Ganti password akun admin bawaan.
