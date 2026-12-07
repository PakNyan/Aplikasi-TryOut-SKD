package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatMessage
import com.example.ai.AiStreamUiState
import com.example.ai.AiTutorRepository
import com.example.ai.ChatRole
import com.example.model.ExamResultSummary
import com.example.model.Question
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "AiTutorViewModel"

data class QuestionTutorSheetState(
  val isVisible: Boolean = false,
  val displayNumber: Int = 0,
  val question: Question? = null,
  val selectedOption: String? = null,
  val contextSeed: String = "",
  val messages: List<AiChatMessage> = emptyList(),
  val streamState: AiStreamUiState = AiStreamUiState.Idle,
)

data class TutorChatUiState(
  val messages: List<AiChatMessage> = emptyList(),
  val streamState: AiStreamUiState = AiStreamUiState.Idle,
  val lastFailedPrompt: String? = null,
)

class AiTutorViewModel(
  private val repository: AiTutorRepository = AiTutorRepository(),
) : ViewModel() {

  private val _analysisState = MutableStateFlow<AiStreamUiState>(AiStreamUiState.Idle)
  val analysisState: StateFlow<AiStreamUiState> = _analysisState.asStateFlow()

  private var lastAnalyzedSessionId: Long? = null
  private var analysisJob: Job? = null

  private val _questionSheetState = MutableStateFlow(QuestionTutorSheetState())
  val questionSheetState: StateFlow<QuestionTutorSheetState> = _questionSheetState.asStateFlow()

  private var questionJob: Job? = null

  private val _tutorChatState = MutableStateFlow(TutorChatUiState())
  val tutorChatState: StateFlow<TutorChatUiState> = _tutorChatState.asStateFlow()

  private var tutorChatJob: Job? = null

  fun requestSessionAnalysis(summary: ExamResultSummary, forceRefresh: Boolean = false) {
    if (!forceRefresh &&
      lastAnalyzedSessionId == summary.sessionId &&
      (_analysisState.value is AiStreamUiState.Success || _analysisState.value is AiStreamUiState.Loading || _analysisState.value is AiStreamUiState.Streaming)
    ) {
      return
    }
    analysisJob?.cancel()
    lastAnalyzedSessionId = summary.sessionId
    _analysisState.value = AiStreamUiState.Loading

    val prompt = repository.buildSessionAnalysisPrompt(summary)
    analysisJob =
      viewModelScope.launch {
        try {
          val fullText =
            repository.streamOneShot(prompt) { partial ->
              _analysisState.value = AiStreamUiState.Streaming(partial)
            }
          if (fullText.isNotBlank()) {
            _analysisState.value = AiStreamUiState.Success(fullText)
          } else {
            _analysisState.value =
              AiStreamUiState.Error("Model tidak mengembalikan analisis. Silakan coba lagi.")
          }
        } catch (e: TimeoutCancellationException) {
          Log.e(TAG, "Session analysis timed out after fallback", e)
          _analysisState.value =
            AiStreamUiState.Error("Waktu permintaan habis. Periksa koneksi internet dan coba lagi.")
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.e(TAG, "Session analysis failed", e)
          _analysisState.value =
            AiStreamUiState.Error(e.localizedMessage ?: "Gagal memuat analisis AI.")
        }
      }
  }

  fun openQuestionTutor(
    displayNumber: Int,
    question: Question,
    selectedOption: String?,
  ) {
    val current = _questionSheetState.value
    if (current.question?.id == question.id && current.messages.isNotEmpty() && current.streamState !is AiStreamUiState.Error) {
      _questionSheetState.update { it.copy(isVisible = true) }
      return
    }

    val contextSeed = repository.buildQuestionContextSeed(question, selectedOption)
    val initialPrompt = repository.buildQuestionInitialPrompt(question, selectedOption)

    _questionSheetState.value =
      QuestionTutorSheetState(
        isVisible = true,
        displayNumber = displayNumber,
        question = question,
        selectedOption = selectedOption,
        contextSeed = contextSeed,
        messages = emptyList(),
        streamState = AiStreamUiState.Loading,
      )

    runQuestionChatTurn(
      userDisplayPrompt = null,
      apiPrompt = initialPrompt,
    )
  }

  fun closeQuestionTutor() {
    _questionSheetState.update { it.copy(isVisible = false) }
  }

  fun sendQuestionFollowUp(userText: String) {
    val trimmed = userText.trim()
    if (trimmed.isEmpty()) return
    val currentState = _questionSheetState.value
    if (currentState.streamState is AiStreamUiState.Loading || currentState.streamState is AiStreamUiState.Streaming) {
      return
    }
    runQuestionChatTurn(
      userDisplayPrompt = trimmed,
      apiPrompt = trimmed,
    )
  }

  fun retryQuestionTutor() {
    val state = _questionSheetState.value
    val question = state.question ?: return
    val lastUserMsg = state.messages.lastOrNull { it.role == ChatRole.USER }
    if (lastUserMsg == null) {
      val initialPrompt = repository.buildQuestionInitialPrompt(question, state.selectedOption)
      _questionSheetState.update {
        it.copy(
          messages = it.messages.filterNot { msg -> msg.isError },
          streamState = AiStreamUiState.Loading,
        )
      }
      runQuestionChatTurn(userDisplayPrompt = null, apiPrompt = initialPrompt)
    } else {
      val trimmedHistory = state.messages.filterNot { it.isError }.dropLast(1)
      _questionSheetState.update {
        it.copy(
          messages = trimmedHistory,
          streamState = AiStreamUiState.Loading,
        )
      }
      runQuestionChatTurn(userDisplayPrompt = lastUserMsg.text, apiPrompt = lastUserMsg.text)
    }
  }

  private fun runQuestionChatTurn(
    userDisplayPrompt: String?,
    apiPrompt: String,
  ) {
    questionJob?.cancel()
    val historyBeforeTurn = _questionSheetState.value.messages.filterNot { it.isError }
    val updatedMessages =
      if (userDisplayPrompt != null) {
        historyBeforeTurn +
          AiChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.USER,
            text = userDisplayPrompt,
          )
      } else {
        historyBeforeTurn
      }

    _questionSheetState.update {
      it.copy(
        messages = updatedMessages,
        streamState = AiStreamUiState.Loading,
      )
    }

    val contextSeed = _questionSheetState.value.contextSeed
    questionJob =
      viewModelScope.launch {
        try {
          val reply =
            repository.streamChatTurn(
              history = historyBeforeTurn,
              userMessage = apiPrompt,
              contextSeed = contextSeed,
            ) { partial ->
              _questionSheetState.update { it.copy(streamState = AiStreamUiState.Streaming(partial)) }
            }
          if (reply.isNotBlank()) {
            val aiMsg =
              AiChatMessage(
                id = UUID.randomUUID().toString(),
                role = ChatRole.MODEL,
                text = reply,
              )
            _questionSheetState.update {
              it.copy(
                messages = it.messages + aiMsg,
                streamState = AiStreamUiState.Success(reply),
              )
            }
          } else {
            _questionSheetState.update {
              it.copy(streamState = AiStreamUiState.Error("Tutor AI tidak menghasilkan jawaban."))
            }
          }
        } catch (e: TimeoutCancellationException) {
          Log.e(TAG, "Question tutor timed out", e)
          _questionSheetState.update {
            it.copy(
              streamState =
                AiStreamUiState.Error("Waktu permintaan habis. Periksa koneksi internet Anda lalu coba lagi."),
            )
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.e(TAG, "Question tutor failed", e)
          _questionSheetState.update {
            it.copy(
              streamState =
                AiStreamUiState.Error(e.localizedMessage ?: "Gagal menghubungi Tutor AI."),
            )
          }
        }
      }
  }

  fun sendTutorMessage(text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val current = _tutorChatState.value
    if (current.streamState is AiStreamUiState.Loading || current.streamState is AiStreamUiState.Streaming) {
      return
    }

    tutorChatJob?.cancel()
    val historyBefore = current.messages.filterNot { it.isError }
    val userMessage =
      AiChatMessage(
        id = UUID.randomUUID().toString(),
        role = ChatRole.USER,
        text = trimmed,
      )

    _tutorChatState.value =
      TutorChatUiState(
        messages = historyBefore + userMessage,
        streamState = AiStreamUiState.Loading,
        lastFailedPrompt = null,
      )

    tutorChatJob =
      viewModelScope.launch {
        try {
          val reply =
            repository.streamChatTurn(
              history = historyBefore,
              userMessage = trimmed,
            ) { partial ->
              _tutorChatState.update { it.copy(streamState = AiStreamUiState.Streaming(partial)) }
            }
          if (reply.isNotBlank()) {
            val aiMsg =
              AiChatMessage(
                id = UUID.randomUUID().toString(),
                role = ChatRole.MODEL,
                text = reply,
              )
            _tutorChatState.update {
              it.copy(
                messages = it.messages + aiMsg,
                streamState = AiStreamUiState.Success(reply),
                lastFailedPrompt = null,
              )
            }
          } else {
            _tutorChatState.update {
              it.copy(
                streamState = AiStreamUiState.Error("Tutor AI tidak memberikan balasan."),
                lastFailedPrompt = trimmed,
              )
            }
          }
        } catch (e: TimeoutCancellationException) {
          Log.e(TAG, "General tutor chat timed out", e)
          _tutorChatState.update {
            it.copy(
              streamState =
                AiStreamUiState.Error("Waktu respons habis. Coba kirim ulang pertanyaan Anda."),
              lastFailedPrompt = trimmed,
            )
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.e(TAG, "General tutor chat failed", e)
          _tutorChatState.update {
            it.copy(
              streamState =
                AiStreamUiState.Error(e.localizedMessage ?: "Gagal terhubung ke Tutor AI."),
              lastFailedPrompt = trimmed,
            )
          }
        }
      }
  }

  fun retryLastTutorMessage() {
    val failedPrompt = _tutorChatState.value.lastFailedPrompt ?: return
    val cleanedHistory =
      _tutorChatState.value.messages
        .filterNot { it.isError }
        .dropLast(1)
    _tutorChatState.update { it.copy(messages = cleanedHistory) }
    sendTutorMessage(failedPrompt)
  }

  fun clearTutorChat() {
    tutorChatJob?.cancel()
    _tutorChatState.value = TutorChatUiState()
  }

  class Factory(
    private val repository: AiTutorRepository = AiTutorRepository(),
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return AiTutorViewModel(repository) as T
    }
  }
}
