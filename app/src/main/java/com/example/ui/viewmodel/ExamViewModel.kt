package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.db.ExamSessionEntity
import com.example.data.local.db.SessionAnswerEntity
import com.example.data.repository.ExamRepository
import com.example.model.ExamResultSummary
import com.example.model.Question
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExamUiState(
  val isLoading: Boolean = true,
  val session: ExamSessionEntity? = null,
  val questions: List<Question> = emptyList(),
  val answersByQuestionId: Map<String, SessionAnswerEntity> = emptyMap(),
  val currentIndex: Int = 0,
  val remainingSeconds: Int = 0,
  val isUntimed: Boolean = false,
  val isCompleted: Boolean = false,
  val autoSubmittedSessionId: Long? = null,
  val lastSavedTimestamp: Long = 0L,
) {
  val answeredCount: Int
    get() = questions.count { !answersByQuestionId[it.id]?.selectedOption.isNullOrBlank() }

  val flaggedCount: Int
    get() = questions.count { answersByQuestionId[it.id]?.isFlagged == true }

  val unansweredCount: Int
    get() = (questions.size - answeredCount).coerceAtLeast(0)
}

class ExamViewModel(
  private val sessionId: Long,
  private val examRepository: ExamRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(ExamUiState())
  val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()

  private var timerJob: Job? = null
  private var isSubmitting = false
  private var timerInitialized = false

  init {
    loadSession()
  }

  private fun loadSession() {
    viewModelScope.launch {
      val bank = examRepository.getQuestionBank()
      combine(
        examRepository.observeSession(sessionId),
        examRepository.observeAnswers(sessionId),
      ) { session, answers ->
        session to answers
      }.collect { (session, answers) ->
        if (session == null) return@collect
        val questions = session.questionIds.mapNotNull { bank.questionById[it] }
        val answerMap = answers.associateBy { it.questionId }

        if (!timerInitialized) {
          timerInitialized = true
          _uiState.update {
            it.copy(
              isLoading = false,
              session = session,
              questions = questions,
              answersByQuestionId = answerMap,
              currentIndex = session.currentIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0)),
              remainingSeconds = session.remainingSeconds,
              isUntimed = session.isUntimed,
              isCompleted = session.isCompleted,
              lastSavedTimestamp = session.updatedAtMillis,
            )
          }
          if (!session.isCompleted) {
            startCountdownLoop()
          }
        } else {
          _uiState.update {
            it.copy(
              isLoading = false,
              session = session,
              questions = questions,
              answersByQuestionId = answerMap,
              isCompleted = session.isCompleted,
            )
          }
        }
      }
    }
  }

  private fun startCountdownLoop() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        var ticksSinceSave = 0
        while (true) {
          delay(1000L)
          val current = _uiState.value
          if (current.isCompleted || isSubmitting) break
          if (current.isUntimed) {
            val nextElapsed = current.remainingSeconds + 1
            _uiState.update { it.copy(remainingSeconds = nextElapsed) }
            ticksSinceSave++
            if (ticksSinceSave >= 5) {
              ticksSinceSave = 0
              persistProgressOnly()
            }
          } else {
            val nextSec = (current.remainingSeconds - 1).coerceAtLeast(0)
            _uiState.update { it.copy(remainingSeconds = nextSec) }
            ticksSinceSave++
            if (nextSec == 0) {
              submitExamInternal()
              break
            }
            if (ticksSinceSave >= 5) {
              ticksSinceSave = 0
              persistProgressOnly()
            }
          }
        }
      }
  }

  fun selectOption(questionId: String, optionKey: String) {
    val currentAnswer = _uiState.value.answersByQuestionId[questionId]
    val nextOption = if (currentAnswer?.selectedOption == optionKey) null else optionKey
    val flagged = currentAnswer?.isFlagged ?: false
    viewModelScope.launch {
      examRepository.saveAnswer(
        sessionId = sessionId,
        questionId = questionId,
        selectedOption = nextOption,
        isFlagged = flagged,
      )
      _uiState.update { it.copy(lastSavedTimestamp = System.currentTimeMillis()) }
    }
  }

  fun toggleFlag(questionId: String) {
    val currentAnswer = _uiState.value.answersByQuestionId[questionId]
    val nextFlagged = !(currentAnswer?.isFlagged ?: false)
    viewModelScope.launch {
      examRepository.saveAnswer(
        sessionId = sessionId,
        questionId = questionId,
        selectedOption = currentAnswer?.selectedOption,
        isFlagged = nextFlagged,
      )
      _uiState.update { it.copy(lastSavedTimestamp = System.currentTimeMillis()) }
    }
  }

  fun updateCurrentPage(index: Int) {
    val maxIdx = (_uiState.value.questions.size - 1).coerceAtLeast(0)
    val clamped = index.coerceIn(0, maxIdx)
    if (_uiState.value.currentIndex == clamped) return
    _uiState.update { it.copy(currentIndex = clamped) }
    viewModelScope.launch {
      examRepository.updateSessionProgress(
        sessionId = sessionId,
        currentIndex = clamped,
        remainingSeconds = _uiState.value.remainingSeconds,
      )
      _uiState.update { it.copy(lastSavedTimestamp = System.currentTimeMillis()) }
    }
  }

  fun persistProgressNow() {
    val state = _uiState.value
    if (state.isLoading || state.isCompleted) return
    viewModelScope.launch { persistProgressOnly() }
  }

  private suspend fun persistProgressOnly() {
    val state = _uiState.value
    if (state.session == null || state.isCompleted) return
    examRepository.updateSessionProgress(
      sessionId = sessionId,
      currentIndex = state.currentIndex,
      remainingSeconds = state.remainingSeconds,
    )
    _uiState.update { it.copy(lastSavedTimestamp = System.currentTimeMillis()) }
  }

  fun submitExam(onFinished: (Long) -> Unit) {
    if (isSubmitting) return
    viewModelScope.launch {
      submitExamInternal()
      onFinished(sessionId)
    }
  }

  private suspend fun submitExamInternal() {
    if (isSubmitting) return
    isSubmitting = true
    timerJob?.cancel()
    val state = _uiState.value
    examRepository.updateSessionProgress(
      sessionId = sessionId,
      currentIndex = state.currentIndex,
      remainingSeconds = state.remainingSeconds,
    )
    examRepository.finishSession(sessionId, state.remainingSeconds)
    _uiState.update { it.copy(isCompleted = true, autoSubmittedSessionId = sessionId) }
  }

  override fun onCleared() {
    super.onCleared()
    timerJob?.cancel()
  }

  class Factory(
    private val sessionId: Long,
    private val examRepository: ExamRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ExamViewModel(sessionId, examRepository) as T
    }
  }
}

data class ResultUiState(
  val isLoading: Boolean = true,
  val summary: ExamResultSummary? = null,
  val questions: List<Question> = emptyList(),
  val answersByQuestionId: Map<String, SessionAnswerEntity> = emptyMap(),
)

class ResultViewModel(
  private val sessionId: Long,
  private val examRepository: ExamRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(ResultUiState())
  val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val bank = examRepository.getQuestionBank()
      val session = examRepository.getSessionOnce(sessionId)
      val summary = examRepository.loadResultSummary(sessionId)
      val answers =
        if (session != null) {
          examRepository.observeAnswers(sessionId)
        } else null

      if (answers == null || session == null) {
        _uiState.value = ResultUiState(isLoading = false)
      } else {
        answers.collect { list ->
          val qs = session.questionIds.mapNotNull { bank.questionById[it] }
          _uiState.value =
            ResultUiState(
              isLoading = false,
              summary = summary,
              questions = qs,
              answersByQuestionId = list.associateBy { it.questionId },
            )
        }
      }
    }
  }

  class Factory(
    private val sessionId: Long,
    private val examRepository: ExamRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ResultViewModel(sessionId, examRepository) as T
    }
  }
}
