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
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.db.ExamSessionEntity
import com.example.model.SectionType
import com.example.ui.components.CatMainBottomBar
import com.example.ui.components.CatOfficialTopBar
import com.example.ui.components.MainNavTab
import com.example.ui.components.SubtopicMasteryBar
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.theme.LocalCatColors
import com.example.ui.viewmodel.HomeUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
  uiState: HomeUiState,
  onToggleTheme: () -> Unit,
  onOpenResult: (Long) -> Unit,
  onDeleteSession: (Long) -> Unit,
  onPracticeSubtopic: (SectionType, String) -> Unit,
  onNavigateTab: (MainNavTab) -> Unit,
) {
  Scaffold(
    topBar = {
      CatOfficialTopBar(
        title = "Riwayat & Statistik",
        subtitle = "Evaluasi Hasil Pengerjaan",
        themeMode = uiState.themeMode,
        actions = {
          ThemeToggleIconButton(
            themeMode = uiState.themeMode,
            onToggle = onToggleTheme,
            tintWhite = true,
          )
        },
      )
    },
    bottomBar = {
      CatMainBottomBar(
        currentTab = MainNavTab.RIWAYAT,
        onSelectTab = onNavigateTab,
      )
    },
  ) { innerPadding ->
    if (uiState.completedSessions.isEmpty()) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(28.dp),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.Assessment,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(48.dp),
          )
          Text(
            text = "Belum Ada Riwayat Tryout",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text =
              "Selesaikan satu paket Tryout atau Latihan Subtopik untuk melihat rincian skor dan analisis kemampuan.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
      return@Scaffold
    }

    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      ) {
        item(key = "history_list_header") {
          Text(
            text = "Selesai Dikerjakan (${uiState.completedSessions.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        items(uiState.completedSessions, key = { "hist_${it.id}" }) { session ->
          CompletedSessionCard(
            session = session,
            onClick = { onOpenResult(session.id) },
            onDelete = { onDeleteSession(session.id) },
          )
        }

        if (uiState.overallSubtopicAnalyses.isNotEmpty()) {
          item(key = "aggregate_header") {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Penguasaan per Subtopik",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          val sorted = uiState.overallSubtopicAnalyses.sortedBy { it.scorePercentage }
          items(sorted, key = { "agg_${it.section}_${it.subtopic}" }) { analysis ->
            SubtopicMasteryBar(
              analysis = analysis,
              onPracticeClick = { onPracticeSubtopic(analysis.section, analysis.subtopic) },
            )
          }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
      }
    }
  }
}

@Composable
private fun CompletedSessionCard(
  session: ExamSessionEntity,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val catColors = LocalCatColors.current
  val dateText =
    remember(session.completedAtMillis) {
      val millis = session.completedAtMillis ?: session.updatedAtMillis
      SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(millis))
    }
  val maxPossible = session.questionIds.size * 5

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("history_item_${session.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = session.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (session.passedOverall) catColors.passBg else catColors.failBg,
          ) {
            Text(
              text = if (session.passedOverall) "LULUS" else "BELUM",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (session.passedOverall) catColors.passFg else catColors.failFg,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Skor ${session.totalScore}/$maxPossible • TWK ${session.twkScore} • TIU ${session.tiuScore} • TKP ${session.tkpScore}",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = dateText,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Hapus riwayat",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
