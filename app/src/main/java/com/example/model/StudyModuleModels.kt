package com.example.model

enum class ModuleSubtesTab(
  val code: String,
  val label: String,
  val title: String,
  val subtitle: String,
) {
  PETA_SKD(
    code = "PETA",
    label = "Peta SKD",
    title = "Bab 0 — Peta SKD 2026 & Strategi CAT",
    subtitle = "Struktur 110 soal, kisi-kisi terbaru, manajemen waktu & metode TAPIS",
  ),
  TWK(
    code = "TWK",
    label = "TWK",
    title = "Bab 1 — Tes Wawasan Kebangsaan",
    subtitle = "30 soal · Nilai maks 150 · Passing grade 65 (min. 13 benar)",
  ),
  TIU(
    code = "TIU",
    label = "TIU",
    title = "Bab 2 — Tes Intelegensia Umum",
    subtitle = "35 soal · Nilai maks 175 · Passing grade 80 (min. 16 benar)",
  ),
  TKP(
    code = "TKP",
    label = "TKP",
    title = "Bab 3 — Tes Karakteristik Pribadi",
    subtitle = "45 soal · Nilai maks 225 · Passing grade 166 (skor 1–5 per opsi)",
  ),
  JADWAL_30(
    code = "JADWAL",
    label = "Rencana",
    title = "Bab 4 & 5 — Rencana Belajar 30 Hari",
    subtitle = "Jadwal mingguan, pola harian 90–120 menit & cara memakai bank soal",
  ),
}

enum class CalloutKind {
  JEMBATAN_KELEDAI,
  CATATAN_PENTING,
  LAMPU_MERAH,
}

sealed interface StudyBlock {
  data class Subheading(val text: String) : StudyBlock

  data class Paragraph(val text: String) : StudyBlock

  data class BulletList(
    val items: List<String>,
    val numbered: Boolean = false,
  ) : StudyBlock

  data class Callout(
    val kind: CalloutKind,
    val title: String,
    val body: String,
  ) : StudyBlock

  data class Table(
    val headers: List<String>,
    val rows: List<List<String>>,
    val compactColumns: Boolean = false,
  ) : StudyBlock

  data class Checklist(
    val items: List<ChecklistItem>,
  ) : StudyBlock
}

data class ChecklistItem(
  val id: String,
  val label: String,
)

data class PracticeShortcut(
  val section: SectionType,
  val subtopic: String? = null,
  val buttonLabel: String,
)

data class StudySection(
  val id: String,
  val numberBadge: String,
  val title: String,
  val summary: String,
  val blocks: List<StudyBlock>,
  val practiceShortcut: PracticeShortcut? = null,
)
