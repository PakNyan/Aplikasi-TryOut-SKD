package com.example.data.repository

import com.example.data.local.QuestionBankLoader
import com.example.data.local.db.ExamDao
import com.example.data.local.db.ExamSessionEntity
import com.example.data.local.db.SessionAnswerEntity
import com.example.model.ExamMode
import com.example.model.ExamResultSummary
import com.example.model.Question
import com.example.model.QuestionBank
import com.example.model.SectionType
import com.example.model.SubtopicAnalysis
import kotlinx.coroutines.flow.Flow
import kotlin.random.Random

class ExamRepository(
  private val loader: QuestionBankLoader,
  private val examDao: ExamDao,
) {
  suspend fun getQuestionBank(): QuestionBank = loader.loadBank()

  fun observeActiveSessions(): Flow<List<ExamSessionEntity>> = examDao.observeActiveSessions()

  fun observeCompletedSessions(): Flow<List<ExamSessionEntity>> = examDao.observeCompletedSessions()

  fun observeSession(sessionId: Long): Flow<ExamSessionEntity?> =
    examDao.observeSessionById(sessionId)

  fun observeAnswers(sessionId: Long): Flow<List<SessionAnswerEntity>> =
    examDao.observeAnswersForSession(sessionId)

  fun observeAllCompletedAnswers(): Flow<List<SessionAnswerEntity>> =
    examDao.observeAllCompletedAnswers()

  suspend fun getSessionOnce(sessionId: Long): ExamSessionEntity? =
    examDao.getSessionById(sessionId)

  suspend fun createOfficialTryoutSession(
    customTitle: String? = null,
    isUntimed: Boolean = false,
  ): Long {
    val bank = getQuestionBank()
    val selected = buildBalancedTryoutQuestions(bank)
    val now = System.currentTimeMillis()
    val baseTitle = customTitle ?: "Tryout SKD Resmi (110 Soal)"
    val title = if (isUntimed) "$baseTitle • Bebas Waktu" else baseTitle
    val durationSec = if (isUntimed) 0 else 100 * 60
    return examDao.insertSession(
      ExamSessionEntity(
        title = title,
        mode = ExamMode.TRYOUT_SKD.code,
        filterSection = null,
        filterSubtopic = null,
        questionIdsCsv = selected.joinToString(",") { it.id },
        currentIndex = 0,
        totalDurationSeconds = durationSec,
        remainingSeconds = if (isUntimed) 0 else durationSec,
        isCompleted = false,
        startedAtMillis = now,
        updatedAtMillis = now,
      )
    )
  }

  suspend fun createSectionPracticeSession(
    section: SectionType,
    questionCount: Int,
    isUntimed: Boolean = false,
  ): Long {
    val bank = getQuestionBank()
    val pool = bank.questions.filter { it.section == section }
    val picked =
      if (questionCount >= pool.size) {
        pool
      } else {
        buildBalancedSectionSample(pool, section, questionCount)
      }
    val now = System.currentTimeMillis()
    val durationSec =
      if (isUntimed) {
        0
      } else {
        when (section) {
          SectionType.TWK -> picked.size * 50
          SectionType.TIU -> picked.size * 55
          SectionType.TKP -> picked.size * 55
        }.coerceAtLeast(300)
      }

    val mode =
      when (section) {
        SectionType.TWK -> ExamMode.SECTION_TWK
        SectionType.TIU -> ExamMode.SECTION_TIU
        SectionType.TKP -> ExamMode.SECTION_TKP
      }
    val title =
      if (isUntimed) "Latihan ${section.code} (${picked.size} Soal) • Bebas Waktu"
      else "Latihan ${section.code} (${picked.size} Soal)"
    return examDao.insertSession(
      ExamSessionEntity(
        title = title,
        mode = mode.code,
        filterSection = section.code,
        filterSubtopic = null,
        questionIdsCsv = picked.joinToString(",") { it.id },
        currentIndex = 0,
        totalDurationSeconds = durationSec,
        remainingSeconds = if (isUntimed) 0 else durationSec,
        isCompleted = false,
        startedAtMillis = now,
        updatedAtMillis = now,
      )
    )
  }

  suspend fun createSubtopicSession(
    section: SectionType,
    subtopic: String,
    limitCount: Int? = null,
    isUntimed: Boolean = false,
  ): Long {
    val bank = getQuestionBank()
    val pool = bank.questions.filter { it.section == section && it.subtopic == subtopic }
    val picked =
      if (limitCount != null && limitCount < pool.size) {
        pool.shuffled().take(limitCount).sortedBy { it.number }
      } else {
        pool
      }
    val now = System.currentTimeMillis()
    val durationSec = if (isUntimed) 0 else (picked.size * 60).coerceAtLeast(180)
    val title =
      if (isUntimed) "$subtopic (${picked.size} Soal) • Bebas Waktu"
      else "$subtopic (${picked.size} Soal)"
    return examDao.insertSession(
      ExamSessionEntity(
        title = title,
        mode = ExamMode.SUBTOPIC_DRILL.code,
        filterSection = section.code,
        filterSubtopic = subtopic,
        questionIdsCsv = picked.joinToString(",") { it.id },
        currentIndex = 0,
        totalDurationSeconds = durationSec,
        remainingSeconds = if (isUntimed) 0 else durationSec,
        isCompleted = false,
        startedAtMillis = now,
        updatedAtMillis = now,
      )
    )
  }

  suspend fun saveAnswer(
    sessionId: Long,
    questionId: String,
    selectedOption: String?,
    isFlagged: Boolean,
  ) {
    examDao.upsertAnswer(
      SessionAnswerEntity(
        sessionId = sessionId,
        questionId = questionId,
        selectedOption = selectedOption,
        isFlagged = isFlagged,
        updatedAtMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun updateSessionProgress(
    sessionId: Long,
    currentIndex: Int,
    remainingSeconds: Int,
  ) {
    examDao.updateSessionProgress(
      sessionId = sessionId,
      currentIndex = currentIndex,
      remainingSeconds = remainingSeconds,
      updatedAtMillis = System.currentTimeMillis(),
    )
  }

  suspend fun finishSession(sessionId: Long, remainingSeconds: Int): ExamResultSummary? {
    val session = examDao.getSessionById(sessionId) ?: return null
    val bank = getQuestionBank()
    val answers = examDao.getAnswersForSessionOnce(sessionId).associateBy { it.questionId }
    val updatedSession = session.copy(remainingSeconds = remainingSeconds.coerceAtLeast(0))
    val summary = computeResultSummary(updatedSession, bank, answers)
    examDao.completeSession(
      sessionId = sessionId,
      remainingSeconds = remainingSeconds.coerceAtLeast(0),
      completedAtMillis = summary.completedAtMillis,
      twkScore = summary.twkScore,
      tiuScore = summary.tiuScore,
      tkpScore = summary.tkpScore,
      totalScore = summary.totalScore,
      passedOverall = summary.passedOverall,
    )
    return summary
  }

  suspend fun loadResultSummary(sessionId: Long): ExamResultSummary? {
    val session = examDao.getSessionById(sessionId) ?: return null
    val bank = getQuestionBank()
    val answers = examDao.getAnswersForSessionOnce(sessionId).associateBy { it.questionId }
    return computeResultSummary(session, bank, answers)
  }

  suspend fun deleteSession(sessionId: Long) {
    examDao.deleteSession(sessionId)
  }

  fun computeAggregateSubtopicAnalyses(
    bank: QuestionBank,
    completedSessions: List<ExamSessionEntity>,
    completedAnswers: List<SessionAnswerEntity>,
  ): List<SubtopicAnalysis> {
    if (completedSessions.isEmpty()) return emptyList()
    val answerLookup = completedAnswers.associateBy { it.sessionId to it.questionId }
    val acc = linkedMapOf<Pair<SectionType, String>, MutableList<Pair<Question, String?>>>()
    for (session in completedSessions) {
      for (qid in session.questionIds) {
        val q = bank.questionById[qid] ?: continue
        val ans = answerLookup[session.id to qid]?.selectedOption
        acc.getOrPut(q.section to q.subtopic) { mutableListOf() }.add(q to ans)
      }
    }
    return acc.map { (key, pairs) ->
      val (section, subtopic) = key
      var answered = 0
      var correct = 0
      var score = 0
      for ((q, opt) in pairs) {
        if (!opt.isNullOrBlank()) answered++
        val pts = q.scoreForOption(opt)
        score += pts
        if (section == SectionType.TKP) {
          if (pts == 5) correct++
        } else {
          if (pts == 5) correct++
        }
      }
      SubtopicAnalysis(
        section = section,
        subtopic = subtopic,
        totalQuestions = pairs.size,
        answeredCount = answered,
        correctCount = correct,
        scoreEarned = score,
        maxScore = pairs.size * 5,
      )
    }
  }

  fun computeResultSummary(
    session: ExamSessionEntity,
    bank: QuestionBank,
    answersByQuestionId: Map<String, SessionAnswerEntity>,
  ): ExamResultSummary {
    val questions = session.questionIds.mapNotNull { bank.questionById[it] }
    var twkScore = 0
    var twkCount = 0
    var tiuScore = 0
    var tiuCount = 0
    var tkpScore = 0
    var tkpCount = 0
    var answeredCount = 0

    val grouped = linkedMapOf<Pair<SectionType, String>, MutableList<Question>>()

    for (q in questions) {
      val selected = answersByQuestionId[q.id]?.selectedOption
      if (!selected.isNullOrBlank()) answeredCount++
      val pts = q.scoreForOption(selected)
      when (q.section) {
        SectionType.TWK -> {
          twkScore += pts
          twkCount++
        }
        SectionType.TIU -> {
          tiuScore += pts
          tiuCount++
        }
        SectionType.TKP -> {
          tkpScore += pts
          tkpCount++
        }
      }
      grouped.getOrPut(q.section to q.subtopic) { mutableListOf() }.add(q)
    }

    val subtopicAnalyses =
      grouped.map { (key, qs) ->
        val (section, subtopic) = key
        var subAnswered = 0
        var subCorrect = 0
        var subScore = 0
        for (q in qs) {
          val selected = answersByQuestionId[q.id]?.selectedOption
          if (!selected.isNullOrBlank()) subAnswered++
          val pts = q.scoreForOption(selected)
          subScore += pts
          if (pts == 5) subCorrect++
        }
        SubtopicAnalysis(
          section = section,
          subtopic = subtopic,
          totalQuestions = qs.size,
          answeredCount = subAnswered,
          correctCount = subCorrect,
          scoreEarned = subScore,
          maxScore = qs.size * 5,
        )
      }

    val mode = ExamMode.fromCode(session.mode)
    val isOfficial = mode == ExamMode.TRYOUT_SKD
    val twkMax = twkCount * 5
    val tiuMax = tiuCount * 5
    val tkpMax = tkpCount * 5
    val totalScore = twkScore + tiuScore + tkpScore
    val totalMax = twkMax + tiuMax + tkpMax

    val twkPassed =
      if (isOfficial) twkScore >= SectionType.TWK.passingGrade
      else if (twkMax > 0) twkScore * 100 >= twkMax * 65 else true
    val tiuPassed =
      if (isOfficial) tiuScore >= SectionType.TIU.passingGrade
      else if (tiuMax > 0) tiuScore * 100 >= tiuMax * 65 else true
    val tkpPassed =
      if (isOfficial) tkpScore >= SectionType.TKP.passingGrade
      else if (tkpMax > 0) tkpScore * 100 >= tkpMax * 74 else true
    val totalPassed =
      if (isOfficial) {
        twkPassed && tiuPassed && tkpPassed && totalScore >= 311
      } else {
        twkPassed && tiuPassed && tkpPassed
      }

    val completedAt = session.completedAtMillis ?: System.currentTimeMillis()
    val durationUsed =
      if (session.isUntimed) session.remainingSeconds.coerceAtLeast(0)
      else (session.totalDurationSeconds - session.remainingSeconds).coerceAtLeast(0)

    return ExamResultSummary(
      sessionId = session.id,
      title = session.title,
      mode = mode,
      isOfficialPassingChecked = isOfficial,
      passedOverall = totalPassed,
      twkScore = twkScore,
      twkMax = twkMax,
      twkPassed = twkPassed,
      tiuScore = tiuScore,
      tiuMax = tiuMax,
      tiuPassed = tiuPassed,
      tkpScore = tkpScore,
      tkpMax = tkpMax,
      tkpPassed = tkpPassed,
      totalScore = totalScore,
      totalMax = totalMax,
      totalPassed = totalPassed,
      answeredCount = answeredCount,
      totalCount = questions.size,
      durationUsedSeconds = durationUsed,
      completedAtMillis = completedAt,
      subtopicAnalyses = subtopicAnalyses,
    )
  }

  private fun buildBalancedTryoutQuestions(bank: QuestionBank): List<Question> {
    val rng = Random(System.currentTimeMillis())

    // TWK: 30 questions -> 6 from each of the 5 subtopics
    val twkSelected =
      bank.questions
        .filter { it.section == SectionType.TWK }
        .groupBy { it.subtopic }
        .values
        .flatMap { it.shuffled(rng).take(6) }
        .sortedBy { it.number }

    // TIU: 35 questions proportional to the 350-question 2026 bank (12 Verbal, 14 Numerik, 9 Figural)
    val tiuAll = bank.questions.filter { it.section == SectionType.TIU }
    val tiuSelected = buildBalancedTiu35(tiuAll, rng)

    // TKP: 45 questions -> 6 subtopics (3 get 8, 3 get 7 = 45)
    val tkpSubs = bank.questions.filter { it.section == SectionType.TKP }.groupBy { it.subtopic }
    val subKeysShuffled = tkpSubs.keys.shuffled(rng)
    val tkpSelected =
      subKeysShuffled
        .flatMapIndexed { idx, sub ->
          val takeCount = if (idx < 3) 8 else 7
          tkpSubs[sub].orEmpty().shuffled(rng).take(takeCount)
        }
        .sortedBy { it.number }

    return twkSelected + tiuSelected + tkpSelected
  }

  private fun buildBalancedTiu35(tiuAll: List<Question>, rng: Random): List<Question> {
    val bySub = tiuAll.groupBy { it.subtopic }
    val picked = mutableListOf<Question>()

    fun takeExact(subtopic: String, count: Int) {
      picked.addAll(bySub[subtopic].orEmpty().shuffled(rng).take(count))
    }

    fun pickOneFromDistinctSubs(subtopics: List<String>, totalCount: Int) {
      subtopics.shuffled(rng).take(totalCount).forEach { sub ->
        bySub[sub]?.shuffled(rng)?.firstOrNull()?.let { picked.add(it) }
      }
    }

    // 1. Verbal (12): 4 Silogisme + 6 Analitis + 2 Penalaran Induktif
    val silogismeSubs = bySub.keys.filter { it.startsWith("Verbal - Silogisme") }
    silogismeSubs.forEach { sub ->
      bySub[sub]?.shuffled(rng)?.firstOrNull()?.let { picked.add(it) }
    }
    bySub["Verbal - Silogisme 2 Premis Narasi"]?.let { list ->
      val usedIds = picked.map { it.id }.toSet()
      list.filterNot { it.id in usedIds }.shuffled(rng).firstOrNull()?.let { picked.add(it) }
    }

    val analitisSubs = bySub.keys.filter { it.startsWith("Verbal - Analitis") }
    pickOneFromDistinctSubs(analitisSubs, 6)
    takeExact("Verbal - Penalaran Induktif", 2)

    // 2. Numerik (14): 3 Berhitung + 4 Deret + 3 Kecukupan Data + 4 Soal Cerita
    val berhitungSubs = bySub.keys.filter { it.startsWith("Numerik - Berhitung") }
    berhitungSubs.forEach { takeExact(it, 1) }

    val deretSubs = bySub.keys.filter { it.startsWith("Numerik - Deret Angka") }
    pickOneFromDistinctSubs(deretSubs, 4)

    val kecukupanSubs = bySub.keys.filter { it.startsWith("Numerik - Perbandingan Kuantitatif") }
    kecukupanSubs.forEach { takeExact(it, 1) }

    val ceritaSubs = bySub.keys.filter { it.startsWith("Numerik - Soal Cerita") }
    ceritaSubs.forEach { takeExact(it, 1) }
    bySub["Numerik - Soal Cerita (Tabel Pernyataan)"]?.let { list ->
      val usedIds = picked.map { it.id }.toSet()
      list.filterNot { it.id in usedIds }.shuffled(rng).firstOrNull()?.let { picked.add(it) }
    }

    // 3. Figural (9): 3 Serial + 3 Analogi + 3 Matriks
    takeExact("Figural - Serial Gambar", 3)
    takeExact("Figural - Analogi Gambar", 3)
    takeExact("Figural - Penalaran Matriks", 3)

    if (picked.size < 35) {
      val usedIds = picked.map { it.id }.toSet()
      picked.addAll(tiuAll.filterNot { it.id in usedIds }.shuffled(rng).take(35 - picked.size))
    }
    return picked.take(35).sortedBy { it.number }
  }

  private fun buildBalancedSectionSample(
    pool: List<Question>,
    section: SectionType,
    count: Int,
  ): List<Question> {
    val rng = Random(System.currentTimeMillis())
    if (section == SectionType.TIU && count == SectionType.TIU.officialTryoutCount) {
      return buildBalancedTiu35(pool, rng)
    }
    val bySub = pool.groupBy { it.subtopic }
    val perSub = (count / bySub.size).coerceAtLeast(1)
    val picked = mutableListOf<Question>()
    for ((_, list) in bySub.entries.shuffled(rng)) {
      if (picked.size >= count) break
      picked.addAll(list.shuffled(rng).take(perSub))
    }
    if (picked.size < count) {
      val usedIds = picked.map { it.id }.toSet()
      picked.addAll(pool.filterNot { it.id in usedIds }.shuffled(rng).take(count - picked.size))
    }
    return picked.take(count).sortedBy { it.number }
  }
}
