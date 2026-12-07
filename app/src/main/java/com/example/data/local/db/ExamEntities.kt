package com.example.data.local.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "exam_sessions")
data class ExamSessionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val mode: String,
  val filterSection: String? = null,
  val filterSubtopic: String? = null,
  val questionIdsCsv: String,
  val currentIndex: Int = 0,
  val totalDurationSeconds: Int,
  val remainingSeconds: Int,
  val isCompleted: Boolean = false,
  val startedAtMillis: Long,
  val updatedAtMillis: Long,
  val completedAtMillis: Long? = null,
  val twkScore: Int = 0,
  val tiuScore: Int = 0,
  val tkpScore: Int = 0,
  val totalScore: Int = 0,
  val passedOverall: Boolean = false,
) {
  val questionIds: List<String>
    get() = if (questionIdsCsv.isBlank()) emptyList() else questionIdsCsv.split(",")

  val isUntimed: Boolean
    get() = totalDurationSeconds <= 0
}

@Entity(
  tableName = "session_answers",
  primaryKeys = ["sessionId", "questionId"],
  foreignKeys = [
    ForeignKey(
      entity = ExamSessionEntity::class,
      parentColumns = ["id"],
      childColumns = ["sessionId"],
      onDelete = ForeignKey.CASCADE,
    )
  ],
  indices = [Index("sessionId")],
)
data class SessionAnswerEntity(
  val sessionId: Long,
  val questionId: String,
  val selectedOption: String? = null,
  val isFlagged: Boolean = false,
  val updatedAtMillis: Long,
)
