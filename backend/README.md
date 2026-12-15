# MakMur • API akun untuk pengembangan lokal

Paket ini mengerjakan tabel user dan alur autentikasi dari SRS MakMur v0.3, Lampiran C.1. Form di Android perlu dihubungkan lewat Retrofit pada batch berikutnya.

## Mulai dari Windows

Gunakan Node.js 20 atau lebih baru, npm, XAMPP MySQL, dan Postman Desktop. Buka folder backend di VS Code, lalu pilih Terminal → New Terminal. Pastikan package.json ada di folder terminal. Jalankan MySQL dari XAMPP Control Panel. Apache diperlukan jika ingin membuka phpMyAdmin.

1. Jalankan `npm ci` untuk memasang dependensi sesuai package-lock.json.
2. Jalankan `npm run setup` untuk membuat .env dan kunci JWT acak. Mengulang perintah ini mempertahankan .env yang ada.
3. Buka .env dan sesuaikan DB_USER, DB_PASSWORD, dan DB_PORT. Nilai awal untuk komputer lokal adalah root, kata sandi kosong, port 3306. Jika password mengandung #, bungkus nilainya dengan tanda kutip. Pakai nama DB baru kalau sudah ada tabel user berbeda di makmur.
4. Jalankan `npm run db:init`. Perintah ini membuat database dan tabel user jika belum ada, lalu memeriksa keberadaan kolom. Akun database perlu izin membuat database dan tabel. Tidak ada DROP atau pengosongan data.
5. Jalankan `npm start`. Biarkan terminal ini terbuka. Buka http://127.0.0.1:3007/api/health untuk melihat status database. Gunakan Ctrl+C untuk berhenti. Untuk menjalankan ulang, cukup nyalakan MySQL dan jalankan npm start dari folder backend.

Jika PowerShell memblokir npm.ps1, pilih Command Prompt lewat menu terminal atau ketik npm.cmd sebagai pengganti npm. Jika PORT diubah, sesuaikan juga baseUrl di collection. File .env hanya untuk laptop pengembang. Bila .gitignore di root mengabaikan semua .env.*, pastikan .env.example dari folder ini masuk daftar Git dan .env tetap diabaikan.

## Uji di Postman

Import postman/MakMur-Auth.postman_collection.json. Pilih Run collection dan jalankan semua permintaan sesuai urutan, satu iterasi, tanpa environment tambahan. Gunakan database khusus pengembangan. Setiap putaran menghasilkan satu akun dummy baru. Request 01 menyiapkan alamat email unik. Request 03 menampilkan email akun yang baru dibuat. Gunakan data dummy di body request 09 untuk masuk ulang. Token diambil secara otomatis dan variabel token dibersihkan di akhir putaran.

Target hasil adalah 17 request dan 29 pemeriksaan lulus. HTTP 400, 401 dan 409 memang diharapkan pada beberapa skenario. Cek hasil pengujian pada bagian Test Results. Jika ada kegagalan, cek permintaan pertama yang gagal kemudian ulangi dari 01.

Di phpMyAdmin buka database makmur → tabel user → Browse. Untuk mengecek tanpa menampilkan hash, gunakan tab SQL pada database makmur dan jalankan perintah berikut.

```sql
SELECT user_id, name, email, role, CHAR_LENGTH(password_hash) AS panjang_hash,
       refresh_token_hash IS NULL AS sesi_selesai
FROM `user` ORDER BY user_id DESC LIMIT 5;
```

Sesudah request 17, akun baru memiliki role user, panjang hash 60, dan sesi_selesai bernilai 1.

## Alur kode

- src/server.js menerima permintaan HTTP dan meneruskan rute /api/auth ke src/auth.js.
- src/validation.js memeriksa nama, email, dan sandi. Penggunaan angka dalam nama ditolak. Nama dengan spasi, tanda hubung, dan apostrof diterima. Email dirapikan dan diubah menjadi huruf kecil. Karakter kata sandi dipertahankan. Batas teknis 72 byte mencegah pemotongan sandi oleh bcrypt.
- src/auth.js menyimpan hash bcrypt dan memeriksa sandi saat login. Registrasi publik hanya menghasilkan role user. Pengiriman role dari klien ditolak.
- src/db.js membuat koneksi MySQL yang digunakan ulang. Tanda ? pada perintah SQL adalah tempat nilai masukan yang dikirim secara terpisah.
- src/session.js membuat dan memverifikasi JWT. Pilihan implementasi lokal mengikuti usulan satu sesi aktif per akun. Access token berlaku 15 menit, refresh token 7 hari. Login baru atau refresh mengganti sesi lama. Sesudah refresh, Android perlu menyimpan kedua token baru. Logout membutuhkan access token yang masih valid. Bila access token kedaluwarsa, lakukan refresh lebih dulu.
- Android menyimpan status form di AuthFormScreen. Di tahap integrasi, tampilkan kesalahan field dari objek errors jika backend menolak data.

## Kontrak API

Semua alamat memakai awalan http://127.0.0.1:3007/api di komputer. Untuk Android Emulator, alamat Retrofit nantinya http://10.0.2.2:3007/api/. Body memakai JSON.

| Metode | Rute | Data | Sukses |
|---|---|---|---|
| GET | /health | — | 200, status database |
| POST | /auth/register | name, email, password | 201, message dan user |
| POST | /auth/login | email, password | 200, user, accessToken dan refreshToken |
| GET | /auth/me | Authorization Bearer accessToken | 200, user |
| POST | /auth/refresh | refreshToken | 200, pasangan token baru |
| POST | /auth/logout | Authorization Bearer accessToken | 200, message |

## Jika ada kendala

| Pesan | Yang diperiksa |
|---|---|
| ECONNREFUSED pada db:init | MySQL aktif dan DB_PORT benar |
| ER_ACCESS_DENIED_ERROR | DB_USER dan DB_PASSWORD sesuai XAMPP |
| EADDRINUSE | Port API sedang dipakai. Tutup proses lama atau ubah PORT dan baseUrl |
| ER_BAD_FIELD_ERROR | Struktur tabel lama berbeda. Pakai DB_NAME baru untuk latihan |
| HTTP 500 pada health | Periksa kode error terminal dan jalankan db:init bila tabel belum tersedia |

## Roadmap progres

1. Welcome Screen sudah tampil di emulator.
2. Validasi dan navigasi Android perlu dicek di emulator.
3. Server, koneksi, dan tabel user siap dicoba di XAMPP. Tabel katalog menyusul.
4. Register, login, profil, refresh, dan logout tersedia untuk uji Postman. Pembatasan rute Admin akan diuji saat rute katalog dibuat.
5. Berikutnya sambungkan Android ke API melalui Retrofit, repository, dan ViewModel.
6. Lanjutkan katalog, filter, Admin, favorit, pengajuan, uji akhir, dan dokumentasi demo.
