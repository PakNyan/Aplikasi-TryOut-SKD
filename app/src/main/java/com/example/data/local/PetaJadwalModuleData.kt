package com.example.data.local

import com.example.model.CalloutKind
import com.example.model.ChecklistItem
import com.example.model.StudyBlock
import com.example.model.StudySection

object PetaJadwalModuleData {
  val petaSections: List<StudySection> =
    listOf(
      StudySection(
        id = "peta_0_1",
        numberBadge = "0.1",
        title = "Struktur SKD (Ringkas)",
        summary = "110 soal · 100 menit · Nilai maksimal 550 · Total PG 311",
        blocks =
          listOf(
            StudyBlock.Table(
              headers = listOf("Subtes", "Soal & Nilai", "Passing Grade (Umum)"),
              rows =
                listOf(
                  listOf("TWK", "30 soal · Benar +5, salah/kosong 0 (Maks 150)", "65 (minimal 13 benar)"),
                  listOf("TIU", "35 soal · Benar +5, salah/kosong 0 (Maks 175)", "80 (minimal 16 benar)"),
                  listOf("TKP", "45 soal · Semua opsi bernilai 1–5 (Maks 225)", "166 (rata-rata ~3,7/soal)"),
                  listOf("Total", "110 soal · Waktu 100 menit (Maks 550)", "Gabungan 311 (sumber sekunder)"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.CATATAN_PENTING,
              title = "Catatan Penting",
              body = "Cocokkan angka passing grade dan susunan soal dengan pengumuman resmi BKN/SSCASN saat pendaftaran dibuka. Angka di atas berasal dari sumber sekunder.",
            ),
          ),
      ),
      StudySection(
        id = "peta_0_2",
        numberBadge = "0.2",
        title = "Kisi-kisi 2026 (Inti yang Berubah)",
        summary = "Fokus subtes TWK, TIU Verbal/Numerik/Figural, dan TKP",
        blocks =
          listOf(
            StudyBlock.BulletList(
              items =
                listOf(
                  "**TWK:** Nasionalisme, Integritas, Bela Negara, Empat Konsensus Negara, Bahasa Indonesia.",
                  "**TIU Verbal:** Silogisme (3 premis, narasi), Analitis (termasuk memperkuat/memperlemah argumen), Penalaran Induktif.",
                  "**TIU Numerik:** Berhitung (pecahan, perkalian setara, pembagian setara), Deret Angka, Perbandingan Kuantitatif = Kecukupan Data, Soal Cerita berbasis tabel dan kombinasi.",
                  "**TIU Figural:** Analogi, Serial, Penalaran Matriks.",
                  "**TKP:** Pelayanan Publik, Jejaring Kerja, Sosial Budaya, Adaptasi terhadap Perkembangan TIK, Profesionalisme, Anti Radikalisme.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "peta_0_3",
        numberBadge = "0.3",
        title = "Strategi Waktu",
        summary = "Pembagian alokasi 100 menit agar tidak ada soal kosong",
        blocks =
          listOf(
            StudyBlock.Table(
              headers = listOf("Subtes", "Target Waktu", "Catatan"),
              rows =
                listOf(
                  listOf("TWK", "15–20 menit", "Soal hafalan; yang tidak tahu, eliminasi lalu lanjut"),
                  listOf("TKP", "30–35 menit", "Baca skenario, tentukan sikap ideal ASN, cocokkan opsi"),
                  listOf("TIU", "40–45 menit", "Kerjakan figural, silogisme, deret lebih dulu; soal tabel panjang belakangan"),
                  listOf("Cadangan", "5 menit", "Periksa soal yang ditandai ragu-ragu"),
                ),
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Tidak ada pengurangan nilai untuk jawaban salah. **Jangan ada soal kosong.**",
                  "Pada simulasi CAT BKN umumnya peserta dapat berpindah antarsoal dan menandai soal ragu-ragu. Pastikan hal ini pada simulasi resmi.",
                  "Batas 2 menit per soal TIU; lewat itu, tandai dan lanjut.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "peta_0_4",
        numberBadge = "0.4",
        title = "Cara Berpikir HOTS: Metode TAPIS",
        summary = "Langkah sistematis menganalisis soal penalaran tingkat tinggi",
        blocks =
          listOf(
            StudyBlock.Paragraph(
              "HOTS (berpikir tingkat tinggi) menuntut menganalisis, menyimpulkan, dan menilai, bukan sekadar mengingat. Pakai langkah TAPIS:"
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Jembatan Keledai: TAPIS",
              body = "**T**andai kata kunci (semua, tidak ada, kecuali, paling) → **A**tur informasi (tabel, garis, huruf) → **P**ilih rumus atau pola → **I**si jawaban sementara → **S**anggah dengan memeriksa semua opsi sebelum yakin.",
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Kata kunci pengecoh: **kecuali, tidak, paling, pasti, selalu, semua**. Garis bawahi.",
                  "Opsi ekstrem (**pasti, tidak pernah, semua**) biasanya salah pada TWK situasional dan penalaran induktif.",
                  "Eliminasi dua opsi yang jelas salah menaikkan peluang tebak dari 20% menjadi 33%.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "peta_0_5",
        numberBadge = "0.5",
        title = "Target Skor yang Realistis",
        summary = "Target aman di atas batas minimal untuk cadangan keamanan",
        blocks =
          listOf(
            StudyBlock.Table(
              headers = listOf("Subtes", "Target Belajar", "Artinya"),
              rows =
                listOf(
                  listOf("TWK", "18–22 benar", "Di atas 13 untuk cadangan keamanan"),
                  listOf("TIU", "22–26 benar", "Di atas 16; figural dan silogisme jadi andalan"),
                  listOf("TKP", "3,9–4,2 rata-rata", "Di atas 3,7 per soal (sekitar 175–190 poin)"),
                ),
            ),
          ),
      ),
    )

  val jadwalSections: List<StudySection> =
    listOf(
      StudySection(
        id = "jadwal_4_1",
        numberBadge = "4.1",
        title = "Jadwal Mingguan (4 Pekan)",
        summary = "Rencana terstruktur 30 hari dari penguatan materi hingga tryout penuh",
        blocks =
          listOf(
            StudyBlock.Table(
              headers = listOf("Minggu", "Fokus", "Target Harian"),
              rows =
                listOf(
                  listOf("1", "TWK: Nasionalisme, Integritas, Bela Negara, Empat Konsensus Negara, Bahasa Indonesia", "1 sub unsur per hari; baca bab 1 lalu 30 soal"),
                  listOf("2", "TIU Verbal dan Figural", "Silogisme (2 hari), analitis (2 hari), induktif (1 hari), figural (2 hari); 20–30 soal per hari"),
                  listOf("3", "TIU Numerik", "Berhitung dan deret (3 hari), kecukupan data (2 hari), soal cerita tabel (2 hari); 20 soal per hari"),
                  listOf("4", "TKP dan simulasi", "TKP 1 aspek per hari (6 hari), simulasi lengkap di hari ke-7"),
                ),
            ),
          ),
      ),
      StudySection(
        id = "jadwal_4_2",
        numberBadge = "4.2",
        title = "Pola Belajar Harian (90–120 Menit)",
        summary = "Ritme 4 tahap harian: materi, latihan berwaktu, review & buku kesalahan",
        blocks =
          listOf(
            StudyBlock.BulletList(
              numbered = true,
              items =
                listOf(
                  "**15 menit** baca ringkasan materi dan tabel hafalan.",
                  "**40–60 menit** kerjakan soal berwaktu (30 soal untuk TWK, 15–20 soal untuk TIU, 20 soal untuk TKP).",
                  "**20 menit** cocokkan kunci dan baca pembahasan setiap soal yang salah.",
                  "**10 menit** tulis di **buku kesalahan**: soal, penyebab salah, aturan yang benar.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "jadwal_4_3",
        numberBadge = "4.3",
        title = "Simulasi dan Evaluasi",
        summary = "2 simulasi penuh di pekan 4 dan lembar rekap target skor",
        blocks =
          listOf(
            StudyBlock.BulletList(
              items =
                listOf(
                  "Pekan 4 lakukan 2 simulasi penuh: 110 soal dalam 100 menit (gabungkan blok TWK 30, TIU 35, TKP 45 dari bank soal).",
                  "Catat skor tiap subtes pada lembar rekap berikut:",
                ),
            ),
            StudyBlock.Table(
              headers = listOf("Simulasi", "TWK (13+)", "TIU (16+)", "TKP (3,7+)", "Waktu"),
              compactColumns = true,
              rows =
                listOf(
                  listOf("Simulasi 1", "Target ≥ 65", "Target ≥ 80", "Target ≥ 166", "Maks 100m"),
                  listOf("Simulasi 2", "Target ≥ 65", "Target ≥ 80", "Target ≥ 166", "Maks 100m"),
                  listOf("Simulasi 3", "Target aman 90+", "Target aman 110+", "Target aman 175+", "Target ≤ 95m"),
                ),
            ),
            StudyBlock.Paragraph(
              "Bila TWK atau TIU di bawah target, ulangi bab terkait; bila TKP di bawah target, tinjau kembali bab 3.4 dan 3.5."
            ),
          ),
      ),
      StudySection(
        id = "jadwal_4_4",
        numberBadge = "4.4",
        title = "Checklist H-1 dan Hari H",
        summary = "Persiapan akhir dokumen, istirahat, hafalan kunci & eksekusi CAT",
        blocks =
          listOf(
            StudyBlock.Checklist(
              items =
                listOf(
                  ChecklistItem("h1_1", "Siapkan dokumen dan kartu peserta; cek lokasi dan jam hadir."),
                  ChecklistItem("h1_2", "Tidur cukup, hindari belajar materi baru."),
                  ChecklistItem("h1_3", "Baca ulang hanya: garis waktu, nilai anti korupsi, BerAKHLAK, pasal kunci, 9 bentuk silogisme, tabel ingkaran, T-J-S-A-L."),
                  ChecklistItem("h1_4", "Saat ujian: kerjakan soal yang yakin dulu, tandai soal ragu-ragu, jangan biarkan ada soal kosong, sisakan 5 menit untuk memeriksa."),
                ),
            ),
          ),
      ),
      StudySection(
        id = "modul_5",
        numberBadge = "Bab 5",
        title = "Cara Memakai Bank Soal",
        summary = "Panduan menggunakan 1.100 soal latihan, simbol figural & verifikasi resmi",
        blocks =
          listOf(
            StudyBlock.BulletList(
              items =
                listOf(
                  "Setiap soal diberi **label sub unsur** (misalnya \"Numerik - Deret Angka (2 Tower)\") sehingga Anda dapat berlatih per topik.",
                  "**TWK dan TIU:** kunci jawaban diberikan sebagai huruf; **TKP:** kunci memuat skor tiap opsi A–E.",
                  "Pembahasan singkat tiap soal ada di akhir tiap bagian; baca juga bagian **strategi** di akhir tiap bagian soal.",
                  "Soal figural memakai simbol teks. Pada ujian resmi bentuknya gambar, tetapi pola yang dilatih sama.",
                  "Soal dibuat untuk latihan; fakta TWK perlu diverifikasi pada sumber resmi, dan kisi-kisi harus dicocokkan dengan pengumuman BKN/SSCASN.",
                ),
            ),
          ),
      ),
    )
}
