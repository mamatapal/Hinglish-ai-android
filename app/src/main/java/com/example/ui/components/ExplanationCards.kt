package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DifficultWord
import com.example.model.InputKind
import com.example.model.MeaningExplanation
import com.example.ui.theme.LocalSemanticColors

@Composable
fun UserMessageBubble(
  text: String,
  inputKind: InputKind?,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.End,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp),
      modifier = Modifier.widthIn(max = 320.dp),
    ) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        if (inputKind != null) {
          Text(
            text =
              if (inputKind == InputKind.WORD) {
                stringResource(R.string.badge_word).uppercase()
              } else {
                stringResource(R.string.badge_sentence).uppercase()
              },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
          )
          Spacer(modifier = Modifier.height(4.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onPrimary,
        )
      }
    }
  }
}

@Composable
fun WordExplanationCard(
  explanation: MeaningExplanation.WordExplanation,
  onListenClick: (String) -> Unit,
  onCopyClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current

  Surface(
    color = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp),
    border = BorderStroke(1.dp, semantic.cardBorder),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().testTag("word_explanation_card"),
  ) {
    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
      // Header row: Fraunces word title + part of speech + Listen speaker button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = explanation.word,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = explanation.partOfSpeech,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            Text(
              text = "/${explanation.pronunciation}/",
              style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Minimum 48.dp touch target IconButton
        IconButton(
          onClick = { onListenClick(explanation.word) },
          modifier = Modifier.testTag("listen_pronunciation_button"),
        ) {
          Box(
            modifier =
              Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = stringResource(R.string.cd_listen_pronunciation),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Simple English meaning
      LabeledPlainSection(
        label = stringResource(R.string.label_simple_english),
        text = explanation.simpleEnglish,
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Hindi meaning block
      TintedMeaningBlock(
        label = stringResource(R.string.label_hindi),
        text = explanation.hindiMeaning,
        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
        labelColor = MaterialTheme.colorScheme.onTertiaryContainer,
        textColor = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Hinglish meaning block
      TintedMeaningBlock(
        label = stringResource(R.string.label_hinglish),
        text = explanation.hinglishMeaning,
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
        textColor = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Two simple example sentences
      Text(
        text = stringResource(R.string.label_examples).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        explanation.examples.forEachIndexed { index, example ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
          ) {
            Box(
              modifier =
                Modifier
                  .padding(top = 2.dp)
                  .size(22.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceVariant),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = example.english,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = example.hinglish,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = semantic.cardBorder)
      Spacer(modifier = Modifier.height(4.dp))
      AssistantCardFooter(
        note = stringResource(R.string.ai_card_footer),
        onCopyClick = onCopyClick,
      )
    }
  }
}

@Composable
fun SentenceExplanationCard(
  explanation: MeaningExplanation.SentenceExplanation,
  onListenClick: (String) -> Unit,
  onCopyClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current

  Surface(
    color = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp),
    border = BorderStroke(1.dp, semantic.cardBorder),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().testTag("sentence_explanation_card"),
  ) {
    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Translate,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Sentence Meaning",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        IconButton(
          onClick = { onListenClick(explanation.originalText) },
          modifier = Modifier.testTag("listen_sentence_button"),
        ) {
          Box(
            modifier =
              Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = stringResource(R.string.cd_listen_pronunciation),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Complete Hindi meaning
      TintedMeaningBlock(
        label = stringResource(R.string.label_hindi),
        text = explanation.hindiMeaning,
        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
        labelColor = MaterialTheme.colorScheme.onTertiaryContainer,
        textColor = MaterialTheme.colorScheme.onSurface,
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Easy Hinglish meaning
      TintedMeaningBlock(
        label = stringResource(R.string.label_hinglish),
        text = explanation.hinglishMeaning,
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
        textColor = MaterialTheme.colorScheme.onSurface,
      )

      if (explanation.difficultWords.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = stringResource(R.string.label_difficult_words).uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          explanation.difficultWords.forEach { item ->
            DifficultWordRow(item = item)
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = semantic.cardBorder)
      Spacer(modifier = Modifier.height(4.dp))
      AssistantCardFooter(
        note = stringResource(R.string.ai_card_footer),
        onCopyClick = onCopyClick,
      )
    }
  }
}

@Composable
private fun DifficultWordRow(item: DifficultWord) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = item.word,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = item.hindi,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = "${item.hinglish} · ${item.simpleEnglish}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun LabeledPlainSection(
  label: String,
  text: String,
) {
  Column {
    Text(
      text = label.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun TintedMeaningBlock(
  label: String,
  text: String,
  containerColor: Color,
  labelColor: Color,
  textColor: Color,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
      Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = labelColor,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
        color = textColor,
      )
    }
  }
}

@Composable
private fun AssistantCardFooter(
  note: String,
  onCopyClick: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = note,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
    IconButton(
      onClick = onCopyClick,
      modifier = Modifier.testTag("copy_explanation_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.ContentCopy,
        contentDescription = stringResource(R.string.cd_copy_explanation),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(19.dp),
      )
    }
  }
}

@Composable
fun ThinkingBubble(modifier: Modifier = Modifier) {
  val semantic = LocalSemanticColors.current
  val transition = rememberInfiniteTransition(label = "thinking_dots")
  val dot1 by transition.animateFloat(
    initialValue = 0.3f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
    label = "dot1",
  )
  val dot2 by transition.animateFloat(
    initialValue = 0.3f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(550, delayMillis = 150), RepeatMode.Reverse),
    label = "dot2",
  )
  val dot3 by transition.animateFloat(
    initialValue = 0.3f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(550, delayMillis = 300), RepeatMode.Reverse),
    label = "dot3",
  )

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
    border = BorderStroke(1.dp, semantic.cardBorder),
    modifier = modifier.testTag("thinking_bubble"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      listOf(dot1, dot2, dot3).forEach { alphaValue ->
        Box(
          modifier =
            Modifier
              .size(7.dp)
              .alpha(alphaValue)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = stringResource(R.string.thinking_label),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun ErrorBubble(
  message: String,
  onRetryClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.errorContainer,
    contentColor = MaterialTheme.colorScheme.onErrorContainer,
    shape = RoundedCornerShape(18.dp),
    modifier = modifier.fillMaxWidth().testTag("error_bubble"),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.ErrorOutline,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      if (onRetryClick != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = onRetryClick,
            modifier = Modifier.testTag("retry_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.action_retry),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}
