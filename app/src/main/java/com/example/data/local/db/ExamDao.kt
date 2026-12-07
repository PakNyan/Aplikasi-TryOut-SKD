package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamDao {
  @Query("SELECT * FROM exam_sessions WHERE isCompleted = 0 ORDER BY updatedAtMillis DESC")
  fun observeActiveSessions(): Flow<List<ExamSessionEntity>>

  @Query("SELECT * FROM exam_sessions WHERE isCompleted = 1 ORDER BY completedAtMillis DESC")
  fun observeCompletedSessions(): Flow<List<ExamSessionEntity>>

  @Query("SELECT * FROM exam_sessions WHERE id = :sessionId LIMIT 1")
  fun observeSessionById(sessionId: Long): Flow<ExamSessionEntity?>

  @Query("SELECT * FROM exam_sessions WHERE id = :sessionId LIMIT 1")
  suspend fun getSessionById(sessionId: Long): ExamSessionEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSession(session: ExamSessionEntity): Long

  @Query(
    "UPDATE exam_sessions SET currentIndex = :currentIndex, remainingSeconds = :remainingSeconds, updatedAtMillis = :updatedAtMillis WHERE id = :sessionId"
  )
  suspend fun updateSessionProgress(
    sessionId: Long,
    currentIndex: Int,
    remainingSeconds: Int,
    updatedAtMillis: Long,
  )

  @Query(
    """
    UPDATE exam_sessions
    SET isCompleted = 1,
        remainingSeconds = :remainingSeconds,
        updatedAtMillis = :completedAtMillis,
        completedAtMillis = :completedAtMillis,
        twkScore = :twkScore,
        tiuScore = :tiuScore,
        tkpScore = :tkpScore,
        totalScore = :totalScore,
        passedOverall = :passedOverall
    WHERE id = :sessionId
    """
  )
  suspend fun completeSession(
    sessionId: Long,
    remainingSeconds: Int,
    completedAtMillis: Long,
    twkScore: Int,
    tiuScore: Int,
    tkpScore: Int,
    totalScore: Int,
    passedOverall: Boolean,
  )

  @Query("DELETE FROM exam_sessions WHERE id = :sessionId")
  suspend fun deleteSession(sessionId: Long)

  @Query("SELECT * FROM session_answers WHERE sessionId = :sessionId")
  fun observeAnswersForSession(sessionId: Long): Flow<List<SessionAnswerEntity>>

  @Query("SELECT * FROM session_answers WHERE sessionId = :sessionId")
  suspend fun getAnswersForSessionOnce(sessionId: Long): List<SessionAnswerEntity>

  @Query("SELECT * FROM session_answers WHERE sessionId IN (SELECT id FROM exam_sessions WHERE isCompleted = 1)")
  fun observeAllCompletedAnswers(): Flow<List<SessionAnswerEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAnswer(answer: SessionAnswerEntity)
}
