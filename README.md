# Simulasi CAT — SKD CASN / CPNS 2026

[![Download APK](https://img.shields.io/badge/Download-APK%20Android-2E7D32?style=for-the-badge&logo=android&logoColor=white)]([https://github.com/USERNAME/NAMA-REPO/releases/latest](https://github.com/PakNyan/Aplikasi-TryOut-SKD/releases/tag/v1.0))

> **Unduh Aplikasi:** [Download APK Terbaru di sini](https://github.com/PakNyan/Aplikasi-TryOut-SKD/releases/latest) *(ganti `USERNAME/NAMA-REPO` sesuai URL repositori GitHub Anda setelah mengunggah file APK ke menu **Releases**).*

Aplikasi latihan dan simulasi **Computer Assisted Test (CAT)** untuk persiapan **Seleksi Kompetensi Dasar (SKD) CASN/CPNS 2026** di Android, dibangun menggunakan Kotlin dan Jetpack Compose dengan desain Material Design 3.

Aplikasi ini juga **dilengkapi asisten AI (Tutor AI SKD)** yang siap membantu Anda memahami materi, menjelaskan pembahasan soal secara langkah demi langkah, memberikan trik pengerjaan cepat, serta menganalisis hasil tryout untuk menentukan prioritas belajar.

## Fitur Utama

- **Asisten Belajar AI (Tutor AI SKD)**
  - Tanya langsung ke AI untuk mendapatkan penjelasan mendalam per soal, alasan mengapa opsi pengecoh salah, serta trik cepat CAT BKN.
  - Analisis otomatis hasil tryout oleh AI untuk memetakan subtopik terlemah dan menyusun rencana belajar.
  - Konsultasi materi TWK, TIU, dan TKP kapan saja melalui ruang obrolan interaktif.
- **Tryout SKD Resmi (110 Soal · 100 Menit)**
  - Komposisi proporsional sesuai standar CAT BKN: **30 TWK**, **35 TIU**, dan **45 TKP**.
  - Evaluasi kelulusan otomatis berdasarkan ambang batas (*passing grade*) resmi: **TWK ≥ 65**, **TIU ≥ 80**, **TKP ≥ 166**, dan **Total ≥ 311 / 550**.
  - Tersedia opsi **Tryout Tanpa Batas Waktu** untuk latihan santai.
- **1.100 Bank Soal Lengkap (43 Subtopik)**
  - **TWK (300 soal · 5 subtopik):** Nasionalisme, Integritas, Bela Negara, Empat Konsensus Negara, Bahasa Indonesia.
  - **TIU (350 soal · 32 subtopik):** Verbal (Silogisme 2–3 Premis & Narasi, Analitis, Penalaran Induktif), Numerik (Berhitung, Deret Angka, Kecukupan Data, Soal Cerita & Tabel), serta Figural (Serial Gambar, Analogi Gambar, Penalaran Matriks).
  - **TKP (450 soal · 6 subtopik):** Pelayanan Publik, Jejaring Kerja, Sosial Budaya, Adaptasi terhadap Perkembangan TIK, Profesionalisme, dan Anti Radikalisme (pembobotan poin 1–5).
- **Latihan Fokus per Bidang & Subtopik**
  - Pilih latihan cepat (15 soal), paket standar, atau seluruh bank soal per bidang maupun per subtopik tertentu, lengkap dengan opsi pakai timer atau bebas waktu.
- **Renderer Figural Native**
  - Simbol dan matriks soal figural digambar langsung secara presisi menggunakan Jetpack Compose `Canvas` agar tetap tajam di mode terang maupun mode malam.
- **Simpan Otomatis & Riwayat Progres**
  - Jawaban, penanda soal ragu-ragu, dan sisa waktu tersimpan otomatis secara lokal sehingga sesi yang belum selesai dapat dilanjutkan kapan saja.
  - Dilengkapi analisis penguasaan per subtopik untuk memetakan prioritas latihan.
- **Pembahasan & Panduan Strategi**
  - Tersedia pembahasan lengkap untuk setiap nomor soal beserta panduan strategi pengerjaan dan manajemen waktu untuk TWK, TIU, dan TKP.

## Teknologi yang Digunakan

- **Bahasa & UI:** Kotlin, Jetpack Compose, Material Design 3 (Mode Terang & Mode Malam)
- **Arsitektur:** MVVM dengan StateFlow, Navigation Compose, dan Coroutines
- **Penyimpanan Lokal:** Room Database (sesi & jawaban ujian) dan Jetpack DataStore (preferensi tema)
- **AI & Keamanan:** Firebase AI Logic (Gemini) & Firebase App Check
- **Pengujian:** JUnit4, Kotlin Coroutines Test, dan Robolectric

## Menjalankan Proyek

1. Buka proyek menggunakan Android Studio (JDK 11+, Android Gradle Plugin terbaru, `minSdk 24`, `targetSdk 36`).
2. Pastikan konfigurasi Firebase proyek (`app/google-services.json`) sudah tersedia untuk mengaktifkan fitur Tutor AI SKD.
3. Jalankan aplikasi di emulator/perangkat Android, atau jalankan unit test dengan perintah:
   ```bash
   gradle :app:testDebugUnitTest
