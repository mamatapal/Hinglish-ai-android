package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.InputKind
import com.example.model.MeaningExplanation
import com.example.model.MessageSender
import com.example.model.StarterPrompt
import com.example.ui.components.ErrorBubble
import com.example.ui.components.InputComposer
import com.example.ui.components.SentenceExplanationCard
import com.example.ui.components.ThinkingBubble
import com.example.ui.components.UserMessageBubble
import com.example.ui.components.WordExplanationCard
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.util.rememberPronunciationSpeaker
import com.example.viewmodel.MeaningViewModel
import kotlinx.coroutines.launch

@Composable
fun MeaningAssistantScreen(
  viewModel: MeaningViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val listState = rememberLazyListState()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val clipboardManager = LocalClipboardManager.current
  val focusManager = LocalFocusManager.current
  val speaker = rememberPronunciationSpeaker()

  val copiedMsg = stringResource(R.string.copied_feedback)
  val ttsUnavailableMsg = stringResource(R.string.tts_unavailable)
  val emptyClipboardMsg = stringResource(R.string.empty_clipboard)

  LaunchedEffect(uiState.messages.size, uiState.isLoading) {
    val totalCount = uiState.messages.size + if (uiState.isLoading) 1 else 0
    if (totalCount > 0) {
      listState.animateScrollToItem(totalCount - 1)
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      AssistantTopBar(
        showClearChat = uiState.messages.isNotEmpty(),
        onClearChatClick = {
          focusManager.clearFocus()
          viewModel.clearConversation()
        },
      )
    },
    bottomBar = {
      InputComposer(
        value = uiState.inputText,
        isLoading = uiState.isLoading,
        onValueChange = viewModel::onInputChanged,
        onClearClick = viewModel::clearInput,
        onPasteClick = {
          val clipText = clipboardManager.getText()?.text?.trim().orEmpty()
          if (clipText.isNotEmpty()) {
            viewModel.onInputChanged(clipText)
          } else {
            scope.launch { snackbarHostState.showSnackbar(emptyClipboardMsg) }
          }
        },
        onSendClick = {
          focusManager.clearFocus()
          viewModel.sendCurrentInput()
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize(),
      ) {
        if (uiState.messages.isEmpty() && !uiState.isLoading) {
          WelcomeEmptyState(
            starters = uiState.starterPrompts,
            onStarterClick = { starter ->
              focusManager.clearFocus()
              viewModel.sendStarter(starter)
            },
            modifier = Modifier.weight(1f),
          )
        } else {
          LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("conversation_list"),
          ) {
            items(items = uiState.messages, key = { it.id }) { message ->
              when {
                message.sender == MessageSender.USER -> {
                  UserMessageBubble(
                    text = message.text,
                    inputKind = message.inputKind,
                  )
                }
                message.errorMessage != null -> {
                  ErrorBubble(
                    message = message.errorMessage,
                    onRetryClick = {
                      viewModel.retryQuery(query = message.text, errorMessageId = message.id)
                    },
                  )
                }
                message.explanation is MeaningExplanation.WordExplanation -> {
                  WordExplanationCard(
                    explanation = message.explanation,
                    onListenClick = { spoken ->
                      if (!speaker.speak(spoken)) {
                        scope.launch { snackbarHostState.showSnackbar(ttsUnavailableMsg) }
                      }
                    },
                    onCopyClick = {
                      val formatted = viewModel.formatExplanationForCopy(message.explanation)
                      clipboardManager.setText(AnnotatedString(formatted))
                      scope.launch { snackbarHostState.showSnackbar(copiedMsg) }
                    },
                  )
                }
                message.explanation is MeaningExplanation.SentenceExplanation -> {
                  SentenceExplanationCard(
                    explanation = message.explanation,
                    onListenClick = { spoken ->
                      if (!speaker.speak(spoken)) {
                        scope.launch { snackbarHostState.showSnackbar(ttsUnavailableMsg) }
                      }
                    },
                    onCopyClick = {
                      val formatted = viewModel.formatExplanationForCopy(message.explanation)
                      clipboardManager.setText(AnnotatedString(formatted))
                      scope.launch { snackbarHostState.showSnackbar(copiedMsg) }
                    },
                  )
                }
              }
            }

            if (uiState.isLoading) {
              item(key = "thinking_indicator") {
                ThinkingBubble()
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AssistantTopBar(
  showClearChat: Boolean,
  onClearChatClick: () -> Unit,
) {
  val semantic = LocalSemanticColors.current

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.background)
        .statusBarsPadding(),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier =
          Modifier
            .widthIn(max = 680.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = stringResource(R.string.cd_brand_mark),
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(20.dp),
            )
          }

          Column {
            Text(
              text = stringResource(R.string.title_english_hinglish),
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = stringResource(R.string.subtitle_meaning_assistant),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        AnimatedVisibility(
          visible = showClearChat,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          TextButton(
            onClick = onClearChatClick,
            modifier = Modifier.testTag("clear_chat_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = stringResource(R.string.cd_clear_conversation),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_clear),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
    HorizontalDivider(color = semantic.cardBorder.copy(alpha = 0.7f))
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeEmptyState(
  starters: List<StarterPrompt>,
  onStarterClick: (StarterPrompt) -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  val isDark = isSystemInDarkTheme()

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    item {
      Image(
        painter = painterResource(id = R.drawable.img_welcome_assistant_1798090650763),
        contentDescription = stringResource(R.string.cd_welcome_illustration),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .widthIn(max = 260.dp)
            .fillMaxWidth(0.76f)
            .height(175.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (isDark) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.background),
      )
      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = stringResource(R.string.welcome_title),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.welcome_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.widthIn(max = 420.dp),
      )

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = stringResource(R.string.try_examples_label).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        starters.forEach { starter ->
          Surface(
            onClick = { onStarterClick(starter) },
            shape = RoundedCornerShape(50),
            color =
              if (starter.kind == InputKind.SENTENCE) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
              } else {
                MaterialTheme.colorScheme.surface
              },
            border = BorderStroke(1.dp, semantic.cardBorder),
            modifier =
              Modifier
                .testTag("starter_chip_${starter.label.lowercase().replace(" ", "_")}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = starter.label,
                style = MaterialTheme.typography.labelLarge,
                color =
                  if (starter.kind == InputKind.SENTENCE) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                  } else {
                    MaterialTheme.colorScheme.primary
                  },
              )
            }
          }
        }
      }
    }
  }
}
