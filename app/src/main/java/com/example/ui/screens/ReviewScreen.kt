package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.db.SessionAnswerEntity
import com.example.model.Question
import com.example.model.SectionType
import com.example.model.ThemeMode
import com.example.ui.components.FiguralExpressionRow
import com.example.ui.components.FiguralStemView
import com.example.ui.components.QuestionAiTutorSheet
import com.example.ui.components.SectionBadge
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.components.containsFiguralGlyph
import com.example.ui.theme.LocalCatColors
import com.example.ui.viewmodel.QuestionTutorSheetState
import com.example.ui.viewmodel.ResultUiState

private enum class ReviewFilter(val label: String) {
  ALL("Semua"),
  WRONG_OR_LOW("Salah / <5"),
  FLAGGED("Ragu-ragu"),
  TWK("TWK"),
  TIU("TIU"),
  TKP("TKP"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
  uiState: ResultUiState,
  themeMode: ThemeMode,
  onToggleTheme: () -> Unit,
  onBack: () -> Unit,
  questionSheetState: QuestionTutorSheetState = QuestionTutorSheetState(),
  onAskAiQuestion: (Int, Question, String?) -> Unit = { _, _, _ -> },
  onDismissAiSheet: () -> Unit = {},
  onSendAiFollowUp: (String) -> Unit = {},
  onRetryAiSheet: () -> Unit = {},
) {
  var activeFilter by remember { mutableStateOf(ReviewFilter.ALL) }

  Scaffold(
    topBar = {
      TopAppBar(
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("review_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        title = {
          Text(
            text = "Pembahasan & Kunci",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        actions = {
          ThemeToggleIconButton(themeMode = themeMode, onToggle = onToggleTheme)
        },
      )
    }
  ) { innerPadding ->
    if (uiState.isLoading) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        CircularProgressIndicator()
      }
      return@Scaffold
    }

    val presentSections = remember(uiState.questions) { uiState.questions.map { it.section }.distinct() }
    val filters = remember(presentSections) {
      buildList {
        add(ReviewFilter.ALL)
        add(ReviewFilter.WRONG_OR_LOW)
        add(ReviewFilter.FLAGGED)
        if (presentSections.size > 1) {
          if (SectionType.TWK in presentSections) add(ReviewFilter.TWK)
          if (SectionType.TIU in presentSections) add(ReviewFilter.TIU)
          if (SectionType.TKP in presentSections) add(ReviewFilter.TKP)
        }
      }
    }

    val itemsList =
      remember(uiState.questions, uiState.answersByQuestionId, activeFilter) {
        uiState.questions.mapIndexedNotNull { idx, q ->
          val ans = uiState.answersByQuestionId[q.id]
          val score = q.scoreForOption(ans?.selectedOption)
          val match =
            when (activeFilter) {
              ReviewFilter.ALL -> true
              ReviewFilter.WRONG_OR_LOW -> score < 5
              ReviewFilter.FLAGGED -> ans?.isFlagged == true
              ReviewFilter.TWK -> q.section == SectionType.TWK
              ReviewFilter.TIU -> q.section == SectionType.TIU
              ReviewFilter.TKP -> q.section == SectionType.TKP
            }
          if (match) Triple(idx + 1, q, ans) else null
        }
      }

    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(filters) { f ->
            FilterChip(
              selected = activeFilter == f,
              onClick = { activeFilter = f },
              label = { Text(f.label) },
            )
          }
        }

        if (itemsList.isEmpty()) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().padding(24.dp),
          ) {
            Text(
              text = "Tidak ada soal pada kategori filter ini.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(itemsList, key = { it.second.id }) { (displayNo, q, ans) ->
              ReviewQuestionCard(
                displayNumber = displayNo,
                question = q,
                answer = ans,
                onAskAi = { onAskAiQuestion(displayNo, q, ans?.selectedOption) },
              )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
          }
        }
      }
    }

    QuestionAiTutorSheet(
      sheetState = questionSheetState,
      onDismiss = onDismissAiSheet,
      onSendFollowUp = onSendAiFollowUp,
      onRetry = onRetryAiSheet,
    )
  }
}

@Composable
private fun ReviewQuestionCard(
  displayNumber: Int,
  question: Question,
  answer: SessionAnswerEntity?,
  onAskAi: () -> Unit,
) {
  val catColors = LocalCatColors.current
  val selectedOption = answer?.selectedOption
  val earnedScore = question.scoreForOption(selectedOption)
  var passageExpanded by remember(question.id) { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Text(
            text = "No. $displayNumber",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.width(8.dp))
          SectionBadge(section = question.section)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = question.subtopic,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
          )
        }
        if (answer?.isFlagged == true) {
          Icon(
            imageVector = Icons.Rounded.Flag,
            contentDescription = "Ditandai ragu",
            tint = catColors.flaggedFg,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color =
            when {
              earnedScore == 5 -> catColors.passBg
              earnedScore >= 3 -> catColors.flaggedBg
              else -> catColors.failBg
            },
        ) {
          Text(
            text =
              if (question.section == SectionType.TKP) "Skor $earnedScore/5"
              else if (earnedScore == 5) "Benar (+5)"
              else if (selectedOption == null) "Kosong (0)"
              else "Salah (0)",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color =
              when {
                earnedScore == 5 -> catColors.passFg
                earnedScore >= 3 -> catColors.flaggedFg
                else -> catColors.failFg
              },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      if (!question.passage.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { passageExpanded = !passageExpanded },
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Bacaan Soal",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Icon(
                imageVector =
                  if (passageExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            AnimatedVisibility(visible = passageExpanded) {
              Text(
                text = question.passage,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp),
              )
            }
          }
        }
      }

      if (question.isFigural || containsFiguralGlyph(question.stem)) {
        FiguralStemView(stem = question.stem)
      } else {
        Text(
          text = question.stem,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("A", "B", "C", "D", "E").forEach { key ->
          val text = question.options[key].orEmpty()
          val isUserPick = selectedOption == key
          val isCorrect =
            if (question.section == SectionType.TKP) question.tkpScores?.get(key) == 5
            else question.correctKey == key
          val tkpScoreVal = question.tkpScores?.get(key)

          val rowBg =
            when {
              isCorrect -> catColors.passBg.copy(alpha = 0.7f)
              isUserPick && !isCorrect && question.section != SectionType.TKP ->
                catColors.failBg.copy(alpha = 0.7f)
              isUserPick -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
              else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            }
          val rowBorder =
            when {
              isCorrect -> catColors.passFg.copy(alpha = 0.6f)
              isUserPick -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = rowBg,
            border = BorderStroke(if (isUserPick || isCorrect) 1.2.dp else 0.7.dp, rowBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.size(26.dp)
                    .clip(CircleShape)
                    .background(
                      if (isUserPick) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surface
                    ),
              ) {
                Text(
                  text = key,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (isUserPick) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Box(modifier = Modifier.weight(1f)) {
                if (containsFiguralGlyph(text)) {
                  FiguralExpressionRow(text = text, symbolSize = 20.dp)
                } else {
                  Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
              if (tkpScoreVal != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color =
                    if (tkpScoreVal == 5) catColors.passFg.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surface,
                ) {
                  Text(
                    text = "Poin $tkpScoreVal",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (tkpScoreVal == 5) catColors.passFg
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                  )
                }
              } else if (isCorrect) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "Kunci benar",
                  tint = catColors.passFg,
                  modifier = Modifier.size(18.dp),
                )
              } else if (isUserPick) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.Rounded.Cancel,
                  contentDescription = "Pilihan Anda salah",
                  tint = catColors.failFg,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.Top,
          modifier = Modifier.padding(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp).padding(top = 2.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text =
                if (question.section == SectionType.TKP) "Pembahasan"
                else "Kunci ${question.correctKey} — Pembahasan",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = question.explanation,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      FilledTonalButton(
        onClick = onAskAi,
        shape = RoundedCornerShape(12.dp),
        modifier =
          Modifier.fillMaxWidth()
            .height(48.dp)
            .testTag("ask_ai_question_${question.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.action_ask_ai_question))
      }
    }
  }
}
