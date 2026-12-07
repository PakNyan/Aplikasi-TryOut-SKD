package com.example.ai

import android.util.Log
import com.example.model.ExamResultSummary
import com.example.model.Question
import com.example.model.SectionType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiTutorRepository"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

enum class ChatRole {
  USER,
  MODEL,
}

data class AiChatMessage(
  val id: String,
  val role: ChatRole,
  val text: String,
  val isError: Boolean = false,
)

sealed interface AiStreamUiState {
  data object Idle : AiStreamUiState

  data object Loading : AiStreamUiState

  data class Streaming(val text: String) : AiStreamUiState

  data class Success(val text: String) : AiStreamUiState

  data class Error(val message: String) : AiStreamUiState
}

class AiTutorRepository {

  private val systemPrompt =
    """
    Kamu adalah Tutor AI resmi dan mentor belajar persiapan ujian SKD CASN/CPNS (CAT BKN 2026) dalam bahasa Indonesia.
    Keahlianmu meliputi:
    1. TWK (Tes Wawasan Kebangsaan): Nasionalisme, Integritas, Bela Negara, Pilar Negara (Pancasila, UUD 1945, NKRI, Bhinneka Tunggal Ika), Bahasa Indonesia.
    2. TIU (Tes Intelegensia Umum): Verbal (Analogi, Silogisme, Analitis), Numerik (Berhitung, Deret, Perbandingan Kuantitatif, Soal Cerita), Figural.
    3. TKP (Tes Karakteristik Pribadi): Pelayanan Publik, Jejaring Kerja, Sosial Budaya, TIK, Profesionalisme, Anti Radikalisme (pembobotan poin 1-5).
    Gaya jawaban:
    - Jelas, terstruktur dengan poin bernomor atau ringkas, ramah, dan langsung ke inti konsep agar mudah dibaca di layar HP.
    - Sertakan trik cepat pengerjaan CAT BKN (< 54 detik per soal) atau cara menghindari jebakan opsi pengecoh jika relevan.
    - Jika membahas soal tertentu yang diberikan konteks kunci jawabannya, patuhi kunci jawaban dan poin TKP tersebut secara konsisten.
    """.trimIndent()

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction = content { text(systemPrompt) },
    )

  private val primaryModel by lazy {
    // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency fast safely.
    createModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model ($PRIMARY_MODEL_NAME) hit transient failure; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  suspend fun streamOneShot(prompt: String, onDelta: (String) -> Unit): String {
    return runWithFallback { model ->
      val accumulated = StringBuilder()
      model.generateContentStream(prompt).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          accumulated.append(delta)
          onDelta(accumulated.toString())
        }
      }
      accumulated.toString()
    }
  }

  suspend fun streamChatTurn(
    history: List<AiChatMessage>,
    userMessage: String,
    contextSeed: String? = null,
    onDelta: (String) -> Unit,
  ): String {
    val sdkHistory: List<Content> =
      buildList {
        if (!contextSeed.isNullOrBlank()) {
          add(content("user") { text(contextSeed) })
          add(
            content("model") {
              text("Baik, saya sudah memahami konteks soal tersebut dan siap membantu menjelaskannya.")
            },
          )
        }
        history
          .filter { !it.isError && it.text.isNotBlank() }
          .forEach { msg ->
            val roleName = if (msg.role == ChatRole.USER) "user" else "model"
            add(content(roleName) { text(msg.text) })
          }
      }

    return runWithFallback { model ->
      val chat = model.startChat(history = sdkHistory)
      val accumulated = StringBuilder()
      chat.sendMessageStream(userMessage).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          accumulated.append(delta)
          onDelta(accumulated.toString())
        }
      }
      accumulated.toString()
    }
  }

  fun buildQuestionContextSeed(question: Question, selectedOption: String?): String {
    val optionsText =
      listOf("A", "B", "C", "D", "E").joinToString("\n") { key ->
        val txt = question.options[key].orEmpty()
        val tkpNote =
          if (question.section == SectionType.TKP) {
            " (Skor TKP: ${question.tkpScores?.get(key) ?: 0})"
          } else {
            ""
          }
        "$key. $txt$tkpNote"
      }
    val answerStatus =
      when {
        selectedOption.isNullOrBlank() -> "Peserta tidak menjawab soal ini (kosong)."
        question.section == SectionType.TKP ->
          "Peserta memilih opsi $selectedOption (skor ${question.scoreForOption(selectedOption)}/5)."
        selectedOption == question.correctKey ->
          "Peserta menjawab BENAR dengan opsi $selectedOption."
        else ->
          "Peserta memilih opsi $selectedOption (salah; kunci benar adalah ${question.correctKey})."
      }
    val passageBlock =
      if (!question.passage.isNullOrBlank()) "Bacaan:\n${question.passage}\n\n" else ""

    return buildString {
      appendLine("Konteks Soal SKD (${question.section.code} - ${question.subtopic}):")
      append(passageBlock)
      appendLine("Pertanyaan: ${question.stem}")
      appendLine("Pilihan Jawaban:")
      appendLine(optionsText)
      appendLine()
      appendLine("Status Jawaban Peserta: $answerStatus")
      appendLine("Catatan Kunci Resmi: ${question.explanation}")
    }
  }

  fun buildQuestionInitialPrompt(question: Question, selectedOption: String?): String {
    return buildString {
      appendLine("Tolong jelaskan soal di atas secara mendalam namun ringkas untuk peserta CAT CPNS:")
      if (question.section == SectionType.TKP) {
        appendLine("1. Mengapa opsi bernilai poin 5 adalah perilaku paling ideal sesuai aspek ${question.subtopic}?")
        if (!selectedOption.isNullOrBlank() && question.scoreForOption(selectedOption) < 5) {
          appendLine("2. Mengapa pilihan peserta ($selectedOption) hanya mendapat poin ${question.scoreForOption(selectedOption)} dibanding opsi poin 5?")
        }
        appendLine("3. Kata kunci cepat untuk mengenali jawaban poin 5 pada subtopik ini.")
      } else {
        appendLine("1. Langkah logis / konsep inti untuk menemukan jawaban benar (${question.correctKey}).")
        if (!selectedOption.isNullOrBlank() && selectedOption != question.correctKey) {
          appendLine("2. Mengapa opsi $selectedOption keliru / menjadi pengecoh?")
        }
        appendLine("3. Trik cepat (< 54 detik) agar tidak terkecoh pada tipe soal ${question.subtopic}.")
      }
    }
  }

  fun buildSessionAnalysisPrompt(summary: ExamResultSummary): String {
    val weakest = summary.subtopicAnalyses.sortedBy { it.scorePercentage }.take(5)
    val strongest = summary.subtopicAnalyses.sortedByDescending { it.scorePercentage }.take(3)
    val minutesUsed = summary.durationUsedSeconds / 60
    val secondsUsed = summary.durationUsedSeconds % 60

    return buildString {
      appendLine("Analisis hasil simulasi CAT SKD CASN peserta berikut:")
      appendLine("- Judul Paket: ${summary.title}")
      appendLine("- Total Skor: ${summary.totalScore} / ${summary.totalMax}")
      if (summary.isOfficialPassingChecked) {
        appendLine("- Status Passing Grade Keseluruhan: ${if (summary.passedOverall) "LULUS PG" else "BELUM LULUS PG"}")
      }
      if (summary.twkMax > 0) {
        appendLine("- TWK: ${summary.twkScore}/${summary.twkMax} (PG 65, ${if (summary.twkPassed) "Memenuhi" else "Belum"})")
      }
      if (summary.tiuMax > 0) {
        appendLine("- TIU: ${summary.tiuScore}/${summary.tiuMax} (PG 80, ${if (summary.tiuPassed) "Memenuhi" else "Belum"})")
      }
      if (summary.tkpMax > 0) {
        appendLine("- TKP: ${summary.tkpScore}/${summary.tkpMax} (PG 166, ${if (summary.tkpPassed) "Memenuhi" else "Belum"})")
      }
      appendLine("- Terjawab: ${summary.answeredCount}/${summary.totalCount} soal dalam $minutesUsed menit $secondsUsed detik.")
      if (weakest.isNotEmpty()) {
        appendLine("- Subtopik Terlemah:")
        weakest.forEach { s ->
          val pct = (s.scorePercentage * 100).toInt()
          appendLine("  * [${s.section.code}] ${s.subtopic}: $pct% (skor ${s.scoreEarned}/${s.maxScore})")
        }
      }
      if (strongest.isNotEmpty()) {
        appendLine("- Subtopik Terkuat:")
        strongest.forEach { s ->
          val pct = (s.scorePercentage * 100).toInt()
          appendLine("  * [${s.section.code}] ${s.subtopic}: $pct%")
        }
      }
      appendLine()
      appendLine("Berikan rekomendasi evaluasi yang konkret dalam 4 bagian singkat:")
      appendLine("1. Diagnosa Singkat Performa & Manajemen Waktu")
      appendLine("2. 3 Prioritas Subtopik yang Harus Segera Diperbaiki & Alasannya")
      appendLine("3. Strategi Naik Skor Cepat untuk 7 Hari ke Depan")
      appendLine("4. Target Skor Realistis pada Tryout Berikutnya")
    }
  }
}
