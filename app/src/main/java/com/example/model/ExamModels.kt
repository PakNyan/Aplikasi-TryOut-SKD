package com.example.model

enum class SectionType(
  val code: String,
  val fullName: String,
  val passingGrade: Int,
  val officialTryoutCount: Int,
  val maxTryoutScore: Int,
) {
  TWK(
    code = "TWK",
    fullName = "Tes Wawasan Kebangsaan",
    passingGrade = 65,
    officialTryoutCount = 30,
    maxTryoutScore = 150,
  ),
  TIU(
    code = "TIU",
    fullName = "Tes Intelegensia Umum",
    passingGrade = 80,
    officialTryoutCount = 35,
    maxTryoutScore = 175,
  ),
  TKP(
    code = "TKP",
    fullName = "Tes Karakteristik Pribadi",
    passingGrade = 166,
    officialTryoutCount = 45,
    maxTryoutScore = 225,
  );

  companion object {
    fun fromCode(code: String): SectionType =
      entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: TWK
  }
}

enum class ExamMode(val code: String, val label: String) {
  TRYOUT_SKD("TRYOUT_SKD", "Tryout SKD Resmi (110 Soal)"),
  SECTION_TWK("SECTION_TWK", "Latihan Fokus TWK"),
  SECTION_TIU("SECTION_TIU", "Latihan Fokus TIU"),
  SECTION_TKP("SECTION_TKP", "Latihan Fokus TKP"),
  SUBTOPIC_DRILL("SUBTOPIC_DRILL", "Latihan Subtopik");

  companion object {
    fun fromCode(code: String): ExamMode =
      entries.firstOrNull { it.code == code } ?: TRYOUT_SKD
  }
}

enum class ThemeMode(val code: String, val label: String) {
  SYSTEM("SYSTEM", "Ikuti Sistem"),
  LIGHT("LIGHT", "Mode Terang"),
  DARK("DARK", "Mode Malam");

  companion object {
    fun fromCode(code: String?): ThemeMode =
      entries.firstOrNull { it.code == code } ?: LIGHT
  }
}

data class StrategyBlock(
  val heading: String,
  val body: String,
)

data class Question(
  val id: String,
  val section: SectionType,
  val number: Int,
  val subtopic: String,
  val stem: String,
  val options: Map<String, String>,
  val passage: String? = null,
  val correctKey: String? = null,
  val tkpScores: Map<String, Int>? = null,
  val explanation: String,
) {
  val isFigural: Boolean
    get() = subtopic.startsWith("Figural", ignoreCase = true)

  fun scoreForOption(option: String?): Int {
    if (option.isNullOrBlank()) return 0
    return when (section) {
      SectionType.TWK, SectionType.TIU -> if (option == correctKey) 5 else 0
      SectionType.TKP -> tkpScores?.get(option) ?: 0
    }
  }

  val maxQuestionScore: Int
    get() = 5
}

data class QuestionBank(
  val version: String,
  val questions: List<Question>,
  val strategies: Map<SectionType, List<StrategyBlock>>,
) {
  val questionById: Map<String, Question> = questions.associateBy { it.id }

  fun subtopicsFor(section: SectionType): List<Pair<String, Int>> {
    return questions
      .filter { it.section == section }
      .groupBy { it.subtopic }
      .map { (sub, list) -> sub to list.size }
  }
}

data class SubtopicAnalysis(
  val section: SectionType,
  val subtopic: String,
  val totalQuestions: Int,
  val answeredCount: Int,
  val correctCount: Int,
  val scoreEarned: Int,
  val maxScore: Int,
) {
  val scorePercentage: Float
    get() = if (maxScore > 0) (scoreEarned.toFloat() / maxScore.toFloat()).coerceIn(0f, 1f) else 0f

  val avgTkpPoints: Float
    get() = if (totalQuestions > 0) scoreEarned.toFloat() / totalQuestions.toFloat() else 0f
}

data class ExamResultSummary(
  val sessionId: Long,
  val title: String,
  val mode: ExamMode,
  val isOfficialPassingChecked: Boolean,
  val passedOverall: Boolean,
  val twkScore: Int,
  val twkMax: Int,
  val twkPassed: Boolean,
  val tiuScore: Int,
  val tiuMax: Int,
  val tiuPassed: Boolean,
  val tkpScore: Int,
  val tkpMax: Int,
  val tkpPassed: Boolean,
  val totalScore: Int,
  val totalMax: Int,
  val totalPassed: Boolean,
  val answeredCount: Int,
  val totalCount: Int,
  val durationUsedSeconds: Int,
  val completedAtMillis: Long,
  val subtopicAnalyses: List<SubtopicAnalysis>,
)
