package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.rounded.WarningAmber
import com.example.R
import com.example.ai.AiStreamUiState
import com.example.model.ExamResultSummary
import com.example.model.SectionType
import com.example.model.ThemeMode
import com.example.ui.components.AiResultCoachCard
import com.example.ui.components.SectionBadge
import com.example.ui.components.SubtopicMasteryBar
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.components.formatDurationTimer
import com.example.ui.theme.LocalCatColors
import com.example.ui.theme.ScoreMonoStyle
import com.example.ui.viewmodel.ResultUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultAnalysisScreen(
  uiState: ResultUiState,
  themeMode: ThemeMode,
  onToggleTheme: () -> Unit,
  onBackHome: () -> Unit,
  onOpenReview: () -> Unit,
  onPracticeSubtopic: (SectionType, String) -> Unit,
  aiAnalysisState: AiStreamUiState = AiStreamUiState.Idle,
  onRequestAiAnalysis: (ExamResultSummary) -> Unit = {},
  onRefreshAiAnalysis: (ExamResultSummary) -> Unit = {},
) {
  var selectedSectionFilter by remember { mutableStateOf<SectionType?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        navigationIcon = {
          IconButton(onClick = onBackHome, modifier = Modifier.testTag("result_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        title = {
          Text(
            text = "Hasil & Analisis Skor",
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

    val summary = uiState.summary
    if (summary == null) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        Text("Data hasil ujian tidak ditemukan.")
      }
      return@Scaffold
    }

    val filteredSubtopics =
      remember(summary, selectedSectionFilter) {
        val list =
          if (selectedSectionFilter == null) summary.subtopicAnalyses
          else summary.subtopicAnalyses.filter { it.section == selectedSectionFilter }
        list.sortedBy { it.scorePercentage }
      }

    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      ) {
        item(key = "verdict_banner") {
          ResultVerdictBanner(summary = summary)
        }

        item(key = "section_scores") {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (summary.twkMax > 0) {
              SectionScoreCard(
                section = SectionType.TWK,
                score = summary.twkScore,
                maxScore = summary.twkMax,
                passingGrade = if (summary.isOfficialPassingChecked) SectionType.TWK.passingGrade else null,
                passed = summary.twkPassed,
              )
            }
            if (summary.tiuMax > 0) {
              SectionScoreCard(
                section = SectionType.TIU,
                score = summary.tiuScore,
                maxScore = summary.tiuMax,
                passingGrade = if (summary.isOfficialPassingChecked) SectionType.TIU.passingGrade else null,
                passed = summary.tiuPassed,
              )
            }
            if (summary.tkpMax > 0) {
              SectionScoreCard(
                section = SectionType.TKP,
                score = summary.tkpScore,
                maxScore = summary.tkpMax,
                passingGrade = if (summary.isOfficialPassingChecked) SectionType.TKP.passingGrade else null,
                passed = summary.tkpPassed,
              )
            }
          }
        }

        item(key = "action_buttons") {
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Button(
              onClick = onOpenReview,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(50.dp).testTag("open_review_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.MenuBook,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Pembahasan")
            }
            OutlinedButton(
              onClick = onBackHome,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(50.dp).testTag("result_home_button"),
            ) {
              Text("Beranda")
            }
          }
        }

        item(key = "ai_coach_card") {
          AiResultCoachCard(
            streamState = aiAnalysisState,
            onRequestAnalysis = { onRequestAiAnalysis(summary) },
            onRefreshAnalysis = { onRefreshAiAnalysis(summary) },
          )
        }

        item(key = "subtopic_header") {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Analisis Skor per Subtopik",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Diurutkan dari persentase terendah agar prioritas belajar langsung terlihat.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val presentSections = summary.subtopicAnalyses.map { it.section }.distinct()
            if (presentSections.size > 1) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = selectedSectionFilter == null,
                  onClick = { selectedSectionFilter = null },
                  label = { Text("Semua") },
                )
                presentSections.forEach { sec ->
                  FilterChip(
                    selected = selectedSectionFilter == sec,
                    onClick = { selectedSectionFilter = sec },
                    label = { Text(sec.code) },
                  )
                }
              }
            }
          }
        }

        items(filteredSubtopics, key = { "sub_res_${it.section}_${it.subtopic}" }) { analysis ->
          SubtopicMasteryBar(
            analysis = analysis,
            onPracticeClick = { onPracticeSubtopic(analysis.section, analysis.subtopic) },
          )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
      }
    }
  }
}

@Composable
private fun ResultVerdictBanner(summary: ExamResultSummary) {
  val catColors = LocalCatColors.current
  val bg = if (summary.passedOverall) catColors.passBg else catColors.failBg
  val fg = if (summary.passedOverall) catColors.passFg else catColors.failFg

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = bg,
    border = BorderStroke(1.5.dp, fg.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().testTag("result_verdict_card"),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector =
            if (summary.passedOverall) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
          contentDescription = null,
          tint = fg,
          modifier = Modifier.size(26.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            if (summary.isOfficialPassingChecked) {
              if (summary.passedOverall) "MEMENUHI PASSING GRADE SKD"
              else "BELUM MEMENUHI PASSING GRADE"
            } else {
              if (summary.passedOverall) "TARGET LATIHAN TERCAPAI"
              else "PERLU LATIHAN TAMBAHAN"
            },
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = fg,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column {
          Text(
            text = "Total Skor",
            style = MaterialTheme.typography.labelMedium,
            color = fg.copy(alpha = 0.85f),
          )
          Text(
            text = "${summary.totalScore} / ${summary.totalMax}",
            style = ScoreMonoStyle,
            color = fg,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "Terjawab: ${summary.answeredCount}/${summary.totalCount}",
            style = MaterialTheme.typography.bodySmall,
            color = fg,
          )
          Text(
            text = "Durasi: ${formatDurationTimer(summary.durationUsedSeconds)}",
            style = MaterialTheme.typography.bodySmall,
            color = fg,
          )
        }
      }
    }
  }
}

@Composable
private fun SectionScoreCard(
  section: SectionType,
  score: Int,
  maxScore: Int,
  passingGrade: Int?,
  passed: Boolean,
) {
  val catColors = LocalCatColors.current
  val ratio = if (maxScore > 0) (score.toFloat() / maxScore.toFloat()).coerceIn(0f, 1f) else 0f
  val statusColor = if (passed) catColors.passFg else catColors.failFg

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          SectionBadge(section = section)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = section.fullName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (passed) catColors.passBg else catColors.failBg,
        ) {
          Text(
            text = if (passed) "LULUS" else "BELUM",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Box(
          modifier =
            Modifier.fillMaxHeight()
              .fillMaxWidth(ratio.coerceAtLeast(0.02f))
              .clip(RoundedCornerShape(5.dp))
              .background(statusColor)
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Skor Anda: $score / $maxScore",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold,
        )
        if (passingGrade != null) {
          Text(
            text = "Ambang Batas: $passingGrade",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
