package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ai.AiChatMessage
import com.example.ai.AiStreamUiState
import com.example.ai.ChatRole
import com.example.model.ThemeMode
import com.example.ui.components.AiBubbleItem
import com.example.ui.components.CatMainBottomBar
import com.example.ui.components.CatOfficialTopBar
import com.example.ui.components.MainNavTab
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.viewmodel.TutorChatUiState

private val STARTER_PROMPTS =
  listOf(
    "Trik cepat silogisme & penarikan kesimpulan TIU",
    "Cara membedakan opsi poin 5 vs 4 di soal TKP",
    "Rangkum pasal UUD 1945 yang sering keluar di TWK",
    "Strategi manajemen waktu 100 menit untuk 110 soal CAT",
  )

@Composable
fun AiTutorScreen(
  uiState: TutorChatUiState,
  themeMode: ThemeMode,
  onToggleTheme: () -> Unit,
  onSendMessage: (String) -> Unit,
  onRetryLast: () -> Unit,
  onClearChat: () -> Unit,
  onNavigateTab: (MainNavTab) -> Unit,
) {
  var inputDraft by rememberSaveable { mutableStateOf("") }
  val listState = rememberLazyListState()
  val isBusy =
    uiState.streamState is AiStreamUiState.Loading ||
      uiState.streamState is AiStreamUiState.Streaming

  val listCount =
    uiState.messages.size +
      if (uiState.streamState is AiStreamUiState.Loading ||
        uiState.streamState is AiStreamUiState.Streaming ||
        uiState.streamState is AiStreamUiState.Error
      ) {
        1
      } else {
        0
      }

  LaunchedEffect(listCount, (uiState.streamState as? AiStreamUiState.Streaming)?.text?.length) {
    if (listCount > 0) {
      listState.animateScrollToItem(listCount - 1)
    }
  }

  Scaffold(
    topBar = {
      CatOfficialTopBar(
        title = stringResource(R.string.title_ai_tutor),
        subtitle = "Konsultasi TWK, TIU & TKP Berbasis Gemini",
        themeMode = themeMode,
        actions = {
          if (uiState.messages.isNotEmpty()) {
            IconButton(
              onClick = onClearChat,
              modifier = Modifier.testTag("clear_ai_tutor_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteSweep,
                contentDescription = "Bersihkan percakapan",
              )
            }
          }
          ThemeToggleIconButton(
            themeMode = themeMode,
            onToggle = onToggleTheme,
            tintWhite = true,
          )
        },
      )
    },
    bottomBar = {
      CatMainBottomBar(
        currentTab = MainNavTab.TUTOR_AI,
        onSelectTab = onNavigateTab,
      )
    },
  ) { innerPadding ->
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .consumeWindowInsets(innerPadding)
          .imePadding(),
    ) {
      Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
        LazyColumn(
          state = listState,
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
          if (uiState.messages.isEmpty()) {
            item(key = "welcome_card") {
              TutorWelcomeCard(
                onSelectPrompt = { prompt ->
                  if (!isBusy) onSendMessage(prompt)
                },
              )
            }
          }

          items(uiState.messages, key = { it.id }) { msg ->
            AiBubbleItem(message = msg)
          }

          when (val state = uiState.streamState) {
            AiStreamUiState.Loading -> {
              item(key = "tutor_loading") {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.padding(vertical = 8.dp),
                ) {
                  CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                  Text(
                    text = "Tutor AI sedang menyusun jawaban...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }

            is AiStreamUiState.Streaming -> {
              item(key = "tutor_streaming") {
                AiBubbleItem(
                  message =
                    AiChatMessage(
                      id = "streaming",
                      role = ChatRole.MODEL,
                      text = state.text,
                    ),
                )
              }
            }

            is AiStreamUiState.Error -> {
              item(key = "tutor_error") {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.errorContainer,
                  modifier = Modifier.fillMaxWidth().testTag("ai_tutor_error_banner"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(12.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.weight(1f),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                      )
                    }
                    TextButton(
                      onClick = onRetryLast,
                      modifier = Modifier.testTag("retry_ai_tutor_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Coba Lagi")
                    }
                  }
                }
              }
            }

            AiStreamUiState.Idle, is AiStreamUiState.Success -> Unit
          }
        }

        if (uiState.messages.isNotEmpty()) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(STARTER_PROMPTS) { prompt ->
              SuggestionChip(
                onClick = { if (!isBusy) onSendMessage(prompt) },
                enabled = !isBusy,
                label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
              )
            }
          }
        }

        Surface(
          tonalElevation = 4.dp,
          shadowElevation = 4.dp,
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
              OutlinedTextField(
                value = inputDraft,
                onValueChange = { inputDraft = it },
                placeholder = { Text("Tanya materi TWK, TIU, atau TKP...") },
                maxLines = 3,
                enabled = !isBusy,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions =
                  KeyboardActions(
                    onSend = {
                      if (inputDraft.isNotBlank() && !isBusy) {
                        onSendMessage(inputDraft)
                        inputDraft = ""
                      }
                    },
                  ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).testTag("ai_tutor_input"),
              )
              FilledIconButton(
                onClick = {
                  if (inputDraft.isNotBlank() && !isBusy) {
                    onSendMessage(inputDraft)
                    inputDraft = ""
                  }
                },
                enabled = inputDraft.isNotBlank() && !isBusy,
                modifier = Modifier.size(48.dp).testTag("ai_tutor_send_button"),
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
    }
  }
}

@Composable
private fun TutorWelcomeCard(
  onSelectPrompt: (String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Mentor Belajar SKD CPNS 2026",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      Text(
        text =
          "Tanyakan konsep TWK, langkah hitung cepat TIU, cara menentukan poin 5 di soal TKP, atau minta dibuatkan latihan singkat.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = "Mulai cepat dengan topik populer:",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        STARTER_PROMPTS.forEachIndexed { idx, prompt ->
          Surface(
            onClick = { onSelectPrompt(prompt) },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("tutor_starter_prompt_$idx"),
          ) {
            Text(
              text = prompt,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            )
          }
        }
      }
    }
  }
}
