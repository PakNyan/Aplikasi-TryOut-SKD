package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.model.SectionType
import com.example.ui.components.CatMainBottomBar
import com.example.ui.components.CatOfficialTopBar
import com.example.ui.components.MainNavTab
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MateriScreen(
  uiState: HomeUiState,
  onToggleTheme: () -> Unit,
  onStartSubtopicDrill: (SectionType, String, Int?, Boolean) -> Unit,
  onOpenStrategy: () -> Unit,
  onNavigateTab: (MainNavTab) -> Unit,
) {
  var selectedSubtopicTab by remember { mutableStateOf(SectionType.TWK) }
  var pendingSubtopicDialog by remember {
    mutableStateOf<Pair<SectionType, Pair<String, Int>>?>(null)
  }

  val totalSubtopics = uiState.subtopicsBySection.values.sumOf { it.size }

  Scaffold(
    topBar = {
      CatOfficialTopBar(
        title = "Materi & Bank Soal",
        subtitle =
          if (totalSubtopics > 0) "$totalSubtopics Subtopik TWK · TIU · TKP"
          else "Subtopik TWK · TIU · TKP",
        themeMode = uiState.themeMode,
        actions = {
          IconButton(
            onClick = onOpenStrategy,
            modifier = Modifier.testTag("materi_strategy_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Lightbulb,
              contentDescription = stringResource(R.string.cd_strategy),
            )
          }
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
        currentTab = MainNavTab.MATERI,
        onSelectTab = onNavigateTab,
      )
    },
  ) { innerPadding ->
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
        SecondaryTabRow(
          selectedTabIndex = SectionType.entries.indexOf(selectedSubtopicTab),
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          SectionType.entries.forEach { sec ->
            val count = uiState.subtopicsBySection[sec]?.size ?: 0
            Tab(
              selected = selectedSubtopicTab == sec,
              onClick = { selectedSubtopicTab = sec },
              text = {
                Text(
                  text = "${sec.code} ($count)",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              },
              modifier = Modifier.testTag("subtopic_tab_${sec.code}"),
            )
          }
        }

        val currentSubtopics = uiState.subtopicsBySection[selectedSubtopicTab].orEmpty()
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          item(key = "strategy_banner") {
            Surface(
              onClick = onOpenStrategy,
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth().testTag("strategy_banner_button"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(22.dp),
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = "Panduan & Strategi CAT BKN",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Text(
                      text = "Tips lulus Passing Grade TWK 65 · TIU 80 · TKP 166",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                    )
                  }
                }
                Icon(
                  imageVector = Icons.Rounded.ChevronRight,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }
            }
          }

          itemsIndexed(
            currentSubtopics,
            key = { _, pair -> "${selectedSubtopicTab}_${pair.first}" },
          ) { _, (subtopic, count) ->
            Surface(
              onClick = {
                pendingSubtopicDialog = selectedSubtopicTab to (subtopic to count)
              },
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
              modifier = Modifier.fillMaxWidth().testTag("subtopic_item_$subtopic"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = subtopic,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "$count soal tersedia",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                  contentAlignment = Alignment.Center,
                  modifier =
                    Modifier.size(36.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(MaterialTheme.colorScheme.primaryContainer),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Mulai latihan $subtopic",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }

          item { Spacer(modifier = Modifier.height(8.dp)) }
        }
      }
    }
  }

  pendingSubtopicDialog?.let { (section, pair) ->
    val (subtopic, total) = pair
    var isUntimed by remember(subtopic) { mutableStateOf(false) }
    AlertDialog(
      onDismissRequest = { pendingSubtopicDialog = null },
      title = { Text(subtopic) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Tersedia $total soal pada subtopik ${section.code}.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { isUntimed = !isUntimed },
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                  imageVector = Icons.Rounded.AllInclusive,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = "Tanpa Batas Waktu",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                  )
                  Text(
                    text = "Kerjakan tanpa timer mundur",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = isUntimed,
                onCheckedChange = { isUntimed = it },
                modifier = Modifier.testTag("subtopic_untimed_switch"),
              )
            }
          }
          if (total > 10) {
            FilledTonalButton(
              onClick = {
                pendingSubtopicDialog = null
                onStartSubtopicDrill(section, subtopic, 10, isUntimed)
              },
              modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
              Text(
                if (isUntimed) "Latihan Acak 10 Soal (Bebas Waktu)"
                else "Latihan Acak 10 Soal (10 Menit)",
              )
            }
          }
          Button(
            onClick = {
              pendingSubtopicDialog = null
              onStartSubtopicDrill(section, subtopic, null, isUntimed)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Text("Kerjakan Semua ($total Soal)")
          }
        }
      },
      confirmButton = {},
      dismissButton = {
        TextButton(onClick = { pendingSubtopicDialog = null }) { Text("Batal") }
      },
    )
  }
}
