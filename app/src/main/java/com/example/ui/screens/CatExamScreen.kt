package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.db.SessionAnswerEntity
import com.example.model.Question
import com.example.model.SectionType
import com.example.model.ThemeMode
import com.example.ui.components.CountdownTimerPill
import com.example.ui.components.FiguralExpressionRow
import com.example.ui.components.FiguralStemView
import com.example.ui.components.SectionBadge
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.components.containsFiguralGlyph
import com.example.ui.theme.LocalCatColors
import com.example.ui.viewmodel.ExamUiState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private enum class GridFilter(val label: String) {
  ALL("Semua"),
  TWK("TWK"),
  TIU("TIU"),
  TKP("TKP"),
  FLAGGED("Ragu"),
  UNANSWERED("Belum"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatExamScreen(
  uiState: ExamUiState,
  themeMode: ThemeMode,
  onToggleTheme: () -> Unit,
  onSelectOption: (String, String) -> Unit,
  onToggleFlag: (String) -> Unit,
  onPageChanged: (Int) -> Unit,
  onPersistProgress: () -> Unit,
  onSubmitExam: () -> Unit,
  onExitPause: () -> Unit,
  onAutoCompletedNavigate: (Long) -> Unit,
) {
  var showGridSheet by remember { mutableStateOf(false) }
  var showSubmitDialog by remember { mutableStateOf(false) }
  var showExitDialog by remember { mutableStateOf(false) }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
        onPersistProgress()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      onPersistProgress()
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  LaunchedEffect(uiState.autoSubmittedSessionId) {
    uiState.autoSubmittedSessionId?.let { finishedId ->
      onAutoCompletedNavigate(finishedId)
    }
  }

  BackHandler(enabled = !uiState.isCompleted) {
    showExitDialog = true
  }

  if (uiState.isLoading || uiState.questions.isEmpty()) {
    Scaffold { padding ->
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(padding),
      ) {
        CircularProgressIndicator()
      }
    }
    return
  }

  val pagerState =
    rememberPagerState(
      initialPage = uiState.currentIndex.coerceIn(0, uiState.questions.lastIndex),
      pageCount = { uiState.questions.size },
    )
  val coroutineScope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current

  LaunchedEffect(pagerState) {
    snapshotFlow { pagerState.settledPage }
      .distinctUntilChanged()
      .collect { page -> onPageChanged(page) }
  }

  val currentQuestion = uiState.questions[pagerState.currentPage]
  val currentAnswer = uiState.answersByQuestionId[currentQuestion.id]
  val isCurrentFlagged = currentAnswer?.isFlagged == true
  val isLastQuestion = pagerState.currentPage == uiState.questions.lastIndex

  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
        TopAppBar(
          navigationIcon = {
            IconButton(
              onClick = { showExitDialog = true },
              modifier = Modifier.testTag("exam_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
              )
            }
          },
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              SectionBadge(section = currentQuestion.section)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "${pagerState.currentPage + 1}/${uiState.questions.size}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          },
          actions = {
            CountdownTimerPill(
              remainingSeconds = uiState.remainingSeconds,
              isUntimed = uiState.isUntimed,
            )
            ThemeToggleIconButton(themeMode = themeMode, onToggle = onToggleTheme)
            TextButton(
              onClick = { showSubmitDialog = true },
              modifier = Modifier.testTag("finish_exam_top_button"),
            ) {
              Text(
                text = stringResource(R.string.action_finish),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          },
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface
            ),
        )

        val progress =
          if (uiState.questions.isNotEmpty()) {
            uiState.answeredCount.toFloat() / uiState.questions.size.toFloat()
          } else 0f
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier.fillMaxWidth().height(3.dp),
          color = LocalCatColors.current.passFg,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier =
            Modifier.fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
              .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
          Text(
            text = "Dijawab ${uiState.answeredCount} • Ragu ${uiState.flaggedCount} • Sisa ${uiState.unansweredCount}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.CloudDone,
              contentDescription = null,
              tint = LocalCatColors.current.passFg,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.label_auto_saved),
              style = MaterialTheme.typography.labelSmall,
              color = LocalCatColors.current.passFg,
            )
          }
        }
      }
    },
    bottomBar = {
      ThumbFriendlyBottomBar(
        canGoPrev = pagerState.currentPage > 0,
        isLastQuestion = isLastQuestion,
        isFlagged = isCurrentFlagged,
        currentIndex = pagerState.currentPage,
        totalCount = uiState.questions.size,
        onPrev = {
          coroutineScope.launch {
            pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
          }
        },
        onToggleFlag = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onToggleFlag(currentQuestion.id)
        },
        onOpenGrid = { showGridSheet = true },
        onNextOrFinish = {
          if (isLastQuestion) {
            showSubmitDialog = true
          } else {
            coroutineScope.launch {
              pagerState.animateScrollToPage(
                (pagerState.currentPage + 1).coerceAtMost(uiState.questions.lastIndex)
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    HorizontalPager(
      state = pagerState,
      key = { idx -> uiState.questions[idx].id },
      beyondViewportPageCount = 1,
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .testTag("exam_horizontal_pager"),
    ) { pageIdx ->
      val q = uiState.questions[pageIdx]
      val ans = uiState.answersByQuestionId[q.id]
      Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier.fillMaxSize(),
      ) {
        QuestionPageContent(
          displayNumber = pageIdx + 1,
          question = q,
          selectedOption = ans?.selectedOption,
          isFlagged = ans?.isFlagged == true,
          onSelectOption = { optKey ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectOption(q.id, optKey)
          },
          modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        )
      }
    }
  }

  if (showGridSheet) {
    QuestionGridBottomSheet(
      questions = uiState.questions,
      answersByQuestionId = uiState.answersByQuestionId,
      currentIndex = pagerState.currentPage,
      onDismiss = { showGridSheet = false },
      onJumpToIndex = { targetIdx ->
        showGridSheet = false
        coroutineScope.launch { pagerState.scrollToPage(targetIdx) }
      },
    )
  }

  if (showSubmitDialog) {
    AlertDialog(
      onDismissRequest = { showSubmitDialog = false },
      title = { Text("Selesaikan Ujian?") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Ringkasan pengerjaan Anda sebelum hasil dinilai:",
            style = MaterialTheme.typography.bodyMedium,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text("• Dijawab: ${uiState.answeredCount} soal", fontWeight = FontWeight.SemiBold)
          Text("• Ragu-ragu: ${uiState.flaggedCount} soal", fontWeight = FontWeight.SemiBold)
          Text("• Belum dijawab: ${uiState.unansweredCount} soal", fontWeight = FontWeight.SemiBold)
          if (uiState.unansweredCount > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Catatan: Tidak ada pengurangan nilai untuk jawaban salah.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showSubmitDialog = false
            onSubmitExam()
          },
          modifier = Modifier.testTag("confirm_submit_exam_button"),
        ) {
          Text("Kumpulkan & Lihat Skor")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSubmitDialog = false }) { Text("Kembali Mengerjakan") }
      },
    )
  }

  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      title = { Text("Simpan & Keluar Sementara?") },
      text = {
        Text(
          text =
            "Semua jawaban, tanda ragu-ragu, dan sisa waktu sudah otomatis tersimpan di HP Anda. Anda dapat melanjutkannya kapan saja dari halaman utama.",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showExitDialog = false
            onPersistProgress()
            onExitPause()
          },
          modifier = Modifier.testTag("confirm_pause_exit_button"),
        ) {
          Text("Simpan & Keluar")
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitDialog = false }) { Text("Lanjutkan Ujian") }
      },
    )
  }
}

@Composable
private fun QuestionPageContent(
  displayNumber: Int,
  question: Question,
  selectedOption: String?,
  isFlagged: Boolean,
  onSelectOption: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var passageExpanded by remember(question.id) { mutableStateOf(true) }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = modifier,
  ) {
    item(key = "meta_${question.id}") {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "Soal $displayNumber",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.weight(1f, fill = false),
          ) {
            Text(
              text = question.subtopic,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
        if (isFlagged) {
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = LocalCatColors.current.flaggedBg,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Flag,
                contentDescription = null,
                tint = LocalCatColors.current.flaggedFg,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "Ragu",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = LocalCatColors.current.flaggedFg,
              )
            }
          }
        }
      }
    }

    if (!question.passage.isNullOrBlank()) {
      item(key = "passage_${question.id}") {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { passageExpanded = !passageExpanded },
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.MenuBook,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Bacaan Soal",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Icon(
                imageVector =
                  if (passageExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (passageExpanded) "Tutup bacaan" else "Buka bacaan",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            AnimatedVisibility(visible = passageExpanded) {
              Column {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = question.passage,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }

    item(key = "stem_${question.id}") {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        if (question.isFigural || containsFiguralGlyph(question.stem)) {
          FiguralStemView(
            stem = question.stem,
            modifier = Modifier.padding(16.dp),
          )
        } else {
          Text(
            text = question.stem,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(16.dp),
          )
        }
      }
    }

    item(key = "helper_label_${question.id}") {
      Text(
        text = "Pilih satu jawaban terbaik (geser kiri/kanan untuk pindah soal):",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    val keys = listOf("A", "B", "C", "D", "E")
    keys.forEach { key ->
      val optText = question.options[key].orEmpty()
      item(key = "opt_${question.id}_$key") {
        OptionChoiceCard(
          optionKey = key,
          optionText = optText,
          isSelected = selectedOption == key,
          onClick = { onSelectOption(key) },
        )
      }
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
  }
}

@Composable
private fun OptionChoiceCard(
  optionKey: String,
  optionText: String,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val containerColor =
    if (isSelected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface
  val borderColor =
    if (isSelected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
    shadowElevation = if (isSelected) 2.dp else 0.dp,
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 54.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag("option_$optionKey"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(32.dp)
            .clip(CircleShape)
            .background(
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.surfaceVariant
            ),
      ) {
        Text(
          text = optionKey,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color =
            if (isSelected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Box(modifier = Modifier.weight(1f)) {
        if (containsFiguralGlyph(optionText)) {
          FiguralExpressionRow(text = optionText, symbolSize = 24.dp)
        } else {
          Text(
            text = optionText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color =
              if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      if (isSelected) {
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = "Terpilih",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun ThumbFriendlyBottomBar(
  canGoPrev: Boolean,
  isLastQuestion: Boolean,
  isFlagged: Boolean,
  currentIndex: Int,
  totalCount: Int,
  onPrev: () -> Unit,
  onToggleFlag: () -> Unit,
  onOpenGrid: () -> Unit,
  onNextOrFinish: () -> Unit,
) {
  val catColors = LocalCatColors.current
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 6.dp,
    shadowElevation = 8.dp,
  ) {
    Column(modifier = Modifier.navigationBarsPadding()) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      ) {
        OutlinedButton(
          onClick = onPrev,
          enabled = canGoPrev,
          contentPadding = PaddingValues(horizontal = 10.dp),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("prev_question_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_prev_question),
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(2.dp))
          Text(stringResource(R.string.action_prev), maxLines = 1)
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color =
            if (isFlagged) catColors.flaggedBg
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          border =
            BorderStroke(
              1.dp,
              if (isFlagged) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
            ),
          modifier =
            Modifier.height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onToggleFlag)
              .testTag("flag_question_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
          ) {
            Icon(
              imageVector = if (isFlagged) Icons.Rounded.Flag else Icons.Outlined.Flag,
              contentDescription = stringResource(R.string.cd_flag_question),
              tint =
                if (isFlagged) catColors.flaggedFg
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.action_flag),
              style = MaterialTheme.typography.labelLarge,
              color =
                if (isFlagged) catColors.flaggedFg
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        FilledTonalButton(
          onClick = onOpenGrid,
          contentPadding = PaddingValues(horizontal = 10.dp),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("question_grid_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.GridView,
            contentDescription = stringResource(R.string.cd_question_grid),
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "${currentIndex + 1}/$totalCount",
            maxLines = 1,
            overflow = TextOverflow.Clip,
          )
        }

        Button(
          onClick = onNextOrFinish,
          colors =
            if (isLastQuestion) {
              ButtonDefaults.buttonColors(
                containerColor = LocalCatColors.current.passFg,
                contentColor = Color.White,
              )
            } else {
              ButtonDefaults.buttonColors()
            },
          contentPadding = PaddingValues(horizontal = 12.dp),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("next_question_button"),
        ) {
          Text(
            text =
              if (isLastQuestion) stringResource(R.string.action_finish)
              else stringResource(R.string.action_next),
            maxLines = 1,
          )
          if (!isLastQuestion) {
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = stringResource(R.string.cd_next_question),
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionGridBottomSheet(
  questions: List<Question>,
  answersByQuestionId: Map<String, SessionAnswerEntity>,
  currentIndex: Int,
  onDismiss: () -> Unit,
  onJumpToIndex: (Int) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var activeFilter by remember { mutableStateOf(GridFilter.ALL) }
  val catColors = LocalCatColors.current

  val availableSections = remember(questions) { questions.map { it.section }.distinct() }
  val filters = remember(availableSections) {
    buildList {
      add(GridFilter.ALL)
      if (availableSections.size > 1) {
        if (SectionType.TWK in availableSections) add(GridFilter.TWK)
        if (SectionType.TIU in availableSections) add(GridFilter.TIU)
        if (SectionType.TKP in availableSections) add(GridFilter.TKP)
      }
      add(GridFilter.FLAGGED)
      add(GridFilter.UNANSWERED)
    }
  }

  val indexedItems =
    remember(questions, answersByQuestionId, activeFilter) {
      questions.mapIndexedNotNull { idx, q ->
        val ans = answersByQuestionId[q.id]
        val isAnswered = !ans?.selectedOption.isNullOrBlank()
        val isFlagged = ans?.isFlagged == true
        val matches =
          when (activeFilter) {
            GridFilter.ALL -> true
            GridFilter.TWK -> q.section == SectionType.TWK
            GridFilter.TIU -> q.section == SectionType.TIU
            GridFilter.TKP -> q.section == SectionType.TKP
            GridFilter.FLAGGED -> isFlagged
            GridFilter.UNANSWERED -> !isAnswered
          }
        if (matches) Triple(idx, q, ans) else null
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
    ) {
      Text(
        text = "Navigasi Nomor Soal CAT",
        style = MaterialTheme.typography.titleLarge,
      )
      Spacer(modifier = Modifier.height(8.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        LegendDot(color = catColors.answeredBg, label = "Dijawab")
        LegendDot(color = catColors.flaggedBg, label = "Ragu-ragu")
        LegendDot(color = catColors.unansweredBg, label = "Belum")
      }

      Spacer(modifier = Modifier.height(10.dp))

      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        rowItems(filters) { f ->
          FilterChip(
            selected = activeFilter == f,
            onClick = { activeFilter = f },
            label = { Text(f.label) },
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (indexedItems.isEmpty()) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxWidth().height(160.dp),
        ) {
          Text(
            text = "Tidak ada soal pada filter ini.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 54.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 380.dp),
        ) {
          items(indexedItems, key = { it.second.id }) { (idx, q, ans) ->
            val isCurrent = idx == currentIndex
            val isFlagged = ans?.isFlagged == true
            val isAnswered = !ans?.selectedOption.isNullOrBlank()
            val bg =
              when {
                isFlagged -> catColors.flaggedBg
                isAnswered -> catColors.answeredBg
                else -> catColors.unansweredBg
              }
            val fg =
              when {
                isFlagged -> catColors.flaggedFg
                isAnswered -> catColors.answeredFg
                else -> catColors.unansweredFg
              }

            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(bg)
                  .then(
                    if (isCurrent) {
                      Modifier.border(
                        width = 2.5.dp,
                        color = catColors.currentBorder,
                        shape = RoundedCornerShape(12.dp),
                      )
                    } else {
                      Modifier
                    }
                  )
                  .clickable { onJumpToIndex(idx) }
                  .testTag("grid_cell_${idx + 1}"),
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "${idx + 1}",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = fg,
                )
                if (isAnswered) {
                  Text(
                    text = ans?.selectedOption.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.85f),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier =
        Modifier.size(12.dp)
          .clip(RoundedCornerShape(4.dp))
          .background(color)
          .border(0.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
