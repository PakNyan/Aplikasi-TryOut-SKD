package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.model.CalloutKind
import com.example.model.ChecklistItem
import com.example.model.StudyBlock
import com.example.ui.theme.CatCrimson
import com.example.ui.theme.CatEmerald
import com.example.ui.theme.CatGold
import com.example.ui.theme.CatNavy
import com.example.ui.theme.LocalCatColors

fun parseStudyAnnotatedText(raw: String): AnnotatedString =
  buildAnnotatedString {
    var i = 0
    val n = raw.length
    while (i < n) {
      if (i + 1 < n && raw[i] == '*' && raw[i + 1] == '*') {
        val end = raw.indexOf("**", startIndex = i + 2)
        if (end != -1) {
          pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
          append(raw.substring(i + 2, end))
          pop()
          i = end + 2
          continue
        }
      }
      if (raw[i] == '*') {
        val end = raw.indexOf('*', startIndex = i + 1)
        if (end != -1) {
          pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
          append(raw.substring(i + 1, end))
          pop()
          i = end + 1
          continue
        }
      }
      append(raw[i])
      i++
    }
  }

@Composable
fun StudyBlockView(
  block: StudyBlock,
  accentColor: Color,
  checkedItemIds: Set<String>,
  onToggleChecklist: (String) -> Unit,
) {
  when (block) {
    is StudyBlock.Subheading -> {
      Text(
        text = block.text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = accentColor,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
      )
    }

    is StudyBlock.Paragraph -> {
      val annotated = remember(block.text) { parseStudyAnnotatedText(block.text) }
      Text(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    is StudyBlock.BulletList -> {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        block.items.forEachIndexed { idx, item ->
          val annotated = remember(item) { parseStudyAnnotatedText(item) }
          Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = if (block.numbered) "${idx + 1}." else "•",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = accentColor,
              modifier = Modifier.width(if (block.numbered) 22.dp else 14.dp),
            )
            Text(
              text = annotated,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    is StudyBlock.Callout -> {
      StudyCalloutCard(callout = block)
    }

    is StudyBlock.Table -> {
      StudyTableCard(table = block, headerColor = accentColor)
    }

    is StudyBlock.Checklist -> {
      StudyChecklistCard(
        items = block.items,
        checkedItemIds = checkedItemIds,
        accentColor = accentColor,
        onToggleChecklist = onToggleChecklist,
      )
    }
  }
}

@Composable
private fun StudyCalloutCard(callout: StudyBlock.Callout) {
  val catColors = LocalCatColors.current
  val (containerColor, contentColor, borderColor, icon) =
    when (callout.kind) {
      CalloutKind.JEMBATAN_KELEDAI ->
        Quad(
          catColors.passBg,
          catColors.passFg,
          CatEmerald.copy(alpha = 0.45f),
          Icons.Rounded.AutoFixHigh,
        )
      CalloutKind.CATATAN_PENTING ->
        Quad(
          catColors.flaggedBg,
          catColors.flaggedFg,
          CatGold.copy(alpha = 0.45f),
          Icons.Outlined.Info,
        )
      CalloutKind.LAMPU_MERAH ->
        Quad(
          catColors.failBg,
          catColors.failFg,
          CatCrimson.copy(alpha = 0.45f),
          Icons.Rounded.WarningAmber,
        )
    }

  val annotatedBody = remember(callout.body) { parseStudyAnnotatedText(callout.body) }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = containerColor.copy(alpha = 0.72f),
    border = BorderStroke(1.dp, borderColor),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.Top,
      modifier = Modifier.padding(12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(18.dp).padding(top = 1.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = callout.title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = contentColor,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = annotatedBody,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun StudyTableCard(
  table: StudyBlock.Table,
  headerColor: Color,
) {
  val colCount = table.headers.size
  val useHorizontalScroll = colCount >= 4 && !table.compactColumns
  val weights =
    remember(table.headers, table.rows) {
      when (colCount) {
        2 -> {
          val maxFirstLen = table.rows.maxOfOrNull { it.firstOrNull()?.length ?: 0 } ?: 12
          if (maxFirstLen <= 14) listOf(0.30f, 0.70f)
          else if (maxFirstLen <= 22) listOf(0.38f, 0.62f)
          else listOf(0.46f, 0.54f)
        }
        3 -> {
          val maxFirstLen = table.rows.maxOfOrNull { it.firstOrNull()?.length ?: 0 } ?: 12
          if (maxFirstLen <= 6) listOf(0.16f, 0.42f, 0.42f)
          else if (maxFirstLen <= 14) listOf(0.24f, 0.38f, 0.38f)
          else listOf(0.32f, 0.34f, 0.34f)
        }
        else -> List(colCount) { 1f / colCount.coerceAtLeast(1) }
      }
    }

  val tableContent: @Composable () -> Unit = {
    Column(modifier = if (useHorizontalScroll) Modifier.width(560.dp) else Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(CatNavy)
            .padding(horizontal = 10.dp, vertical = 8.dp),
      ) {
        table.headers.forEachIndexed { idx, header ->
          Text(
            text = header,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(weights[idx]).padding(end = 6.dp),
          )
        }
      }

      table.rows.forEachIndexed { rowIdx, row ->
        if (rowIdx > 0) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        }
        val rowBg =
          if (rowIdx % 2 == 1) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
          else MaterialTheme.colorScheme.surface
        Row(
          verticalAlignment = Alignment.Top,
          modifier =
            Modifier.fillMaxWidth()
              .background(rowBg)
              .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
          row.forEachIndexed { colIdx, cell ->
            val cellModifier = Modifier.weight(weights.getOrElse(colIdx) { 1f }).padding(end = 6.dp)
            if (containsFiguralGlyph(cell)) {
              FiguralExpressionRow(
                text = cell,
                symbolSize = 18.dp,
                modifier = cellModifier,
              )
            } else {
              val annotated = remember(cell) { parseStudyAnnotatedText(cell) }
              Text(
                text = annotated,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (colIdx == 0) FontWeight.SemiBold else FontWeight.Normal,
                color =
                  if (colIdx == 0) headerColor.copy(alpha = 0.95f)
                  else MaterialTheme.colorScheme.onSurface,
                modifier = cellModifier,
              )
            }
          }
        }
      }
    }
  }

  Surface(
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)),
  ) {
    if (useHorizontalScroll) {
      Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
        tableContent()
      }
    } else {
      tableContent()
    }
  }
}

@Composable
private fun StudyChecklistCard(
  items: List<ChecklistItem>,
  checkedItemIds: Set<String>,
  accentColor: Color,
  onToggleChecklist: (String) -> Unit,
) {
  val doneCount = items.count { it.id in checkedItemIds }
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = "Progres selesai: $doneCount dari ${items.size}",
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = accentColor,
    )
    items.forEach { item ->
      val checked = item.id in checkedItemIds
      Surface(
        shape = RoundedCornerShape(10.dp),
        color =
          if (checked) LocalCatColors.current.passBg.copy(alpha = 0.5f)
          else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border =
          BorderStroke(
            width = 1.dp,
            color =
              if (checked) CatEmerald.copy(alpha = 0.45f)
              else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
          ),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onToggleChecklist(item.id) }
            .testTag("checklist_${item.id}"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.heightIn(min = 48.dp).padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
          Icon(
            imageVector =
              if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
            contentDescription = if (checked) "Selesai" else "Belum selesai",
            tint = if (checked) CatEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = item.label,
            style = MaterialTheme.typography.bodySmall,
            color =
              if (checked) MaterialTheme.colorScheme.onSurfaceVariant
              else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

private data class Quad<A, B, C, D>(
  val first: A,
  val second: B,
  val third: C,
  val fourth: D,
)
