# MakMur (MakanMurah)

MakMur merupakan aplikasi Android yang membantu mahasiswa
menemukan tempat makan dengan harga terjangkau berdasarkan
informasi menu dan harga yang telah diverifikasi secara langsung.

Aplikasi ini dikembangkan sebagai proyek akhir mata kuliah
Pengembangan Aplikasi Mobile.

## Tujuan

- Mempermudah mahasiswa mencari tempat makan terjangkau.
- Menyediakan informasi harga menu sesuai harga di lokasi.
- Membantu mahasiswa menemukan makanan sesuai anggaran.
- Menyediakan katalog tempat makan yang terverifikasi.

## Fitur yang Direncanakan

- Login dan registrasi
- Mode Guest
- Katalog tempat makan
- Pencarian tempat makan dan menu
- Filter kategori dan harga
- Detail menu dan harga
- Favorit tempat makan
- Pengajuan rekomendasi
- Pengelolaan data oleh Admin
- Profil pengguna dan logout

## Teknologi

| Komponen | Teknologi |
|---|---|
| Bahasa Pemrograman | Kotlin |
| User Interface | Jetpack Compose |
| Arsitektur | MVVM |
| Navigasi | Navigation Compose |
| HTTP Client | Retrofit |
| Backend | Node.js dan Express.js |
| Database | MySQL |
| Autentikasi | JWT |
| Password Hashing | bcrypt |

## Spesifikasi Android

- Minimum SDK: 26
- Package Name: com.makmur.app
- Build Configuration: Kotlin DSL

## Status Pengembangan

Proyek sedang dalam tahap pengembangan.

## Dokumentasi

Pengembangan aplikasi mengacu pada dokumen
Software Requirements Specification (SRS) MakMur

<img width="400" height="862" alt="image" src="https://github.com/user-attachments/assets/dbc39aff-ecf7-41c3-806b-3bf4afeb58c6" />

### 15 Desember 2026

- Welcome Screen berhasil tampil di emulator Pixel 6a.
- Tombol Daftar berhasil membuka formulir pendaftaran.
- Formulir menampilkan pesan di bawah kolom saat nama mengandung simbol yang tidak sesuai atau format email salah.
- Backend Express berhasil terhubung ke MySQL. Endpoint `GET /api/health` menampilkan status `terhubung`.

## Langkah Berikutnya

- Uji register, login, refresh token, dan logout di Postman.
- Hubungkan formulir Android ke API menggunakan Retrofit.

## Menjalankan Proyek
Tes Validasi


<img width="400" height="870" alt="image" src="https://github.com/user-attachments/assets/ad570853-0d3b-463b-beeb-b830bbf81946" />



test project berjalan


<img width="1917" height="1026" alt="image" src="https://github.com/user-attachments/assets/dafbc734-4dfb-42d7-be6b-2863914b64ec" />



### Batch 5 — Integrasi Autentikasi Android

- Form Masuk dan Daftar terhubung ke backend Express melalui Retrofit.
- Login berhasil diuji di Pixel 6a. Setelah masuk, aplikasi menampilkan sapaan dan data akun yang diterima dari API.
- Mode Tamu berhasil dibuka tanpa login.
- Halaman setelah login masih berupa tampilan sementara untuk menguji integrasi. Pada desain akhir, Home menampilkan katalog tempat makan, sedangkan email dan role akun ditampilkan di tab Profil.

#### Bukti Pengujian

| Login berhasil di emulator | Mode Tamu tanpa login |



<img width="402" height="786" alt="Screenshot 2026-12-15 132805" src="https://github.com/user-attachments/assets/cd2eff59-40ad-4e46-aa54-065952eea48f" />
<img width="368" height="792" alt="Screenshot 2026-12-15 132720" src="https://github.com/user-attachments/assets/19d3598e-beac-4700-966b-112f71f1749e" />
<img width="370" height="787" alt="Screenshot 2026-12-15 132708" src="https://github.com/user-attachments/assets/8ce2a067-ec7c-4718-ad20-50ba6e7b4f84" />

