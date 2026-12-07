package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.QuestionBankLoader
import com.example.data.local.db.AppDatabase
import com.example.data.repository.ExamRepository
import com.example.model.SectionType
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  private lateinit var context: Context
  private lateinit var db: AppDatabase
  private lateinit var repository: ExamRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    repository = ExamRepository(QuestionBankLoader(context), db.examDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name matches Simulasi CAT`() {
    val appName = context.getString(R.string.app_name)
    assertEquals("Simulasi CAT", appName)
  }

  @Test
  fun `question bank loads all 1100 questions and strategies`() = runTest {
    val bank = repository.getQuestionBank()
    assertEquals("SKD_CASN_2026_V2", bank.version)
    assertEquals(1100, bank.questions.size)
    assertEquals(300, bank.questions.count { it.section == SectionType.TWK })
    assertEquals(350, bank.questions.count { it.section == SectionType.TIU })
    assertEquals(450, bank.questions.count { it.section == SectionType.TKP })
    assertEquals(5, bank.subtopicsFor(SectionType.TWK).size)
    assertEquals(32, bank.subtopicsFor(SectionType.TIU).size)
    assertEquals(6, bank.subtopicsFor(SectionType.TKP).size)
    assertTrue(bank.strategies[SectionType.TWK].orEmpty().isNotEmpty())
    assertTrue(bank.strategies[SectionType.TIU].orEmpty().isNotEmpty())
    assertTrue(bank.strategies[SectionType.TKP].orEmpty().isNotEmpty())
  }

  @Test
  fun `tryout auto-save and subtopic scoring works accurately`() = runTest {
    val bank = repository.getQuestionBank()
    val sessionId = repository.createOfficialTryoutSession("Tryout Test")
    val session = repository.getSessionOnce(sessionId)
    assertNotNull(session)
    requireNotNull(session)
    assertEquals(110, session.questionIds.size)
    assertEquals(6000, session.totalDurationSeconds)

    val questions = session.questionIds.mapNotNull { bank.questionById[it] }
    assertEquals(30, questions.count { it.section == SectionType.TWK })
    assertEquals(35, questions.count { it.section == SectionType.TIU })
    assertEquals(45, questions.count { it.section == SectionType.TKP })

    // Answer every question with maximum points
    questions.forEach { q ->
      val bestOption =
        if (q.section == SectionType.TKP) {
          q.tkpScores?.maxByOrNull { it.value }?.key ?: "A"
        } else {
          q.correctKey ?: "A"
        }
      repository.saveAnswer(
        sessionId = sessionId,
        questionId = q.id,
        selectedOption = bestOption,
        isFlagged = q.id == questions.first().id,
      )
    }
    repository.updateSessionProgress(sessionId = sessionId, currentIndex = 12, remainingSeconds = 4200)

    val savedSession = repository.getSessionOnce(sessionId)!!
    assertEquals(12, savedSession.currentIndex)
    assertEquals(4200, savedSession.remainingSeconds)

    val result = repository.finishSession(sessionId, remainingSeconds = 4200)!!
    assertTrue(result.passedOverall)
    assertEquals(150, result.twkScore)
    assertEquals(175, result.tiuScore)
    assertEquals(225, result.tkpScore)
    assertEquals(550, result.totalScore)
    assertTrue(result.subtopicAnalyses.isNotEmpty())
    assertTrue(result.subtopicAnalyses.all { it.scorePercentage == 1f })
  }

  @Test
  fun `untimed tryout and section practice store zero duration limit and track elapsed time`() =
    runTest {
      val tryoutId = repository.createOfficialTryoutSession("Tryout Santai", isUntimed = true)
      val tryoutSession = repository.getSessionOnce(tryoutId)!!
      assertTrue(tryoutSession.isUntimed)
      assertEquals(0, tryoutSession.totalDurationSeconds)
      assertEquals(0, tryoutSession.remainingSeconds)
      assertEquals(110, tryoutSession.questionIds.size)

      val sectionId =
        repository.createSectionPracticeSession(
          section = SectionType.TIU,
          questionCount = 15,
          isUntimed = true,
        )
      val sectionSession = repository.getSessionOnce(sectionId)!!
      assertTrue(sectionSession.isUntimed)
      assertEquals(15, sectionSession.questionIds.size)

      val result = repository.finishSession(sectionId, remainingSeconds = 542)!!
      assertEquals(542, result.durationUsedSeconds)
    }
}
