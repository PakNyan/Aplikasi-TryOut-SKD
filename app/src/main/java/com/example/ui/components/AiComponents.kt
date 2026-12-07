package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ai.AiChatMessage
import com.example.ai.AiStreamUiState
import com.example.ai.ChatRole
import com.example.ui.viewmodel.QuestionTutorSheetState

@Composable
fun formatSimpleMarkdown(text: String): AnnotatedString {
  return remember(text) {
    buildAnnotatedString {
      var index = 0
      while (index < text.length) {
        val boldStart = text.indexOf("**", index)
        if (boldStart == -1) {
          append(text.substring(index))
          break
        }
        val boldEnd = text.indexOf("**", boldStart + 2)
        if (boldEnd == -1) {
          append(text.substring(index))
          break
        }
        if (boldStart > index) {
          append(text.substring(index, boldStart))
        }
        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
        append(text.substring(boldStart + 2, boldEnd))
        pop()
        index = boldEnd + 2
      }
    }
  }
}

@Composable
fun AiResultCoachCard(
  streamState: AiStreamUiState,
  onRequestAnalysis: () -> Unit,
  onRefreshAnalysis: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth().testTag("ai_result_coach_card"),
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
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Analisis & Strategi Belajar AI",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Rekomendasi prioritas belajar berdasarkan skor SKD Anda",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        if (streamState is AiStreamUiState.Success) {
          IconButton(
            onClick = onRefreshAnalysis,
            modifier = Modifier.testTag("refresh_ai_analysis_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Perbarui analisis AI",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      when (streamState) {
        AiStreamUiState.Idle -> {
          Button(
            onClick = onRequestAnalysis,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("request_ai_analysis_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Minta Analisis & Rencana Belajar AI")
          }
        }

        AiStreamUiState.Loading -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(vertical = 6.dp),
          ) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Text(
              text = "Menganalisis skor TWK, TIU, TKP dan subtopik...",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        is AiStreamUiState.Streaming -> {
          Text(
            text = formatSimpleMarkdown(streamState.text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
            Text(
              text = "Menyusun strategi...",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        is AiStreamUiState.Success -> {
          Text(
            text = formatSimpleMarkdown(streamState.text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        is AiStreamUiState.Error -> {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ErrorOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = streamState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
              FilledTonalButton(
                onClick = onRefreshAnalysis,
                modifier = Modifier.height(48.dp).testTag("retry_ai_analysis_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Refresh,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Coba Lagi")
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionAiTutorSheet(
  sheetState: QuestionTutorSheetState,
  onDismiss: () -> Unit,
  onSendFollowUp: (String) -> Unit,
  onRetry: () -> Unit,
) {
  if (!sheetState.isVisible || sheetState.question == null) return

  val modalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var draft by rememberSaveable(sheetState.question.id) { mutableStateOf("") }
  val listState = rememberLazyListState()
  val isBusy =
    sheetState.streamState is AiStreamUiState.Loading ||
      sheetState.streamState is AiStreamUiState.Streaming

  val totalListCount =
    sheetState.messages.size +
      if (sheetState.streamState is AiStreamUiState.Streaming ||
        sheetState.streamState is AiStreamUiState.Loading ||
        sheetState.streamState is AiStreamUiState.Error
      ) {
        1
      } else {
        0
      }

  LaunchedEffect(totalListCount, (sheetState.streamState as? AiStreamUiState.Streaming)?.text?.length) {
    if (totalListCount > 0) {
      listState.animateScrollToItem(totalListCount - 1)
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = modalSheetState,
    modifier = Modifier.testTag("question_ai_tutor_sheet"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "Tutor AI • Soal No. ${sheetState.displayNumber}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${sheetState.question.section.code} • ${sheetState.question.subtopic}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_question_tutor_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Close, contentDescription = "Tutup Tutor AI")
        }
      }

      LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 380.dp),
      ) {
        items(sheetState.messages, key = { it.id }) { msg ->
          AiBubbleItem(message = msg)
        }

        if (sheetState.streamState is AiStreamUiState.Loading) {
          item(key = "sheet_loading") {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.padding(vertical = 8.dp),
            ) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              Text(
                text = "Tutor AI sedang menyiapkan pembahasan...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else if (sheetState.streamState is AiStreamUiState.Streaming) {
          item(key = "sheet_streaming") {
            AiBubbleItem(
              message =
                AiChatMessage(
                  id = "streaming",
                  role = ChatRole.MODEL,
                  text = sheetState.streamState.text,
                ),
            )
          }
        } else if (sheetState.streamState is AiStreamUiState.Error) {
          item(key = "sheet_error") {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(12.dp),
              ) {
                Text(
                  text = sheetState.streamState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onRetry) {
                  Text("Coba Lagi")
                }
              }
            }
          }
        }
      }

      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
      ) {
        val quickFollowUps =
          listOf(
            "Kenapa opsi lain salah?",
            "Berikan trik cepatnya",
            "Buat 1 soal latihan serupa",
          )
        items(quickFollowUps) { chipText ->
          SuggestionChip(
            onClick = { if (!isBusy) onSendFollowUp(chipText) },
            enabled = !isBusy,
            label = { Text(chipText, style = MaterialTheme.typography.labelMedium) },
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = { Text("Tanya lanjutan soal ini...") },
          singleLine = true,
          enabled = !isBusy,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
          keyboardActions =
            KeyboardActions(
              onSend = {
                if (draft.isNotBlank() && !isBusy) {
                  onSendFollowUp(draft)
                  draft = ""
                }
              },
            ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).testTag("question_tutor_input"),
        )
        FilledIconButton(
          onClick = {
            if (draft.isNotBlank() && !isBusy) {
              onSendFollowUp(draft)
              draft = ""
            }
          },
          enabled = draft.isNotBlank() && !isBusy,
          modifier = Modifier.size(48.dp).testTag("question_tutor_send_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = "Kirim pertanyaan",
          )
        }
      }
    }
  }
}

@Composable
fun AiBubbleItem(
  message: AiChatMessage,
  modifier: Modifier = Modifier,
) {
  val isUser = message.role == ChatRole.USER
  Row(
    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    modifier = modifier.fillMaxWidth(),
  ) {
    Surface(
      shape =
        RoundedCornerShape(
          topStart = 16.dp,
          topEnd = 16.dp,
          bottomStart = if (isUser) 16.dp else 4.dp,
          bottomEnd = if (isUser) 4.dp else 16.dp,
        ),
      color =
        if (isUser) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
      border =
        if (isUser) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth(0.9f),
    ) {
      val contentColor: Color =
        if (isUser) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface
      Text(
        text = if (isUser) AnnotatedString(message.text) else formatSimpleMarkdown(message.text),
        style = MaterialTheme.typography.bodyMedium,
        color = contentColor,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      )
    }
  }
}
