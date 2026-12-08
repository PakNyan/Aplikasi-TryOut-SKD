package com.example.data.local

import com.example.model.CalloutKind
import com.example.model.ChecklistItem
import com.example.model.PracticeShortcut
import com.example.model.SectionType
import com.example.model.StudyBlock
import com.example.model.StudySection

object TwkModuleData {
  val sections: List<StudySection> =
    listOf(
      StudySection(
        id = "twk_1_1",
        numberBadge = "1.1",
        title = "Nasionalisme",
        summary = "Garis waktu 1905–1961, perlawanan daerah, Wawasan Nusantara & Politik Etis",
        practiceShortcut = PracticeShortcut(SectionType.TWK, "Nasionalisme", "Latihan Soal Nasionalisme (60)"),
        blocks =
          listOf(
            StudyBlock.Subheading("Garis waktu pergerakan nasional (hafalkan urutan)"),
            StudyBlock.Table(
              headers = listOf("Tahun", "Peristiwa / Organisasi", "Kata Kunci"),
              rows =
                listOf(
                  listOf("1905", "Sarekat Dagang Islam (Samanhudi, Solo)", "Pedagang batik; jadi Sarekat Islam 1912 (HOS Tjokroaminoto)"),
                  listOf("1908", "Budi Utomo, 20 Mei", "Pelajar STOVIA (dr. Soetomo); Hari Kebangkitan Nasional"),
                  listOf("1912", "Indische Partij", "Tiga Serangkai: Douwes Dekker, Tjipto Mangunkusumo, Soewardi Suryaningrat; partai politik pertama menuntut merdeka"),
                  listOf("1912", "Muhammadiyah", "K.H. Ahmad Dahlan, Yogyakarta"),
                  listOf("1922", "Taman Siswa", "Ki Hajar Dewantara; Bapak Pendidikan Nasional"),
                  listOf("1925", "Perhimpunan Indonesia", "Pelajar di Belanda; memakai nama Indonesia"),
                  listOf("1926", "Kongres Pemuda I; Nahdlatul Ulama berdiri", "—"),
                  listOf("1927", "PNI", "Soekarno"),
                  listOf("1928", "Sumpah Pemuda, 28 Oktober", "Kongres Pemuda II; lagu Indonesia Raya (W.R. Supratman, biola)"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Jembatan Keledai 1905–1928",
              body = "**Seribu Budi Indah Menuju Taman Persatuan Kita Semua** (SDI – BU – IP – Muh – Taman Siswa – PI – Kongres – Sumpah).",
            ),
            StudyBlock.Subheading("Menuju dan sesudah proklamasi"),
            StudyBlock.Table(
              headers = listOf("Tanggal", "Peristiwa"),
              rows =
                listOf(
                  listOf("29 April 1945", "BPUPKI dibentuk"),
                  listOf("29 Mei–1 Juni 1945", "Sidang I BPUPKI membahas dasar negara; 1 Juni Soekarno berpidato tentang Pancasila (Hari Lahir Pancasila)"),
                  listOf("22 Juni 1945", "Piagam Jakarta (Panitia Sembilan)"),
                  listOf("7 Agustus 1945", "PPKI dibentuk; ketua Soekarno"),
                  listOf("16 Agustus 1945", "Peristiwa Rengasdengklok (golongan muda mendesak proklamasi)"),
                  listOf("17 Agustus 1945", "Proklamasi (hari Jumat); naskah diketik Sayuti Melik; bendera dijahit Fatmawati"),
                  listOf("18 Agustus 1945", "PPKI mengesahkan UUD 1945 dan memilih Presiden dan Wakil Presiden"),
                  listOf("10 November 1945", "Pertempuran Surabaya (Hari Pahlawan)"),
                  listOf("Desember 1945", "Pertempuran Ambarawa (Kol. Soedirman)"),
                  listOf("1946", "Bandung Lautan Api; Perjanjian Linggarjati (de facto Jawa, Madura, Sumatra)"),
                  listOf("1948", "Perjanjian Renville (kapal USS Renville)"),
                  listOf("1 Maret 1949", "Serangan Umum di Yogyakarta"),
                  listOf("1949", "Roem-Royen; KMB; pengakuan kedaulatan 27 Desember 1949"),
                  listOf("1950", "Indonesia masuk PBB"),
                  listOf("1955", "Konferensi Asia-Afrika, Bandung (Dasasila Bandung)"),
                  listOf("5 Juli 1959", "Dekrit Presiden: kembali ke UUD 1945, Konstituante dibubarkan"),
                  listOf("19 Desember 1961", "Trikora (pembebasan Irian Barat)"),
                ),
            ),
            StudyBlock.Subheading("Perlawanan daerah (cocokkan tokoh–tempat)"),
            StudyBlock.Table(
              headers = listOf("Tokoh", "Daerah / Perlawanan"),
              rows =
                listOf(
                  listOf("Sultan Hasanuddin", "Makassar; Perjanjian Bongaya (1667)"),
                  listOf("Pattimura", "Maluku (1817)"),
                  listOf("Pangeran Diponegoro", "Perang Jawa (1825–1830)"),
                  listOf("Tuanku Imam Bonjol", "Perang Padri, Sumatra Barat"),
                  listOf("Cut Nyak Dhien", "Aceh"),
                  listOf("Pangeran Antasari", "Perang Banjar, Kalimantan Selatan"),
                  listOf("Gajah Mada", "Sumpah Palapa, Majapahit (persatuan Nusantara)"),
                ),
            ),
            StudyBlock.Subheading("Konsep inti"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Wawasan Nusantara:** cara pandang yang mengutamakan persatuan dan kesatuan bangsa dan wilayah.",
                  "**Deklarasi Djuanda 13 Desember 1957:** laut antarpulau adalah satu kesatuan dengan daratan (konsep negara kepulauan).",
                  "**Politik Etis:** irigasi, edukasi, emigrasi; melahirkan kaum terpelajar.",
                  "**Nasionalisme sehat** menghargai bangsa lain; **chauvinisme** merasa bangsa sendiri paling unggul.",
                  "**Soal sikap:** pilih jawaban yang **menyatukan, terbuka, selektif terhadap budaya asing, dan membanggakan prestasi bangsa**.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "twk_1_2",
        numberBadge = "1.2",
        title = "Integritas",
        summary = "Suap/gratifikasi, 9 nilai anti korupsi KPK, BerAKHLAK & netralitas ASN",
        practiceShortcut = PracticeShortcut(SectionType.TWK, "Integritas", "Latihan Soal Integritas (60)"),
        blocks =
          listOf(
            StudyBlock.Subheading("Kata kunci dan istilah"),
            StudyBlock.Table(
              headers = listOf("Istilah", "Arti Singkat"),
              rows =
                listOf(
                  listOf("Suap", "Memberi sesuatu agar pejabat berbuat/tidak berbuat yang melanggar kewajibannya"),
                  listOf("Pemerasan", "Memaksa memberi dengan menyalahgunakan wewenang"),
                  listOf("Gratifikasi", "Pemberian dalam arti luas yang berhubungan dengan jabatan; lapor KPK paling lambat 30 hari kerja"),
                  listOf("Kolusi", "Kerja sama melawan hukum antarpenyelenggara negara atau dengan pihak lain"),
                  listOf("Nepotisme", "Mengutamakan keluarga/kerabat mengabaikan kompetensi"),
                  listOf("Benturan kepentingan", "Kepentingan pribadi bertentangan dengan tugas jabatan; ungkapkan dan mundur dari proses"),
                  listOf("LHKPN", "Laporan harta kekayaan penyelenggara negara ke KPK"),
                  listOf("WBK / WBBM", "Wilayah Bebas dari Korupsi / Wilayah Birokrasi Bersih dan Melayani"),
                  listOf("Sistem merit", "Pengelolaan ASN berdasarkan kualifikasi, kompetensi, kinerja secara adil"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "9 Nilai Anti Korupsi (KPK)",
              body = "**J-M-T, B-S-P, D-A-K** = **J**ujur, **M**andiri, **T**anggung jawab, **B**erani, **S**ederhana, **P**eduli, **D**isiplin, **A**dil, **K**erja keras. Kata yang BUKAN nilai: *kompetitif*.",
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Nilai BerAKHLAK (7)",
              body = "**Ber**orientasi pelayanan, **A**kuntabel, **K**ompeten, **H**armonis, **L**oyal, **A**daptif, **K**olaboratif. (*Ber-A-K-H-L-A-K*)",
            ),
            StudyBlock.Subheading("Pola jawaban soal integritas"),
            StudyBlock.Callout(
              kind = CalloutKind.CATATAN_PENTING,
              title = "Catatan Penting",
              body = "Pilih opsi yang: **menolak penyimpangan dengan sopan, menjelaskan aturan, melapor lewat jalur resmi**. Hindari: menerima \"tanda terima kasih\", ikut menutupi, menyebarkan tuduhan tanpa bukti, atau main hakim sendiri.",
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Netralitas ASN:** melayani semua warga tanpa membedakan pilihan politik; tidak berkampanye; tidak memakai fasilitas kantor untuk politik.",
                  "Rahasia jabatan dijaga sampai diumumkan resmi.",
                  "ASN korupsi yang berkekuatan hukum tetap: **pemberhentian tidak dengan hormat**.",
                  "Perintah atasan yang melanggar aturan: tolak dengan sopan dan jelaskan dasar aturannya.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "twk_1_3",
        numberBadge = "1.3",
        title = "Bela Negara",
        summary = "Pasal 27(3) & 30, UU 3/2002, CI-SA-YA-RE-MA, ancaman, Astagatra & ZEE",
        practiceShortcut = PracticeShortcut(SectionType.TWK, "Bela Negara", "Latihan Soal Bela Negara (60)"),
        blocks =
          listOf(
            StudyBlock.Subheading("Dasar hukum"),
            StudyBlock.Table(
              headers = listOf("Dasar", "Isi"),
              rows =
                listOf(
                  listOf("Pasal 27 ayat (3) UUD 1945", "Setiap warga negara berhak dan wajib ikut serta dalam pembelaan negara"),
                  listOf("Pasal 30 UUD 1945", "Hak dan kewajiban ikut pertahanan dan keamanan; ayat (2): TNI dan Polri kekuatan utama, rakyat kekuatan pendukung"),
                  listOf("UU 3/2002 tentang Pertahanan Negara", "Tujuan: menjaga kedaulatan, keutuhan wilayah NKRI, keselamatan bangsa"),
                  listOf("UU 23/2019 (PSDN)", "Komponen cadangan bersifat sukarela"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "5 Unsur Dasar Bela Negara",
              body = "**CI-SA-YA-RE-MA:** **Ci**nta tanah air, **Sa**dar berbangsa dan bernegara, **Ya**kin Pancasila ideologi, **Re**la berkorban, kemampuan awal bela negara (**Ma**mpu).",
            ),
            StudyBlock.Subheading("4 bentuk keikutsertaan (UU 3/2002 Pasal 9)"),
            StudyBlock.BulletList(
              numbered = true,
              items =
                listOf(
                  "Pendidikan kewarganegaraan.",
                  "Pelatihan dasar kemiliteran.",
                  "Pengabdian sebagai prajurit TNI.",
                  "**Pengabdian sesuai profesi** (jawaban untuk ASN, guru, tenaga IT, relawan bencana).",
                ),
            ),
            StudyBlock.Subheading("Jenis ancaman dan komponen pertahanan"),
            StudyBlock.Table(
              headers = listOf("Jenis Ancaman", "Contoh"),
              rows =
                listOf(
                  listOf("Militer", "Agresi, pelanggaran wilayah, spionase, sabotase, pemberontakan bersenjata, teror bersenjata"),
                  listOf("Nonmiliter", "Siber, ideologi, politik, ekonomi, sosial budaya, lingkungan, kesehatan, narkoba, hoaks"),
                  listOf("Hibrida", "Gabungan militer dan nonmiliter (siber, informasi, tekanan ekonomi)"),
                ),
            ),
            StudyBlock.Table(
              headers = listOf("Komponen", "Isi"),
              rows =
                listOf(
                  listOf("Utama", "TNI"),
                  listOf("Cadangan", "Warga negara terlatih (sukarela)"),
                  listOf("Pendukung", "Warga, SDA, SDB, sarana prasarana nasional"),
                ),
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Sishankamrata:** kerakyatan, kesemestaan, kewilayahan.",
                  "**Ketahanan nasional (Astagatra)** = Trigatra + Pancagatra. Trigatra: geografi, demografi, sumber kekayaan alam. Pancagatra: ideologi, politik, ekonomi, sosial budaya, hankam.",
                  "**Hari Bela Negara:** 19 Desember (PDRI 1948). **Hari Pahlawan:** 10 November.",
                  "**ZEE:** 200 mil laut dari garis pangkal. **ALKI:** alur laut kepulauan untuk pelayaran/penerbangan internasional.",
                  "**Politik luar negeri bebas aktif:** tidak memihak blok, aktif menjaga perdamaian dunia.",
                  "**Sikap bela negara situasional:** tidak menyebarkan hoaks, memverifikasi, melaporkan ke pihak berwenang, melayani jujur dan profesional, menjaga rahasia negara.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "twk_1_4",
        numberBadge = "1.4",
        title = "Empat Konsensus Negara",
        summary = "Pancasila, 21 pasal kunci UUD 1945, hierarki UU, NKRI & Bhinneka Tunggal Ika",
        practiceShortcut = PracticeShortcut(SectionType.TWK, "Empat Konsensus Negara", "Latihan Konsensus Negara (60)"),
        blocks =
          listOf(
            StudyBlock.Subheading("1) Pancasila"),
            StudyBlock.Table(
              headers = listOf("Sila", "Lambang", "Contoh Pengamalan"),
              rows =
                listOf(
                  listOf("1 Ketuhanan Yang Maha Esa", "Bintang", "Toleransi beragama, saling menghormati ibadah"),
                  listOf("2 Kemanusiaan yang Adil dan Beradab", "Rantai", "Tidak semena-mena, menolak diskriminasi"),
                  listOf("3 Persatuan Indonesia", "Pohon beringin", "Kepentingan bangsa di atas pribadi/golongan"),
                  listOf("4 Kerakyatan... Permusyawaratan/Perwakilan", "Kepala banteng", "Musyawarah, menerima keputusan bersama"),
                  listOf("5 Keadilan Sosial bagi Seluruh Rakyat Indonesia", "Padi dan kapas", "Pemerataan pembangunan, adil dalam layanan"),
                ),
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Garuda:** bulu sayap **17**, ekor **8**, pangkal ekor **19**, leher **45** = 17-8-1945. Perancang awal: Sultan Hamid II.",
                  "**Pancasila:** dasar negara, pandangan hidup, ideologi terbuka (nilai dasar tetap, penjabaran menyesuaikan zaman), sumber dari segala sumber hukum negara.",
                  "Rumusan final disahkan **18 Agustus 1945** (PPKI), **1 Juni** = Hari Lahir Pancasila.",
                ),
            ),
            StudyBlock.Subheading("2) UUD 1945 — pasal kunci (hafalkan dengan tabel)"),
            StudyBlock.Table(
              headers = listOf("Pasal", "Isi Pokok"),
              rows =
                listOf(
                  listOf("1(1)", "Negara Kesatuan berbentuk Republik"),
                  listOf("1(2)", "Kedaulatan di tangan rakyat"),
                  listOf("1(3)", "Negara hukum"),
                  listOf("2(1)", "MPR = anggota DPR + DPD (dipilih lewat pemilu)"),
                  listOf("3", "Wewenang MPR: ubah/tetapkan UUD, lantik Presiden dan Wapres"),
                  listOf("6A", "Presiden dan Wapres dipilih satu pasangan secara langsung"),
                  listOf("7", "Masa jabatan 5 tahun, dapat dipilih kembali satu kali"),
                  listOf("18", "Provinsi, kabupaten, kota; 18B pengakuan daerah khusus dan masyarakat hukum adat"),
                  listOf("20A", "Fungsi DPR: legislasi, anggaran, pengawasan"),
                  listOf("22E", "Pemilu luber jurdil; KPU nasional, tetap, mandiri"),
                  listOf("23E", "BPK memeriksa keuangan negara"),
                  listOf("24(2), 24C", "Kekuasaan kehakiman: MA dan badan peradilan + MK; MK menguji UU terhadap UUD dan memutus sengketa hasil pemilu"),
                  listOf("25A", "NKRI negara kepulauan"),
                  listOf("27(1)(2)(3)", "Kedudukan sama di hukum; pekerjaan dan penghidupan layak; bela negara"),
                  listOf("28A–28J", "Hak asasi manusia"),
                  listOf("29", "Ketuhanan YME; kebebasan beragama"),
                  listOf("30", "Pertahanan dan keamanan"),
                  listOf("31(2)", "Wajib belajar pendidikan dasar, dibiayai pemerintah"),
                  listOf("33(3)", "Bumi, air, kekayaan alam dikuasai negara untuk kemakmuran rakyat"),
                  listOf("34(1)", "Fakir miskin dan anak terlantar dipelihara negara"),
                  listOf("35 / 36 / 36A / 36B", "Bendera / bahasa negara / lambang negara / lagu kebangsaan"),
                  listOf("37(1), 37(5)", "Usul ubah UUD minimal 1/3 anggota MPR; bentuk NKRI tidak dapat diubah"),
                ),
            ),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Jembatan Keledai Pasal Pendek",
              body = "**27** hak warga, **28** HAM, **29** agama, **30** hankam, **31** pendidikan, **32** budaya, **33** ekonomi, **34** sosial.",
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "UUD 1945 diubah **4 kali (1999–2002)**. Lembaga baru: **MK, DPD, Komisi Yudisial**.",
                  "**Hierarki peraturan (UU 12/2011):** UUD 1945 → TAP MPR → UU/Perppu → PP → Perpres → Perda Provinsi → Perda Kabupaten/Kota. MN: **U-T-U-P-P-P-P**.",
                  "**MK** menguji UU terhadap UUD; **MA** menguji peraturan di bawah UU terhadap UU.",
                  "**Pembukaan UUD:** alinea 1 kemerdekaan hak segala bangsa; alinea 3 \"atas berkat rahmat Allah\"; alinea 4 tujuan negara, dasar negara.",
                  "Sistem pemerintahan **presidensial**.",
                ),
            ),
            StudyBlock.Subheading("3) NKRI dan 4) Bhinneka Tunggal Ika"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**NKRI negara kesatuan:** kedaulatan tidak terbagi; daerah memperoleh otonomi dari pusat. Otonomi bertujuan mendekatkan layanan dan mempercepat kesejahteraan **tanpa memisahkan diri**.",
                  "**Bhinneka Tunggal Ika:** kakawin **Sutasoma, Mpu Tantular**, lanjutan frasa **Tan Hana Dharma Mangrwa**; lambang negara diatur Pasal 36A.",
                  "**Tuntutan Reformasi 1998:** amandemen UUD, berantas KKN, supremasi hukum, otonomi daerah, **hapus dwifungsi ABRI**.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "twk_1_5",
        numberBadge = "1.5",
        title = "Bahasa Indonesia",
        summary = "Kata baku, luluh KPTS, kalimat efektif, tanda baca, kapital & paragraf",
        practiceShortcut = PracticeShortcut(SectionType.TWK, "Bahasa Indonesia", "Latihan Bahasa Indonesia (60)"),
        blocks =
          listOf(
            StudyBlock.Subheading("Kata baku (hafalkan pasangannya)"),
            StudyBlock.Table(
              headers = listOf("Baku", "Tidak Baku"),
              rows =
                listOf(
                  listOf("apotek, analisis, izin, nasihat", "apotik, analisa, ijin, nasehat"),
                  listOf("objek, risiko, silakan, kuitansi", "obyek, resiko, silahkan, kwitansi"),
                  listOf("atlet, sekadar, kaus, napas", "atlit, sekedar, kaos, nafas"),
                  listOf("aktivitas, kualitas, produktivitas", "aktifitas, kwalitas, produktifitas"),
                  listOf("hipotesis, sintesis, metode", "hipotesa, sintesa, metoda"),
                  listOf("praktik, jadwal, Jumat, antre", "praktek, jadual, Jum'at, antri"),
                  listOf("memengaruhi, menyukseskan, mengubah", "mempengaruhi, mensukseskan, merubah"),
                ),
            ),
            StudyBlock.Subheading("Luluh KPTS dan imbuhan"),
            StudyBlock.Callout(
              kind = CalloutKind.JEMBATAN_KELEDAI,
              title = "Jembatan Keledai: Luluh K-P-T-S",
              body = "Huruf awal **K-P-T-S** luluh setelah *me-/*pe-*: pengaruh → **memengaruhi**; sukses → **menyukseskan**; tulis → **menulis**; sapu → **menyapu**.",
            ),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**di-** awalan ditulis serangkai dengan kata kerja (*disimpan*); **di** kata depan dipisah (*di dalam, di antara*).",
                  "Gabungan kata berimbuhan awal dan akhir ditulis serangkai: **pertanggungjawaban**.",
                  "**se-** sebelum huruf kapital memakai tanda hubung: **se-Indonesia**.",
                  "Partikel **pun** dipisah (*siapa pun*), kecuali pada *meskipun, walaupun, bagaimanapun, kendatipun*.",
                  "**-ku, -mu, -nya** serangkai (*bukumu, mejaku*).",
                ),
            ),
            StudyBlock.Subheading("Kalimat efektif: hindari 5 kesalahan"),
            StudyBlock.Table(
              headers = listOf("Kesalahan", "Contoh Salah", "Perbaikan"),
              rows =
                listOf(
                  listOf("Pleonasme", "naik ke atas, mundur ke belakang, saling tolong-menolong satu sama lain", "naik, mundur, saling menolong"),
                  listOf("Jamak ganda", "para hadirin-hadirin, banyak warga-warga", "para hadirin, banyak warga"),
                  listOf("Subjek hilang", "Dalam rapat itu membahas anggaran.", "Rapat itu membahas anggaran."),
                  listOf("Kata mubazir", "adalah merupakan, agar supaya, sudah telah, hanya cuma", "pilih satu"),
                  listOf("Salah kata hubung", "yang mana, dimana", "tempat, yang"),
                ),
            ),
            StudyBlock.Subheading("Tanda baca dan huruf kapital"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Koma:** anak kalimat di **depan** diberi koma (*Jika hujan, rapat ditunda*); anak kalimat di **belakang** tanpa koma. Aposisi diapit dua koma. Sebelum dan sesudah **bahwa** tidak ada koma.",
                  "**Titik dua** tidak dipakai bila perincian menjadi pelengkap yang menutup kalimat (*Peserta wajib membawa KTP, pulpen, dan map*).",
                  "**Kutipan langsung:** Ibu berkata, \"Segera kerjakan.\" (koma sebelum, huruf kapital, titik di dalam tanda petik).",
                  "**Kapital:** nama geografi, nama hari dan bulan (*Senin, Agustus*), jabatan yang diikuti nama tempat (*Gubernur Jawa Barat*). Kata *hari* tidak kapital.",
                  "**Mata uang:** **Rp50.000,00** (tanpa titik setelah Rp, tanpa spasi).",
                  "**Gelar:** Dr. Rina Sari, M.Pd.",
                ),
            ),
            StudyBlock.Subheading("Paragraf dan makna"),
            StudyBlock.BulletList(
              items =
                listOf(
                  "**Deduktif:** ide pokok di awal. **Induktif:** ide pokok di akhir. **Campuran:** di awal dan akhir.",
                  "**Cara cepat ide pokok:** baca kalimat pertama dan terakhir.",
                  "**Denotatif** makna sebenarnya (*cincin emas*); **konotatif** kiasan (*anak emas*).",
                  "**Majas:** hiperbola (melebih-lebihkan), personifikasi (benda bernyawa), simile (seperti/bagai), metafora (perbandingan langsung), retoris (pertanyaan tanpa jawaban).",
                  "**Padanan:** upload = unggah, download = unduh. **Kata lugas** = langsung ke pokok.",
                  "Penghubung antarkalimat pertentangan: **namun**.",
                  "Kata **daripada** hanya untuk perbandingan.",
                  "**Konjungsi korelatif:** *baik … maupun, tidak hanya … tetapi juga*.",
                ),
            ),
          ),
      ),
      StudySection(
        id = "twk_1_6",
        numberBadge = "1.6",
        title = "Daftar Periksa TWK (H-7)",
        summary = "Checklist target hafalan & latihan situasional menjelang ujian",
        blocks =
          listOf(
            StudyBlock.Checklist(
              items =
                listOf(
                  ChecklistItem("twk_1", "Hafal garis waktu 1908–1959."),
                  ChecklistItem("twk_2", "Hafal 9 nilai anti korupsi dan BerAKHLAK."),
                  ChecklistItem("twk_3", "Hafal pasal kunci UUD (tabel 1.4)."),
                  ChecklistItem("twk_4", "Hafal 25 pasangan kata baku."),
                  ChecklistItem("twk_5", "Latihan 60 soal situasional integritas dan bela negara dalam 25 menit."),
                ),
            ),
          ),
      ),
    )
}
