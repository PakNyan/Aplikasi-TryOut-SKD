package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SectionType
import com.example.model.SubtopicAnalysis
import com.example.model.ThemeMode
import com.example.ui.theme.LocalCatColors
import com.example.ui.theme.TimerTextStyle
import java.util.Locale
import kotlin.math.roundToInt

fun formatDurationTimer(totalSeconds: Int): String {
  val safe = totalSeconds.coerceAtLeast(0)
  val hours = safe / 3600
  val mins = (safe % 3600) / 60
  val secs = safe % 60
  return if (hours > 0) {
    String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
  } else {
    String.format(Locale.US, "%02d:%02d", mins, secs)
  }
}

@Composable
fun ThemeToggleIconButton(
  themeMode: ThemeMode,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
  tintWhite: Boolean = false,
) {
  val isDark = themeMode == ThemeMode.DARK
  IconButton(
    onClick = onToggle,
    modifier = modifier.testTag("theme_toggle_button"),
  ) {
    Icon(
      imageVector = if (isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
      contentDescription = stringResource(R.string.cd_toggle_theme),
      tint = if (tintWhite) Color.White else MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun SectionBadge(
  section: SectionType,
  modifier: Modifier = Modifier,
) {
  val catColors = LocalCatColors.current
  val accent =
    when (section) {
      SectionType.TWK -> catColors.twkAccent
      SectionType.TIU -> catColors.tiuAccent
      SectionType.TKP -> catColors.tkpAccent
    }
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = accent.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Text(
      text = section.code,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = accent,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun CountdownTimerPill(
  remainingSeconds: Int,
  isUntimed: Boolean = false,
  modifier: Modifier = Modifier,
) {
  if (isUntimed) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.secondaryContainer,
      modifier = modifier.testTag("untimed_mode_pill"),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.AllInclusive,
          contentDescription = "Tanpa batas waktu",
          tint = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text = "Bebas Waktu",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
    }
    return
  }

  val isCritical = remainingSeconds <= 180
  val isWarning = remainingSeconds in 181..600

  val targetBg =
    when {
      isCritical -> MaterialTheme.colorScheme.errorContainer
      isWarning -> MaterialTheme.colorScheme.tertiaryContainer
      else -> MaterialTheme.colorScheme.primaryContainer
    }
  val targetFg =
    when {
      isCritical -> MaterialTheme.colorScheme.onErrorContainer
      isWarning -> MaterialTheme.colorScheme.onTertiaryContainer
      else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

  val bg by animateColorAsState(targetValue = targetBg, label = "timerBg")
  val fg by animateColorAsState(targetValue = targetFg, label = "timerFg")

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bg,
    modifier = modifier.testTag("countdown_timer_pill"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Timer,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = formatDurationTimer(remainingSeconds),
        style = TimerTextStyle,
        color = fg,
      )
    }
  }
}

@Composable
fun SubtopicMasteryBar(
  analysis: SubtopicAnalysis,
  onPracticeClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val catColors = LocalCatColors.current
  val pct = (analysis.scorePercentage * 100f).roundToInt()
  val barColor =
    when {
      pct >= 75 -> catColors.passFg
      pct >= 55 -> MaterialTheme.colorScheme.tertiary
      else -> catColors.failFg
    }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          SectionBadge(section = analysis.section)
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = analysis.subtopic,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "$pct%",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = barColor,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(9.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Box(
          modifier =
            Modifier.fillMaxHeight()
              .fillMaxWidth(analysis.scorePercentage.coerceIn(0.02f, 1f))
              .clip(RoundedCornerShape(5.dp))
              .background(barColor)
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        val detailLabel =
          if (analysis.section == SectionType.TKP) {
            String.format(
              Locale.US,
              "Skor %d/%d • Rata-rata %.1f/5 (%d soal)",
              analysis.scoreEarned,
              analysis.maxScore,
              analysis.avgTkpPoints,
              analysis.totalQuestions,
            )
          } else {
            "Benar ${analysis.correctCount}/${analysis.totalQuestions} • Skor ${analysis.scoreEarned}/${analysis.maxScore}"
          }
        Text(
          text = detailLabel,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )

        if (onPracticeClick != null) {
          Spacer(modifier = Modifier.width(8.dp))
          FilledTonalButton(
            onClick = onPracticeClick,
            modifier = Modifier.height(36.dp).testTag("practice_subtopic_${analysis.subtopic}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text("Latih", style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }
  }
}
