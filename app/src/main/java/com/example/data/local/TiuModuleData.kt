package com.example.data.local

import com.example.model.CalloutKind
import com.example.model.ChecklistItem
import com.example.model.PracticeShortcut
import com.example.model.SectionType
import com.example.model.StudyBlock
import com.example.model.StudySection

object TiuModuleData {
  val sections: List<StudySection> =
    listOf(
      StudySection(
        id = "tiu_2_1",
        numberBadge = "2.1",
        title = "Silogisme (2 Premis, 3 Premis & Narasi)",
        summary = "9 bentuk selalu valid, jebakan umum & logika kondisional jika–maka",
        practiceShortcut = PracticeShortcut(SectionType.TIU, "Verbal - Silogisme 3 Premis", "Latihan Silogisme 3 Premis"),
        blocks =
          listOf(
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Jembatan Keledai: Kode Narasi",
              body = "Terjemahkan bahasa narasi menjadi kode: **Seluruh = Semua**, **Sebagian = Beberapa**, **Tidak satu pun = Tidak ada**. Gambar lingkaran bila ragu.",
            ),
            StudyBlock.Subheading("Bentuk yang SELALU valid"),
            StudyBlock.Table(
              headers = listOf("Premis", "Simpulan Pasti"),
              rows =
                listOf(
                  listOf("Semua A adalah B; Semua B adalah C", "Semua A adalah C"),
                  listOf("Semua A adalah B; Tidak ada B yang C", "Tidak ada A yang C"),
                  listOf("Tidak ada A yang B; Semua C adalah A", "Tidak ada C yang B"),
                  listOf("Semua A adalah B; Beberapa C adalah A", "Beberapa C adalah B"),
                  listOf("Beberapa A adalah B; Semua B adalah C", "Beberapa A adalah C"),
                  listOf("(3 premis) Semua A⊂B⊂C⊂D", "Semua A adalah D"),
                  listOf("(3 premis) A⊂B⊂C; Tidak ada C yang D", "Tidak ada A yang D"),
                  listOf("(3 premis) Beberapa A adalah B; B⊂C⊂D", "Beberapa A adalah D"),
                  listOf("(3 premis) A⊂B; Tidak ada B yang C; D⊂C", "Tidak ada A yang D"),
                ),
            ),
            StudyBlock.Subheading("Jebakan yang SELALU salah dipilih"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Membalik arah:** dari \"Semua A adalah B\" tidak boleh menyimpulkan \"Semua B adalah A\".",
                  "**Dua kelompok sama-sama masuk C** (Semua A adalah C; Semua B adalah C): hubungan A dan B **tidak pasti**.",
                  "\"Beberapa A adalah B\" + \"Beberapa B adalah C\": **tidak ada** simpulan pasti.",
                  "Mengubah \"Beberapa\" menjadi \"Semua\".",
                ),
            ),
            StudyBlock.Subheading("Jika–maka (kondisional)"),
            StudyBlock.Table(
              headers = listOf("Bentuk", "Simpulan", "Nama"),
              rows =
                listOf(
                  listOf("Jika P maka Q; P benar", "Q", "Modus ponens"),
                  listOf("Jika P maka Q; Q tidak benar", "P tidak benar", "Modus tollens"),
                  listOf("Jika P maka Q; Jika Q maka R", "Jika P maka R", "Silogisme hipotesis"),
                  listOf("Jika P maka Q; Q benar", "Tidak pasti P", "Jebakan (afirmasi konsekuen)"),
                  listOf("Jika P maka Q; P tidak benar", "Tidak pasti Q", "Jebakan (negasi anteseden)"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Jembatan Keledai Kondisional",
              body = "Hanya dua jalan pasti: **P benar → Q benar** dan **Q salah → P salah**.",
            ),
          ),
      ),
      StudySection(
        id = "tiu_2_2",
        numberBadge = "2.2",
        title = "Penalaran Analitis",
        summary = "Susunan kursi, urutan, jadwal, negasi/kontraposisi, tim, rute & argumen",
        practiceShortcut = PracticeShortcut(SectionType.TIU, "Verbal - Analitis (Susunan dan Posisi)", "Latihan Analitis Posisi"),
        blocks =
          listOf(
            StudyBlock.Subheading("Susunan dan posisi"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Gambar garis kursi 1–5 (atau lingkaran). Tulis **kepastian** dulu (\"A di kursi 2\"), baru syarat relasi (bersebelahan, tepat di kiri, di antara).",
                  "\"Di antara\" tanpa kata *tepat* berarti tidak harus bersebelahan.",
                  "Coret kemungkinan yang gugur pada tabel orang × kursi.",
                ),
            ),
            StudyBlock.Subheading("Urutan dan peringkat"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Ubah setiap kalimat menjadi tanda **\">\"** (lebih tinggi/tua/berat/cepat). \"Y lebih pendek dari X\" sama dengan \"X > Y\".",
                  "Sambungkan rantai menjadi satu garis lalu baca peringkat yang diminta.",
                ),
            ),
            StudyBlock.Subheading("Jadwal"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Buat tabel hari (Senin–Jumat) × kegiatan. Isi dulu syarat hari pasti, lalu \"sebelum\", \"tepat sehari setelah\", \"tidak pada hari\".",
                  "\"Tepat sehari sebelum\" artinya berurutan, \"sebelum\" artinya bebas selama lebih awal.",
                ),
            ),
            StudyBlock.Subheading("Logika pernyataan"),
            StudyBlock.Table(
              headers = listOf("Pernyataan", "Ingkaran (Negasi)"),
              rows =
                listOf(
                  listOf("Semua A adalah B", "Ada A yang bukan B"),
                  listOf("Ada/beberapa A adalah B", "Tidak ada A yang B"),
                  listOf("P dan Q", "Tidak P atau tidak Q"),
                  listOf("P atau Q", "Tidak P dan tidak Q"),
                  listOf("Jika P maka Q", "P dan tidak Q"),
                ),
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Pernyataan ekuivalen dengan \"Jika P maka Q\" adalah **kontraposisi:** *Jika tidak Q maka tidak P*. Konvers (*Jika Q maka P*) dan invers (*Jika tidak P maka tidak Q*) **bukan** ekuivalen.",
                  "**Soal jujur–bohong:** coba kemungkinan \"A jujur\" dan periksa konsistensi semua pernyataan; hanya satu skenario yang cocok.",
                ),
            ),
            StudyBlock.Subheading("Distribusi dan kategori"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Buat kolom tim (atau kategori) dan pindahkan nama sesuai syarat: \"sama tim\" dan \"beda tim\". Mulai dari syarat yang menetapkan orang ke tim tertentu.",
                ),
            ),
            StudyBlock.Subheading("Rute dan jalur"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Tulis semua jalan sebagai daftar sambung. **Jarak terpendek:** jumlahkan tiap lintasan lalu bandingkan. **Banyak rute:** telusuri sistematis tanpa mengulang kota.",
                ),
            ),
            StudyBlock.Subheading("Memperkuat atau memperlemah argumen"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Temukan pola: **bukti → kesimpulan**.",
                  "**Memperlemah:** penyebab lain, sampel tidak mewakili, bukti yang menyingkirkan hubungan.",
                  "**Memperkuat:** kelompok pembanding yang setara, menyingkirkan penyebab lain, mekanisme yang masuk akal.",
                  "**Pengecoh:** detail teknis yang tidak berhubungan dengan bukti–kesimpulan.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "tiu_2_3",
        numberBadge = "2.3",
        title = "Penalaran Induktif",
        summary = "Menarik kesimpulan tren & pola bahasa tanpa kata mutlak berlebihan",
        practiceShortcut = PracticeShortcut(SectionType.TIU, "Verbal - Penalaran Induktif", "Latihan Induktif (20)"),
        blocks =
          listOf(
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Induktif:** dari beberapa pengamatan menuju **kesimpulan umum atau prediksi**. Hasilnya berupa kecenderungan, bukan kepastian.",
                  "Pilih opsi yang **didukung data tanpa melebih-lebihkan**: \"cenderung\", \"kemungkinan besar\", \"sebagian besar\".",
                  "**Waspadai:** kata mutlak (*pasti, selalu, semua*), sampel kecil atau tidak mewakili, mengira korelasi sebagai sebab pasti.",
                  "**Prediksi tren:** hitung selisih antartahun lalu teruskan pola.",
                  "**Pola bahasa:** temukan aturan dari contoh (*me- + s → meny-*).",
                ),
            ),
          ),
      ),
      StudySection(
        id = "tiu_2_4",
        numberBadge = "2.4",
        title = "Numerik",
        summary = "Berhitung cepat, hafalan kuadrat/kubik, 9 langkah deret, kecukupan data & rumus",
        practiceShortcut = PracticeShortcut(SectionType.TIU, "Numerik - Perbandingan Kuantitatif (Kecukupan Data - Aljabar)", "Latihan Kecukupan Data"),
        blocks =
          listOf(
            StudyBlock.Subheading("Berhitung"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Pecahan:** tambah/kurang samakan penyebut; kali: pembilang × pembilang, penyebut × penyebut; bagi: kali kebalikan. Selalu sederhanakan.",
                  "**Perkalian setara:** a × b = (a × k) × (b ÷ k) = (a ÷ k) × (b × k). Satu faktor dikali k, faktor lain dibagi k.",
                  "**Pembagian setara:** a ÷ b = (a × k) ÷ (b × k) = (a ÷ k) ÷ (b ÷ k). Pembilang dan penyebut diperlakukan sama.",
                  "**Trik:** (100 − x)(100 + x) = 10.000 − x². a² − b² = (a − b)(a + b). Bilangan berakhir 5: 35² = 3×4 | 25 = **1225**.",
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Jembatan Keledai Berhitung Setara",
              body = "**Perkalian setara:** satu faktor dikali k, faktor lainnya dibagi k (hasil kali tetap). **Pembagian setara:** pembilang dan penyebut sama-sama dikali atau dibagi k (hasil bagi tetap).",
            ),
            StudyBlock.Subheading("Hafalan wajib"),
            StudyBlock.Table(
              headers = listOf("n", "n²", "n³", "n² (11–20)"),
              compactColumns = true,
              rows =
                listOf(
                  listOf("1 / 11", "1", "1", "121"),
                  listOf("2 / 12", "4", "8", "144"),
                  listOf("3 / 13", "9", "27", "169"),
                  listOf("4 / 14", "16", "64", "196"),
                  listOf("5 / 15", "25", "125", "225"),
                  listOf("6 / 16", "36", "216", "256"),
                  listOf("7 / 17", "49", "343", "289"),
                  listOf("8 / 18", "64", "512", "324"),
                  listOf("9 / 19", "81", "729", "361"),
                  listOf("10 / 20", "100", "1000", "400"),
                ),
            ),
            StudyBlock.Subheading("Deret angka: urutan pemeriksaan"),
            StudyBlock.Table(
              headers = listOf("No", "Cek", "Ciri"),
              rows =
                listOf(
                  listOf("1", "Selisih tetap (1 tower)", "+d berulang"),
                  listOf("2", "Rasio tetap", "×r berulang"),
                  listOf("3", "Selisih bertingkat (2 tower)", "selisih membentuk deret aritmetika"),
                  listOf("4", "Selisih tingkat tiga (3 tower)", "selisih dari selisih dari selisih tetap"),
                  listOf("5", "Dua deret berselang-seling (\"hijab\")", "suku ganjil dan genap punya pola sendiri"),
                  listOf("6", "Siklus operasi (\"template\")", "contoh +a, ×2, −c berulang"),
                  listOf("7", "Campuran", "ganjil geometri, genap aritmetika"),
                  listOf("8", "Fibonacci", "suku = dua suku sebelumnya (kadang + k)"),
                  listOf("9", "Kuadrat/kubik", "1,4,9,16; 1,8,27,64"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.CATATAN_PENTING,
              title = "Catatan Penting",
              body = "Istilah \"hijab\" dan \"template\" dalam kisi-kisi dipakai di sumber bimbel dan definisinya tidak baku. Bank soal ini menafsirkannya seperti tabel di atas; selalu periksa semua pola tersebut.",
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Matriks deret:** cari rumus tiap baris dari baris yang lengkap (a+b, a×b, 2a+b, a×b−a, a²+b), terapkan ke baris terakhir.",
                  "**Pola bilangan tabel:** kolom Z = f(X, Y). Uji pada baris pertama dan kedua sebelum menghitung baris terakhir.",
                ),
            ),
            StudyBlock.Subheading("Kecukupan data (perbandingan kuantitatif)"),
            StudyBlock.Table(
              headers = listOf("Opsi", "Arti"),
              rows =
                listOf(
                  listOf("A", "(1) saja cukup, (2) saja tidak"),
                  listOf("B", "(2) saja cukup, (1) saja tidak"),
                  listOf("C", "Bersama-sama cukup, satu saja tidak"),
                  listOf("D", "(1) saja cukup **atau** (2) saja cukup"),
                  listOf("E", "Keduanya tidak cukup"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Langkah 1 – 2 – 12 – Putus",
              body = "Uji (1) saja → uji (2) saja → uji keduanya → pilih huruf sesuai tabel. **Cukup** berarti jawabannya **satu nilai pasti** (bukan harus dihitung sampai akhir).",
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Aljabar (dua variabel):** satu persamaan hanya cukup bila bentuk yang ditanya **sebanding** dengan sisi kiri persamaan itu. Dua persamaan yang tidak sebanding cukup untuk menentukan x dan y. Dua persamaan yang sebanding sama saja dengan satu persamaan.",
                  "**Bilangan:** tulis himpunan nilai yang memenuhi tiap pernyataan, lalu lihat apakah jawaban pertanyaan sama untuk semua nilai.",
                  "**Soal cerita:** ubah kalimat menjadi persamaan, lalu uji seperti aljabar.",
                  "Jangan menghitung nilai bila cukup memastikan bisa dihitung.",
                ),
            ),
            StudyBlock.Subheading("Soal cerita: tabel pernyataan, kombinasi & optimal"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Tabel pernyataan:** hitung satu kali nilai yang dibutuhkan (total, selisih, tertinggi/terendah), lalu periksa tiap pernyataan benar atau salah; pilih kombinasi nomor yang benar.",
                  "**Kombinasi pernyataan:** jumlahkan kemungkinan kombinasi sampai sesuai total; yakinkan tidak ada kombinasi lain yang sama.",
                  "**Kombinasi optimal:** coret kombinasi yang melebihi anggaran, bandingkan total manfaat; periksa juga kombinasi kecil yang pas anggaran.",
                  "Tulis hasil sementara di tepi soal agar tidak menghitung dua kali.",
                ),
            ),
            StudyBlock.Subheading("Rumus pendukung (dasar yang masih sering dipakai)"),
            StudyBlock.Table(
              headers = listOf("Topik", "Rumus Cepat"),
              rows =
                listOf(
                  listOf("Persentase", "10% = geser koma; 25% = bagi 4; 50% = bagi 2"),
                  listOf("Diskon bertingkat", "Kalikan faktor sisa (20% lalu 25% → 0,8 × 0,75)"),
                  listOf("Kecepatan", "s = v × t; rata-rata pergi-pulang = 2v₁v₂ ÷ (v₁ + v₂)"),
                  listOf("Kerja bersama", "t = (x × y) ÷ (x + y)"),
                  listOf("Himpunan", "n(A∪B) = n(A) + n(B) − n(A∩B)"),
                  listOf("Peluang", "kejadian diinginkan ÷ semua kemungkinan"),
                ),
            ),
          ),
      ),
      StudySection(
        id = "tiu_2_5",
        numberBadge = "2.5",
        title = "Figural (Simbol)",
        summary = "Siklus panah, segitiga, setengah hitam, tingkat isi & matriks 3×3",
        practiceShortcut = PracticeShortcut(SectionType.TIU, "Figural - Serial Gambar", "Latihan Figural Serial (30)"),
        blocks =
          listOf(
            StudyBlock.Subheading("Siklus yang harus dihafal"),
            StudyBlock.Table(
              headers = listOf("Pola", "Urutan Searah Jarum Jam"),
              rows =
                listOf(
                  listOf("Panah (45° per langkah)", "↑ ↗ → ↘ ↓ ↙ ← ↖"),
                  listOf("Segitiga (90° per langkah)", "▲ ▶ ▼ ◀"),
                  listOf("Setengah hitam", "◐ ◓ ◑ ◒"),
                  listOf("Tingkat isi", "○ ◔ ◑ ◕ ●"),
                ),
            ),
            StudyBlock.Paragraph("Keterangan setengah hitam: ◐ (kiri) → ◓ (atas) → ◑ (kanan) → ◒ (bawah)."),
            StudyBlock.BulletList(
              items =
                listOf(
                  "Cek tiga hal: **putaran, isi/warna, jumlah atau bentuk**.",
                  "**Serial:** bisa memuat dua pola sekaligus (misalnya panah berputar dan bentuk bergantian).",
                  "**Analogi:** temukan perubahan dari pasangan pertama (putar, ganti warna, tambah jumlah) lalu terapkan persis ke pasangan kedua.",
                  "**Matriks 3×3:** periksa baris dan kolom; pola umum: kotak latin (tiap baris/kolom tiga simbol berbeda), putaran bertambah, jumlah bertambah, penjumlahan kolom 1 dan 2 menjadi kolom 3.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "tiu_2_6",
        numberBadge = "2.6",
        title = "Daftar Periksa TIU (H-7)",
        summary = "Checklist penguasaan silogisme, ingkaran, kuadrat/kubik, deret & figural",
        blocks =
          listOf(
            StudyBlock.Checklist(
              items =
                listOf(
                  ChecklistItem("tiu_1", "Hafal 9 bentuk silogisme valid dan 2 jebakan terbesar."),
                  ChecklistItem("tiu_2", "Hafal tabel ingkaran dan kontraposisi."),
                  ChecklistItem("tiu_3", "Hafal kuadrat 1–20 dan kubik 1–10."),
                  ChecklistItem("tiu_4", "Latihan 20 soal kecukupan data dalam 30 menit."),
                  ChecklistItem("tiu_5", "Latihan 15 soal deret dan 15 soal figural dalam 20 menit."),
                ),
            ),
          ),
      ),
    )
}
