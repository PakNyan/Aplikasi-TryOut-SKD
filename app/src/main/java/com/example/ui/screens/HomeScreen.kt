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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.db.ExamSessionEntity
import com.example.model.SectionType
import com.example.ui.components.CatMainBottomBar
import com.example.ui.components.CatOfficialTopBar
import com.example.ui.components.MainNavTab
import com.example.ui.components.SubtopicMasteryBar
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.components.formatDurationTimer
import com.example.ui.theme.CatEmerald
import com.example.ui.theme.CatGoldBright
import com.example.ui.theme.CatNavy
import com.example.ui.theme.CatNavyBright
import com.example.ui.theme.CatNavyDark
import com.example.ui.theme.LocalCatColors
import com.example.ui.viewmodel.HomeUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  uiState: HomeUiState,
  onToggleTheme: () -> Unit,
  onStartOfficialTryout: (Boolean) -> Unit,
  onResumeSession: (Long) -> Unit,
  onDeleteSession: (Long) -> Unit,
  onStartSectionPractice: (SectionType, Int, Boolean) -> Unit,
  onStartSubtopicDrill: (SectionType, String, Int?, Boolean) -> Unit,
  onOpenHistory: () -> Unit,
  onOpenStrategy: () -> Unit,
  onOpenAiTutor: () -> Unit,
  onNavigateTab: (MainNavTab) -> Unit,
) {
  var pendingSectionDialog by remember { mutableStateOf<SectionType?>(null) }

  Scaffold(
    topBar = {
      CatOfficialTopBar(
        title = stringResource(R.string.app_name),
        subtitle = stringResource(R.string.app_subtitle),
        themeMode = uiState.themeMode,
        actions = {
          IconButton(
            onClick = onOpenStrategy,
            modifier = Modifier.testTag("strategy_button"),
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
        currentTab = MainNavTab.BERANDA,
        onSelectTab = onNavigateTab,
      )
    },
  ) { innerPadding ->
    if (!uiState.isBankReady) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator()
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Memuat 1.100 Bank Soal SKD 2026...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      return@Scaffold
    }

    val masteryBySection =
      remember(uiState.overallSubtopicAnalyses) {
        SectionType.entries.associateWith { sec ->
          val items = uiState.overallSubtopicAnalyses.filter { it.section == sec }
          if (items.isEmpty()) 0f
          else {
            val earned = items.sumOf { it.scoreEarned }
            val max = items.sumOf { it.maxScore }
            if (max > 0) earned.toFloat() / max.toFloat() else 0f
          }
        }
      }

    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      ) {
        if (uiState.activeSessions.isNotEmpty()) {
          item(key = "active_header") {
            Text(
              text = "Lanjutkan Sesi Terakhir",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          items(uiState.activeSessions, key = { "active_${it.id}" }) { session ->
            ActiveSessionCard(
              session = session,
              onResume = { onResumeSession(session.id) },
              onDelete = { onDeleteSession(session.id) },
            )
          }
        }

        item(key = "hero_tryout") {
          TryoutHeroCard(
            totalBankQuestions = uiState.totalBankQuestions,
            onStartTimed = { onStartOfficialTryout(false) },
            onStartUntimed = { onStartOfficialTryout(true) },
          )
        }

        item(key = "ai_tutor_banner") {
          AiTutorHomeBanner(onClick = onOpenAiTutor)
        }

        item(key = "section_practice_header") {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Latihan Per Bagian SKD",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text = "Pilih bidang untuk latihan fokus atau uji per subtopik",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            val totalSubtopics = uiState.subtopicsBySection.values.sumOf { it.size }
            TextButton(
              onClick = { onNavigateTab(MainNavTab.MATERI) },
              modifier = Modifier.testTag("explore_all_subtopics_button"),
            ) {
              Text(if (totalSubtopics > 0) "$totalSubtopics Subtopik" else "Subtopik")
            }
          }
        }

        item(key = "section_twk") {
          OfficialSectionCard(
            section = SectionType.TWK,
            totalCount = 300,
            masteryRatio = masteryBySection[SectionType.TWK] ?: 0f,
            accentColor = LocalCatColors.current.twkAccent,
            icon = Icons.Rounded.AccountBalance,
            onClick = { pendingSectionDialog = SectionType.TWK },
          )
        }

        item(key = "section_tiu") {
          OfficialSectionCard(
            section = SectionType.TIU,
            totalCount = 350,
            masteryRatio = masteryBySection[SectionType.TIU] ?: 0f,
            accentColor = CatEmerald,
            icon = Icons.Rounded.Psychology,
            onClick = { pendingSectionDialog = SectionType.TIU },
          )
        }

        item(key = "section_tkp") {
          OfficialSectionCard(
            section = SectionType.TKP,
            totalCount = 450,
            masteryRatio = masteryBySection[SectionType.TKP] ?: 0f,
            accentColor = LocalCatColors.current.tiuAccent,
            icon = Icons.Rounded.Groups,
            onClick = { pendingSectionDialog = SectionType.TKP },
          )
        }

        if (uiState.overallSubtopicAnalyses.isNotEmpty()) {
          item(key = "weak_subtopics_header") {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Prioritas Latihan Tambahan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              TextButton(onClick = onOpenHistory) {
                Text("Riwayat")
              }
            }
          }
          val weakest =
            uiState.overallSubtopicAnalyses.sortedBy { it.scorePercentage }.take(3)
          items(weakest, key = { "weak_${it.section}_${it.subtopic}" }) { item ->
            SubtopicMasteryBar(
              analysis = item,
              onPracticeClick = { onStartSubtopicDrill(item.section, item.subtopic, 15, true) },
            )
          }
        }

        item { Spacer(modifier = Modifier.height(6.dp)) }
      }
    }
  }

  pendingSectionDialog?.let { section ->
    var isUntimed by remember(section) { mutableStateOf(false) }
    val standardCount = section.officialTryoutCount
    val maxBank =
      when (section) {
        SectionType.TWK -> 300
        SectionType.TIU -> 350
        SectionType.TKP -> 450
      }
    AlertDialog(
      onDismissRequest = { pendingSectionDialog = null },
      title = { Text("Latihan ${section.code}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "${section.fullName} • Ambang batas ${section.passingGrade}.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          UntimedToggleRow(
            checked = isUntimed,
            onCheckedChange = { isUntimed = it },
            testTag = "section_untimed_switch",
          )
          FilledTonalButton(
            onClick = {
              pendingSectionDialog = null
              onStartSectionPractice(section, 15, isUntimed)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Text("Latihan Cepat — 15 Soal")
          }
          Button(
            onClick = {
              pendingSectionDialog = null
              onStartSectionPractice(section, standardCount, isUntimed)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Text("Paket Standar — $standardCount Soal")
          }
          OutlinedButton(
            onClick = {
              pendingSectionDialog = null
              onStartSectionPractice(section, maxBank, isUntimed)
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
          ) {
            Text("Semua Bank ${section.code} — $maxBank Soal")
          }
        }
      },
      confirmButton = {},
      dismissButton = {
        TextButton(onClick = { pendingSectionDialog = null }) { Text("Batal") }
      },
    )
  }
}

@Composable
private fun TryoutHeroCard(
  totalBankQuestions: Int,
  onStartTimed: () -> Unit,
  onStartUntimed: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.linearGradient(
              colors = listOf(CatNavyDark, CatNavy, CatNavyBright),
            )
          )
          .padding(20.dp),
    ) {
      Column {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = CatGoldBright.copy(alpha = 0.2f),
          border = BorderStroke(1.dp, CatGoldBright.copy(alpha = 0.5f)),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = CatGoldBright,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "STANDAR CAT BKN 2026",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = CatGoldBright,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "Persiapan CPNS 2026",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Simulasi Resmi 110 Soal (30 TWK • 35 TIU • 45 TKP)",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.85f),
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          HeroInfoPill(label = "$totalBankQuestions Bank", modifier = Modifier.weight(1f))
          HeroInfoPill(label = "100 Menit", modifier = Modifier.weight(1f))
          HeroInfoPill(label = "PG 311/550", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = onStartTimed,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = CatGoldBright,
              contentColor = CatNavyDark,
            ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("start_official_tryout_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Mulai Tryout Resmi (100 Menit)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
          onClick = onStartUntimed,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_untimed_tryout_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AllInclusive,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Tryout Tanpa Batas Waktu",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun HeroInfoPill(
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color.White.copy(alpha = 0.13f),
    modifier = modifier,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AiTutorHomeBanner(onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth().testTag("home_ai_tutor_card"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primary),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Tutor AI SKD",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Dapatkan review materi, trik cepat & konsultasi soal",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = stringResource(R.string.cd_ai_tutor),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun OfficialSectionCard(
  section: SectionType,
  totalCount: Int,
  masteryRatio: Float,
  accentColor: Color,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth().testTag("section_card_${section.code}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(16.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.14f)),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(24.dp),
        )
      }
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "${section.code} • ${section.fullName}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = accentColor.copy(alpha = 0.12f),
          ) {
            Text(
              text = "$totalCount SOAL",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = accentColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
          ) {
            if (masteryRatio > 0f) {
              Box(
                modifier =
                  Modifier.fillMaxHeight()
                    .fillMaxWidth(masteryRatio.coerceIn(0.03f, 1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(accentColor),
              )
            }
          }
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text =
              if (masteryRatio > 0f) "${(masteryRatio * 100f).roundToInt()}%"
              else "PG ${section.passingGrade}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (masteryRatio > 0f) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun ActiveSessionCard(
  session: ExamSessionEntity,
  onResume: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = session.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text =
            if (session.isUntimed) {
              "Nomor ${session.currentIndex + 1}/${session.questionIds.size} • Tanpa batas waktu"
            } else {
              "Nomor ${session.currentIndex + 1}/${session.questionIds.size} • Sisa ${formatDurationTimer(session.remainingSeconds)}"
            },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
        )
      }
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Hapus sesi tersimpan",
          tint = MaterialTheme.colorScheme.onTertiaryContainer,
        )
      }
      Button(
        onClick = onResume,
        modifier = Modifier.height(44.dp).testTag("resume_session_${session.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(stringResource(R.string.action_resume))
      }
    }
  }
}

@Composable
private fun UntimedToggleRow(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .clickable { onCheckedChange(!checked) },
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
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.testTag(testTag),
      )
    }
  }
}
