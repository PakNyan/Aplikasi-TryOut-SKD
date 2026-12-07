package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val FIGURAL_GLYPHS =
  setOf(
    '←', '↑', '→', '↓', '↖', '↗', '↘', '↙',
    '■', '□', '▲', '△', '▶', '▼', '▽', '◀',
    '◆', '◇', '○', '●', '◐', '◑', '◒', '◓', '◔', '◕',
    '★', '☆',
  )

fun containsFiguralGlyph(text: String): Boolean = text.any { it in FIGURAL_GLYPHS }

@Composable
fun FiguralStemView(
  stem: String,
  modifier: Modifier = Modifier,
) {
  val lines = stem.lines()
  val matrixLines = lines.filter { it.trimStart().startsWith("Baris ") }

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
    var matrixRendered = false
    for (line in lines) {
      val trimmed = line.trim()
      if (trimmed.isEmpty()) continue
      if (trimmed.startsWith("Baris ")) {
        if (!matrixRendered) {
          FiguralMatrixCard(matrixLines = matrixLines)
          matrixRendered = true
        }
      } else if (containsFiguralGlyph(trimmed)) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          FiguralExpressionRow(
            text = trimmed,
            symbolSize = 24.dp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
          )
        }
      } else {
        Text(
          text = trimmed,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun FiguralMatrixCard(matrixLines: List<String>) {
  val rows =
    matrixLines.map { line ->
      val content = line.substringAfter(":").trim()
      content.split("|").map { it.trim() }
    }
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      rows.forEach { cells ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          cells.forEach { cell ->
            val isQuestionMark = cell == "?"
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.weight(1f)
                  .background(
                    color =
                      if (isQuestionMark) MaterialTheme.colorScheme.tertiaryContainer
                      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                  )
                  .border(
                    width = if (isQuestionMark) 1.5.dp else 1.dp,
                    color =
                      if (isQuestionMark) MaterialTheme.colorScheme.tertiary
                      else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                  )
                  .padding(vertical = 12.dp, horizontal = 6.dp),
            ) {
              if (isQuestionMark) {
                Text(
                  text = "?",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              } else {
                FiguralExpressionRow(text = cell, symbolSize = 22.dp, centered = true)
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FiguralExpressionRow(
  text: String,
  symbolSize: Dp = 20.dp,
  centered: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val contentColor = LocalContentColor.current
  val tokens = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
  FlowRow(
    modifier = modifier,
    horizontalArrangement =
      if (centered) Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
      else Arrangement.spacedBy(10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
  ) {
    tokens.forEach { token ->
      if (containsFiguralGlyph(token)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          token.forEach { ch ->
            if (ch in FIGURAL_GLYPHS) {
              FiguralGlyphCanvas(
                glyph = ch,
                color = contentColor,
                size = symbolSize,
              )
            } else {
              Text(
                text = ch.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
              )
            }
          }
        }
      } else {
        val isPromptMark = token == "?"
        if (isPromptMark) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
          ) {
            Text(
              text = "?",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
            )
          }
        } else {
          Text(
            text = token,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
          )
        }
      }
    }
  }
}

@Composable
fun FiguralGlyphCanvas(
  glyph: Char,
  color: Color,
  size: Dp = 22.dp,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(size)) {
    drawFiguralGlyph(glyph, color)
  }
}

private fun DrawScope.drawFiguralGlyph(glyph: Char, color: Color) {
  val w = size.width
  val h = size.height
  val pad = w * 0.12f
  val inner = w - pad * 2f
  val strokeWidth = (w * 0.10f).coerceAtLeast(1.8f)
  val cx = w / 2f
  val cy = h / 2f
  val r = inner / 2f

  when (glyph) {
    '→' -> drawArrow(cx, cy, r * 0.9f, 0f, color, strokeWidth)
    '↘' -> drawArrow(cx, cy, r * 0.9f, 45f, color, strokeWidth)
    '↓' -> drawArrow(cx, cy, r * 0.9f, 90f, color, strokeWidth)
    '↙' -> drawArrow(cx, cy, r * 0.9f, 135f, color, strokeWidth)
    '←' -> drawArrow(cx, cy, r * 0.9f, 180f, color, strokeWidth)
    '↖' -> drawArrow(cx, cy, r * 0.9f, 225f, color, strokeWidth)
    '↑' -> drawArrow(cx, cy, r * 0.9f, 270f, color, strokeWidth)
    '↗' -> drawArrow(cx, cy, r * 0.9f, 315f, color, strokeWidth)

    '■' -> drawRect(color = color, topLeft = Offset(pad, pad), size = Size(inner, inner))
    '□' ->
      drawRect(
        color = color,
        topLeft = Offset(pad + strokeWidth / 2f, pad + strokeWidth / 2f),
        size = Size(inner - strokeWidth, inner - strokeWidth),
        style = Stroke(width = strokeWidth, join = StrokeJoin.Round),
      )

    '▲' -> drawTriangle(cx, cy, r, pointingAngleDeg = 270f, color = color, filled = true, strokeWidth = strokeWidth)
    '△' -> drawTriangle(cx, cy, r, pointingAngleDeg = 270f, color = color, filled = false, strokeWidth = strokeWidth)
    '▶' -> drawTriangle(cx, cy, r, pointingAngleDeg = 0f, color = color, filled = true, strokeWidth = strokeWidth)
    '▼' -> drawTriangle(cx, cy, r, pointingAngleDeg = 90f, color = color, filled = true, strokeWidth = strokeWidth)
    '▽' -> drawTriangle(cx, cy, r, pointingAngleDeg = 90f, color = color, filled = false, strokeWidth = strokeWidth)
    '◀' -> drawTriangle(cx, cy, r, pointingAngleDeg = 180f, color = color, filled = true, strokeWidth = strokeWidth)

    '◆', '◇' -> {
      val path =
        Path().apply {
          moveTo(cx, pad)
          lineTo(w - pad, cy)
          lineTo(cx, h - pad)
          lineTo(pad, cy)
          close()
        }
      if (glyph == '◆') {
        drawPath(path, color = color, style = Fill)
      } else {
        drawPath(path, color = color, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
      }
    }

    '○' -> drawCircle(color = color, radius = r - strokeWidth / 2f, style = Stroke(width = strokeWidth))
    '●' -> drawCircle(color = color, radius = r, style = Fill)

    '◐' -> {
      drawCircle(color = color, radius = r - strokeWidth / 2f, style = Stroke(width = strokeWidth))
      drawArc(
        color = color,
        startAngle = 90f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(pad, pad),
        size = Size(inner, inner),
      )
    }
    '◑' -> {
      drawCircle(color = color, radius = r - strokeWidth / 2f, style = Stroke(width = strokeWidth))
      drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(pad, pad),
        size = Size(inner, inner),
      )
    }
    '◒' -> {
      drawCircle(color = color, radius = r - strokeWidth / 2f, style = Stroke(width = strokeWidth))
      drawArc(
        color = color,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(pad, pad),
        size = Size(inner, inner),
      )
    }
    '◓' -> {
      drawCircle(color = color, radius = r - strokeWidth / 2f, style = Stroke(width = strokeWidth))
      drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(pad, pad),
        size = Size(inner, inner),
      )
    }
    '◔' -> {
      drawCircle(color = color, radius = r - strokeWidth / 2f, style = Stroke(width = strokeWidth))
      drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = 90f,
        useCenter = true,
        topLeft = Offset(pad, pad),
        size = Size(inner, inner),
      )
    }
    '◕' -> {
      drawCircle(color = color, radius = r - strokeWidth / 2f, style = Stroke(width = strokeWidth))
      drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = 270f,
        useCenter = true,
        topLeft = Offset(pad, pad),
        size = Size(inner, inner),
      )
    }

    '★', '☆' -> {
      val outerR = r
      val innerR = r * 0.42f
      val path = Path()
      for (i in 0 until 10) {
        val rad = ((i * 36.0) - 90.0) * PI / 180.0
        val dist = if (i % 2 == 0) outerR else innerR
        val px = cx + (dist * cos(rad)).toFloat()
        val py = cy + (dist * sin(rad)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
      }
      path.close()
      if (glyph == '★') {
        drawPath(path, color = color, style = Fill)
      } else {
        drawPath(path, color = color, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
      }
    }
  }
}

private fun DrawScope.drawArrow(
  cx: Float,
  cy: Float,
  halfLen: Float,
  angleDeg: Float,
  color: Color,
  strokeWidth: Float,
) {
  val rad = angleDeg * PI / 180.0
  val cosA = cos(rad).toFloat()
  val sinA = sin(rad).toFloat()
  val start = Offset(cx - halfLen * cosA, cy - halfLen * sinA)
  val tip = Offset(cx + halfLen * cosA, cy + halfLen * sinA)
  drawLine(
    color = color,
    start = start,
    end = tip,
    strokeWidth = strokeWidth,
    cap = StrokeCap.Round,
  )
  val headLen = halfLen * 0.65f
  val wing1Rad = (angleDeg + 142f) * PI / 180.0
  val wing2Rad = (angleDeg - 142f) * PI / 180.0
  val headPath =
    Path().apply {
      moveTo(tip.x, tip.y)
      lineTo(tip.x + headLen * cos(wing1Rad).toFloat(), tip.y + headLen * sin(wing1Rad).toFloat())
      moveTo(tip.x, tip.y)
      lineTo(tip.x + headLen * cos(wing2Rad).toFloat(), tip.y + headLen * sin(wing2Rad).toFloat())
    }
  drawPath(
    path = headPath,
    color = color,
    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
}

private fun DrawScope.drawTriangle(
  cx: Float,
  cy: Float,
  radius: Float,
  pointingAngleDeg: Float,
  color: Color,
  filled: Boolean,
  strokeWidth: Float,
) {
  val path = Path()
  for (i in 0 until 3) {
    val rad = (pointingAngleDeg + i * 120f) * PI / 180.0
    val px = cx + radius * cos(rad).toFloat()
    val py = cy + radius * sin(rad).toFloat()
    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
  }
  path.close()
  if (filled) {
    drawPath(path, color = color, style = Fill)
  } else {
    drawPath(path, color = color, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
  }
}
