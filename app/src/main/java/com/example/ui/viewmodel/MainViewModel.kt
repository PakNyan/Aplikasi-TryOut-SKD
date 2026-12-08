package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.db.ExamSessionEntity
import com.example.data.repository.ExamRepository
import com.example.data.repository.PreferencesRepository
import com.example.model.QuestionBank
import com.example.model.SectionType
import com.example.model.SubtopicAnalysis
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
  val isBankReady: Boolean = false,
  val totalBankQuestions: Int = 0,
  val subtopicsBySection: Map<SectionType, List<Pair<String, Int>>> = emptyMap(),
  val activeSessions: List<ExamSessionEntity> = emptyList(),
  val completedSessions: List<ExamSessionEntity> = emptyList(),
  val overallSubtopicAnalyses: List<SubtopicAnalysis> = emptyList(),
  val themeMode: ThemeMode = ThemeMode.LIGHT,
  val checkedModuleItems: Set<String> = emptySet(),
)

class MainViewModel(
  private val examRepository: ExamRepository,
  private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

  private val questionBankFlow = MutableStateFlow<QuestionBank?>(null)

  val themeMode: StateFlow<ThemeMode> =
    preferencesRepository.themeModeFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ThemeMode.LIGHT,
    )

  private val checkedModuleItemsFlow: StateFlow<Set<String>> =
    preferencesRepository.checkedModuleItemsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptySet(),
    )

  val homeUiState: StateFlow<HomeUiState> =
    combine(
      combine(
        questionBankFlow,
        examRepository.observeActiveSessions(),
        examRepository.observeCompletedSessions(),
      ) { bank, active, completed -> Triple(bank, active, completed) },
      examRepository.observeAllCompletedAnswers(),
      themeMode,
      checkedModuleItemsFlow,
    ) { (bank, active, completed), completedAnswers, currentTheme, checkedItems ->
      val subtopics =
        if (bank != null) {
          SectionType.entries.associateWith { bank.subtopicsFor(it) }
        } else {
          emptyMap()
        }
      val aggregate =
        if (bank != null) {
          examRepository.computeAggregateSubtopicAnalyses(bank, completed, completedAnswers)
        } else {
          emptyList()
        }
      HomeUiState(
        isBankReady = bank != null,
        totalBankQuestions = bank?.questions?.size ?: 0,
        subtopicsBySection = subtopics,
        activeSessions = active,
        completedSessions = completed,
        overallSubtopicAnalyses = aggregate,
        themeMode = currentTheme,
        checkedModuleItems = checkedItems,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = HomeUiState(),
    )

  val bankState: StateFlow<QuestionBank?> = questionBankFlow

  init {
    viewModelScope.launch {
      questionBankFlow.value = examRepository.getQuestionBank()
    }
  }

  fun toggleDarkLightMode() {
    viewModelScope.launch {
      val next = if (themeMode.value == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
      preferencesRepository.setThemeMode(next)
    }
  }

  fun toggleModuleChecklistItem(itemId: String) {
    viewModelScope.launch { preferencesRepository.toggleModuleChecklistItem(itemId) }
  }

  fun startOfficialTryout(isUntimed: Boolean = false, onCreated: (Long) -> Unit) {
    viewModelScope.launch {
      val count = (homeUiState.value.completedSessions.size + 1)
      val id =
        examRepository.createOfficialTryoutSession(
          customTitle = "Tryout SKD #$count (110 Soal)",
          isUntimed = isUntimed,
        )
      onCreated(id)
    }
  }

  fun startSectionPractice(
    section: SectionType,
    count: Int,
    isUntimed: Boolean = false,
    onCreated: (Long) -> Unit,
  ) {
    viewModelScope.launch {
      val id = examRepository.createSectionPracticeSession(section, count, isUntimed = isUntimed)
      onCreated(id)
    }
  }

  fun startSubtopicDrill(
    section: SectionType,
    subtopic: String,
    limitCount: Int? = null,
    isUntimed: Boolean = false,
    onCreated: (Long) -> Unit,
  ) {
    viewModelScope.launch {
      val id =
        examRepository.createSubtopicSession(
          section = section,
          subtopic = subtopic,
          limitCount = limitCount,
          isUntimed = isUntimed,
        )
      onCreated(id)
    }
  }

  fun deleteSession(sessionId: Long) {
    viewModelScope.launch { examRepository.deleteSession(sessionId) }
  }

  class Factory(
    private val examRepository: ExamRepository,
    private val preferencesRepository: PreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return MainViewModel(examRepository, preferencesRepository) as T
    }
  }
}
