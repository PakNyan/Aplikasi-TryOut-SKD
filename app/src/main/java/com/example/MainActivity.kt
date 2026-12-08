package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.configureAppCheck
import com.example.data.local.QuestionBankLoader
import com.example.data.local.db.AppDatabase
import com.example.data.repository.ExamRepository
import com.example.data.repository.PreferencesRepository
import com.example.ui.components.MainNavTab
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.CatExamScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MateriScreen
import com.example.ui.screens.ModulBelajarScreen
import com.example.ui.screens.ResultAnalysisScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.StrategyScreen
import com.example.ui.theme.SimulasiCatTheme
import com.example.ui.viewmodel.AiTutorViewModel
import com.example.ui.viewmodel.ExamViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ResultViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_MODUL = "modul"
private const val ROUTE_MATERI = "materi"
private const val ROUTE_EXAM = "exam/{sessionId}"
private const val ROUTE_RESULT = "result/{sessionId}"
private const val ROUTE_REVIEW = "review/{sessionId}"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_STRATEGY = "strategy"
private const val ROUTE_AI_TUTOR = "ai_tutor"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      SimulasiCatApp()
    }
  }
}

@Composable
fun SimulasiCatApp() {
  val context = LocalContext.current.applicationContext
  val examRepository = remember(context) {
    val db = AppDatabase.getInstance(context)
    ExamRepository(
      loader = QuestionBankLoader(context),
      examDao = db.examDao(),
    )
  }
  val preferencesRepository = remember(context) { PreferencesRepository(context) }

  val mainViewModel: MainViewModel =
    viewModel(factory = MainViewModel.Factory(examRepository, preferencesRepository))
  val aiTutorViewModel: AiTutorViewModel = viewModel(factory = AiTutorViewModel.Factory())
  val homeState by mainViewModel.homeUiState.collectAsStateWithLifecycle()
  val bankState by mainViewModel.bankState.collectAsStateWithLifecycle()
  val aiAnalysisState by aiTutorViewModel.analysisState.collectAsStateWithLifecycle()
  val questionSheetState by aiTutorViewModel.questionSheetState.collectAsStateWithLifecycle()
  val tutorChatState by aiTutorViewModel.tutorChatState.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route
  val hasDarkTopBar =
    currentRoute in setOf(ROUTE_HOME, ROUTE_MODUL, ROUTE_MATERI, ROUTE_HISTORY, ROUTE_AI_TUTOR)

  val navigateToTab: (MainNavTab) -> Unit = { tab ->
    navController.navigate(tab.route) {
      popUpTo(ROUTE_HOME) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  SimulasiCatTheme(
    themeMode = homeState.themeMode,
    hasDarkTopBar = hasDarkTopBar,
  ) {
    NavHost(
      navController = navController,
      startDestination = ROUTE_HOME,
    ) {
      composable(ROUTE_HOME) {
        HomeScreen(
          uiState = homeState,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onStartOfficialTryout = { isUntimed ->
            mainViewModel.startOfficialTryout(isUntimed = isUntimed) { sessionId ->
              navController.navigate("exam/$sessionId")
            }
          },
          onResumeSession = { sessionId ->
            navController.navigate("exam/$sessionId")
          },
          onDeleteSession = mainViewModel::deleteSession,
          onStartSectionPractice = { section, count, isUntimed ->
            mainViewModel.startSectionPractice(section, count, isUntimed = isUntimed) { sessionId ->
              navController.navigate("exam/$sessionId")
            }
          },
          onStartSubtopicDrill = { section, subtopic, limit, isUntimed ->
            mainViewModel.startSubtopicDrill(section, subtopic, limit, isUntimed = isUntimed) { sessionId ->
              navController.navigate("exam/$sessionId")
            }
          },
          onOpenHistory = { navigateToTab(MainNavTab.RIWAYAT) },
          onOpenStrategy = { navController.navigate(ROUTE_STRATEGY) },
          onOpenAiTutor = { navigateToTab(MainNavTab.TUTOR_AI) },
          onNavigateTab = navigateToTab,
        )
      }

      composable(ROUTE_MODUL) {
        ModulBelajarScreen(
          themeMode = homeState.themeMode,
          checkedItemIds = homeState.checkedModuleItems,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onToggleChecklist = mainViewModel::toggleModuleChecklistItem,
          onStartSubtopicPractice = { section, subtopic ->
            mainViewModel.startSubtopicDrill(section, subtopic, 15, isUntimed = true) { sessionId ->
              navController.navigate("exam/$sessionId")
            }
          },
          onOpenAiTutorWithTopic = { prompt ->
            navigateToTab(MainNavTab.TUTOR_AI)
            aiTutorViewModel.sendTutorMessage(prompt)
          },
          onNavigateTab = navigateToTab,
        )
      }

      composable(ROUTE_MATERI) {
        MateriScreen(
          uiState = homeState,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onStartSubtopicDrill = { section, subtopic, limit, isUntimed ->
            mainViewModel.startSubtopicDrill(section, subtopic, limit, isUntimed = isUntimed) { sessionId ->
              navController.navigate("exam/$sessionId")
            }
          },
          onOpenStrategy = { navController.navigate(ROUTE_STRATEGY) },
          onNavigateTab = navigateToTab,
        )
      }

      composable(
        route = ROUTE_EXAM,
        arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
      ) { backStackEntry ->
        val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: return@composable
        val examViewModel: ExamViewModel =
          viewModel(
            key = "exam_$sessionId",
            factory = ExamViewModel.Factory(sessionId, examRepository),
          )
        val examState by examViewModel.uiState.collectAsStateWithLifecycle()

        CatExamScreen(
          uiState = examState,
          themeMode = homeState.themeMode,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onSelectOption = examViewModel::selectOption,
          onToggleFlag = examViewModel::toggleFlag,
          onPageChanged = examViewModel::updateCurrentPage,
          onPersistProgress = examViewModel::persistProgressNow,
          onSubmitExam = {
            examViewModel.submitExam { finishedId ->
              navController.navigate("result/$finishedId") {
                popUpTo(ROUTE_HOME) { inclusive = false }
              }
            }
          },
          onExitPause = { navController.popBackStack(ROUTE_HOME, inclusive = false) },
          onAutoCompletedNavigate = { finishedId ->
            navController.navigate("result/$finishedId") {
              popUpTo(ROUTE_HOME) { inclusive = false }
              launchSingleTop = true
            }
          },
        )
      }

      composable(
        route = ROUTE_RESULT,
        arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
      ) { backStackEntry ->
        val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: return@composable
        val resultViewModel: ResultViewModel =
          viewModel(
            key = "result_$sessionId",
            factory = ResultViewModel.Factory(sessionId, examRepository),
          )
        val resultState by resultViewModel.uiState.collectAsStateWithLifecycle()

        ResultAnalysisScreen(
          uiState = resultState,
          themeMode = homeState.themeMode,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onBackHome = { navController.popBackStack(ROUTE_HOME, inclusive = false) },
          onOpenReview = { navController.navigate("review/$sessionId") },
          onPracticeSubtopic = { section, subtopic ->
            mainViewModel.startSubtopicDrill(section, subtopic, 15) { newSessionId ->
              navController.navigate("exam/$newSessionId") {
                popUpTo(ROUTE_HOME) { inclusive = false }
              }
            }
          },
          aiAnalysisState = aiAnalysisState,
          onRequestAiAnalysis = { summary -> aiTutorViewModel.requestSessionAnalysis(summary) },
          onRefreshAiAnalysis = { summary ->
            aiTutorViewModel.requestSessionAnalysis(summary, forceRefresh = true)
          },
        )
      }

      composable(
        route = ROUTE_REVIEW,
        arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
      ) { backStackEntry ->
        val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: return@composable
        val resultViewModel: ResultViewModel =
          viewModel(
            key = "review_$sessionId",
            factory = ResultViewModel.Factory(sessionId, examRepository),
          )
        val resultState by resultViewModel.uiState.collectAsStateWithLifecycle()

        ReviewScreen(
          uiState = resultState,
          themeMode = homeState.themeMode,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onBack = { navController.popBackStack() },
          questionSheetState = questionSheetState,
          onAskAiQuestion = { displayNo, question, selectedOption ->
            aiTutorViewModel.openQuestionTutor(displayNo, question, selectedOption)
          },
          onDismissAiSheet = aiTutorViewModel::closeQuestionTutor,
          onSendAiFollowUp = aiTutorViewModel::sendQuestionFollowUp,
          onRetryAiSheet = aiTutorViewModel::retryQuestionTutor,
        )
      }

      composable(ROUTE_HISTORY) {
        HistoryScreen(
          uiState = homeState,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onOpenResult = { sessionId -> navController.navigate("result/$sessionId") },
          onDeleteSession = mainViewModel::deleteSession,
          onPracticeSubtopic = { section, subtopic ->
            mainViewModel.startSubtopicDrill(section, subtopic, 15) { newSessionId ->
              navController.navigate("exam/$newSessionId") {
                popUpTo(ROUTE_HOME) { inclusive = false }
              }
            }
          },
          onNavigateTab = navigateToTab,
        )
      }

      composable(ROUTE_STRATEGY) {
        StrategyScreen(
          bank = bankState,
          themeMode = homeState.themeMode,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onBack = { navController.popBackStack() },
        )
      }

      composable(ROUTE_AI_TUTOR) {
        AiTutorScreen(
          uiState = tutorChatState,
          themeMode = homeState.themeMode,
          onToggleTheme = mainViewModel::toggleDarkLightMode,
          onSendMessage = aiTutorViewModel::sendTutorMessage,
          onRetryLast = aiTutorViewModel::retryLastTutorMessage,
          onClearChat = aiTutorViewModel::clearTutorChat,
          onNavigateTab = navigateToTab,
        )
      }
    }
  }
}
