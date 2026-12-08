package com.example.data.local

import com.example.model.CalloutKind
import com.example.model.ChecklistItem
import com.example.model.PracticeShortcut
import com.example.model.SectionType
import com.example.model.StudyBlock
import com.example.model.StudySection

object TkpModuleData {
  val sections: List<StudySection> =
    listOf(
      StudySection(
        id = "tkp_3_1",
        numberBadge = "3.1",
        title = "Cara Kerja Penilaian",
        summary = "Skala skor 1 sampai 5 tanpa jawaban salah mutlak",
        blocks =
          listOf(
            StudyBlock.Paragraph(
              "TKP tidak punya jawaban salah mutlak. Setiap opsi bernilai **1 sampai 5**. Tugas Anda memilih sikap yang paling mendekati **ASN ideal**."
            ),
            StudyBlock.Table(
              headers = listOf("Skor", "Ciri Jawaban", "Kata Kunci"),
              rows =
                listOf(
                  listOf("5", "Tindakan paling lengkap: proaktif, sesuai aturan, memberi solusi nyata, komunikasi baik", "menjelaskan, membantu, memastikan, melaporkan, memperbaiki"),
                  listOf("4", "Baik tetapi kurang tuntas atau hanya sebagian langkah", "meminta maaf lalu menjelaskan, menegur, mencatat"),
                  listOf("3", "Netral atau pasif; menyerahkan kepada orang lain atau menunggu", "menunggu, meminta atasan, menyarankan bertanya ke orang lain"),
                  listOf("2", "Menghindar, abai, atau menyalahkan", "membiarkan, tidak peduli, menyalahkan"),
                  listOf("1", "Melanggar aturan, menerima imbalan, emosi, diskriminatif, menyebar kebencian", "menerima, menutupi, membalas marah, ikut menyebarkan"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.CATATAN_PENTING,
              title = "Catatan Penting",
              body = "Jangan memilih opsi hanya karena panjang. Pilih berdasarkan isi: pada soal latihan ini panjang opsi sudah diacak.",
            ),
          ),
      ),
      StudySection(
        id = "tkp_3_2",
        numberBadge = "3.2",
        title = "Rumus Jawaban Ideal: T-J-S-A-L",
        summary = "Formula cepat mengenali opsi skor 5 vs skor 4 dan 1",
        blocks =
          listOf(
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Jembatan Keledai: T-J-S-A-L",
              body = "**T**enang (kendalikan emosi) → **J**elas (informasi dan komunikasi benar) → **S**olusi (tindakan nyata yang membantu) → **A**turan (ikuti prosedur dan hukum) → **L**apor (libatkan atasan atau pihak berwenang bila perlu).",
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Opsi bernilai **5** biasanya memuat **3 atau lebih unsur T-J-S-A-L**.",
                  "Opsi bernilai **4** biasanya memuat **1–2 unsur**.",
                  "Opsi bernilai **1** biasanya melanggar **A** (aturan) atau gagal **T** (emosi).",
                ),
            ),
          ),
      ),
      StudySection(
        id = "tkp_3_3",
        numberBadge = "3.3",
        title = "Ringkasan Per Aspek (6 Subtes TKP)",
        summary = "Pelayanan Publik, Jejaring Kerja, Sosial Budaya, TIK, Profesionalisme & Anti Radikalisme",
        practiceShortcut = PracticeShortcut(SectionType.TKP, "Pelayanan Publik", "Latihan Pelayanan Publik (75)"),
        blocks =
          listOf(
            StudyBlock.Subheading("Pelayanan Publik"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Asas:** cepat, jelas, adil, tanpa diskriminasi, transparan, empatik.",
                  "Warga marah atau berkas kurang: dengarkan, minta maaf, jelaskan kekurangan, bantu solusi.",
                  "Kelompok rentan (lansia, ibu hamil, penyandang disabilitas): dampingi dan prioritaskan sesuai kebijakan.",
                  "Uang pelicin, bingkisan, calo: **tolak sopan, jelaskan layanan tanpa biaya tambahan, laporkan bila memaksa**.",
                  "Sistem error: beri tahu warga, laporkan ke teknis, tawarkan layanan sementara.",
                  "Di luar kewenangan: tunjukkan unit yang tepat dengan jelas, jangan melempar.",
                  "Keluhan di media sosial: laporkan, perbaiki penyebab, tanggapi lewat kanal resmi.",
                ),
            ),
            StudyBlock.Table(
              headers = listOf("Lakukan", "Hindari"),
              rows =
                listOf(
                  listOf("Menjelaskan dengan tenang", "Membalas dengan nada tinggi"),
                  listOf("Memberi daftar persyaratan tertulis", "Menyuruh pulang tanpa penjelasan"),
                  listOf("Melayani sesuai antrean", "Mengutamakan kenalan atau pejabat"),
                  listOf("Mengakui dan memperbaiki kesalahan", "Menyembunyikan atau menyalahkan warga"),
                ),
            ),
            StudyBlock.Subheading("Jejaring Kerja"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Prinsip:** kolaborasi, komunikasi terbuka, berbagi informasi, saling menghargai.",
                  "Konflik antarunit atau rekan: dialog, cari titik temu berdasar aturan dan tujuan bersama; libatkan atasan bila buntu.",
                  "Meminta bantuan dan memberi apresiasi; menolak permintaan yang melanggar aturan dengan sopan sambil menawarkan alternatif.",
                  "Hubungan dengan pihak luar (vendor, mitra, media): lewat jalur resmi, transparan, bebas konflik kepentingan.",
                  "**Hindari:** menyalahkan di depan umum, menyimpan informasi untuk kepentingan sendiri, mengejek gaya kerja rekan.",
                ),
            ),
            StudyBlock.Subheading("Sosial Budaya"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Prinsip:** toleransi, menghargai keberagaman, gotong royong, nondiskriminasi, inklusi.",
                  "Perbedaan agama, suku, gender, disabilitas: hormati hak ibadah dan hak yang sama, koreksi stereotip dengan santun.",
                  "Adat dan kearifan lokal: pelajari, hormati, dialog dengan tokoh adat.",
                  "Konflik warga atau perundungan: tenangkan, musyawarah, lindungi korban, libatkan pihak berwenang bila perlu.",
                  "Kelompok rentan: bantu dengan tetap menjaga martabat mereka.",
                  "**Hindari:** menertawakan perbedaan, ikut menjauhi, memihak kelompok, memaksakan kehendak.",
                ),
            ),
            StudyBlock.Subheading("Adaptasi terhadap Perkembangan TIK"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Prinsip:** mau belajar, mencoba, membantu orang lain beradaptasi, memberi umpan balik, transisi bertahap.",
                  "Teknologi baru (aplikasi, AI, otomasi, platform digital): pelajari lewat panduan dan pelatihan, praktikkan, bagikan ilmu ke rekan.",
                  "Layanan digital: pastikan warga dapat mengikuti, sediakan alternatif bagi yang kesulitan.",
                  "Tetap menjaga **kerahasiaan dan keamanan data**; verifikasi informasi sebelum membagikan; gunakan kanal resmi.",
                  "**Hindari:** menolak perubahan, menunggu orang lain mengerjakan, mengeluh tanpa solusi, memakai aplikasi tidak resmi untuk data kantor.",
                ),
            ),
            StudyBlock.Subheading("Profesionalisme"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Prinsip:** disiplin, tanggung jawab, kompetensi, kejujuran, akuntabilitas.",
                  "Tugas menumpuk: susun prioritas, komunikasikan risiko, delegasikan bila perlu.",
                  "Kesalahan: akui, laporkan, perbaiki, cegah berulang.",
                  "Perintah atasan yang melanggar aturan: sampaikan dasar aturan dengan sopan dan tawarkan alternatif sah.",
                  "Konflik kepentingan: ungkapkan dan mundur dari proses.",
                  "Laporan harus jujur dan didukung bukti; jangan memanipulasi data atau titip absen.",
                  "Terus belajar: pelatihan, sertifikasi, mentoring.",
                ),
            ),
            StudyBlock.Subheading("Anti Radikalisme"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Radikalisme yang harus dicegah: menolak Pancasila dan dasar negara, **membenarkan kekerasan**, intoleransi, ujaran kebencian, kelompok eksklusif yang menutup diri dan mengajak melawan negara.",
                  "**Urutan sikap:** dialog dan edukasi persuasif → **libatkan keluarga, tokoh agama atau tokoh masyarakat moderat** → lapor ke atasan atau aparat bila ada ajakan kekerasan atau pelanggaran hukum.",
                  "Jangan **menstigma** kelompok mana pun dan jangan **main hakim sendiri**; kewaspadaan harus berbasis perilaku, bukan prasangka.",
                  "Konten ekstrem di media sosial: jangan sebarkan, verifikasi, laporkan.",
                  "Mantan narapidana terorisme dan korban terorisme: reintegrasi dan dukungan sosial.",
                  "**Netralitas ASN:** tidak menyebarkan politik SARA.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "tkp_3_4",
        numberBadge = "3.4",
        title = "Lampu Merah: Opsi Bernilai Terendah",
        summary = "6 pola jawaban yang hampir selalu mendapat skor 1",
        blocks =
          listOf(
            StudyBlock.Callout(
              kind = CalloutKind.LAMPU_MERAH,
              title = "Hindari 6 Pola Lampu Merah Berikut",
              body = "Jika sebuah opsi mengandung salah satu tindakan di bawah ini, hampir pasti nilainya paling rendah (skor 1–2).",
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Menerima uang, bingkisan, atau fasilitas dari pihak yang dilayani.",
                  "Menutupi kesalahan atau memalsukan data.",
                  "Membalas dengan emosi atau mempermalukan orang di depan umum.",
                  "Menyebarkan isu atau konten tanpa verifikasi, apalagi bermuatan SARA atau kebencian.",
                  "Mengutamakan teman, keluarga, atau atasan di atas aturan.",
                  "Membiarkan masalah serius tanpa tindakan atau pelaporan.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "tkp_3_5",
        numberBadge = "3.5",
        title = "Contoh Membedakan Opsi 5 dan 4",
        summary = "Perbandingan situasi nyata antara tindakan lengkap (5) vs sebagian (4)",
        blocks =
          listOf(
            StudyBlock.Table(
              headers = listOf("Situasi", "Opsi 5", "Opsi 4"),
              rows =
                listOf(
                  listOf("Pemohon menawarkan uang agar berkasnya dahulu", "Menolak sopan, menjelaskan layanan tanpa biaya, melapor bila memaksa", "Menolak dengan tegas tanpa penjelasan"),
                  listOf("Aplikasi baru membingungkan", "Mempelajari, mencoba, dan membantu rekan", "Memakai sendiri tanpa membantu"),
                  listOf("Rekan menyebarkan konten ekstrem", "Menegur, menjelaskan nilai Pancasila, melapor bila berlanjut", "Menegur secara pribadi saja"),
                ),
            ),
          ),
      ),
      StudySection(
        id = "tkp_3_6",
        numberBadge = "3.6",
        title = "Daftar Periksa TKP (H-7)",
        summary = "Checklist persiapan T-J-S-A-L, anti radikalisme & target rata-rata 3,9",
        blocks =
          listOf(
            StudyBlock.Checklist(
              items =
                listOf(
                  ChecklistItem("tkp_1", "Hafal T-J-S-A-L."),
                  ChecklistItem("tkp_2", "Bisa menyebut 3 langkah anti radikalisme berurutan."),
                  ChecklistItem("tkp_3", "Latihan 45 soal dalam 35 menit dengan target rata-rata 3,9."),
                  ChecklistItem("tkp_4", "Setiap soal yang salah: tulis alasan opsi 5 lebih baik daripada pilihan Anda."),
                ),
            ),
          ),
      ),
    )
}
