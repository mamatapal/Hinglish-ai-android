package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalSemanticColors

@Composable
fun InputComposer(
  value: String,
  isLoading: Boolean,
  onValueChange: (String) -> Unit,
  onClearClick: () -> Unit,
  onPasteClick: () -> Unit,
  onSendClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  val canSend = value.isNotBlank() && !isLoading

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.background)
        .navigationBarsPadding()
        .imePadding(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 680.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, semantic.cardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .padding(vertical = 10.dp, horizontal = 2.dp),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (value.isEmpty()) {
                Text(
                  text = stringResource(R.string.input_placeholder),
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                )
              }
              BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle =
                  MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                  ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                maxLines = 4,
                keyboardOptions =
                  KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send,
                  ),
                keyboardActions =
                  KeyboardActions(
                    onSend = {
                      if (canSend) onSendClick()
                    },
                  ),
                modifier = Modifier.fillMaxWidth().testTag("meaning_input_field"),
              )
            }

            // Send button — always maintains >= 48.dp touch target via IconButton
            IconButton(
              onClick = onSendClick,
              enabled = canSend,
              modifier = Modifier.testTag("send_button"),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                      if (canSend) {
                        MaterialTheme.colorScheme.primary
                      } else {
                        MaterialTheme.colorScheme.surfaceVariant
                      }
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = stringResource(R.string.cd_send_message),
                  tint =
                    if (canSend) {
                      MaterialTheme.colorScheme.onPrimary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    },
                  modifier = Modifier.size(19.dp),
                )
              }
            }
          }

          // Compact utility strip with Paste and Clear actions (always accessible)
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            TextButton(
              onClick = onPasteClick,
              modifier = Modifier.testTag("paste_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentPaste,
                contentDescription = stringResource(R.string.cd_paste_clipboard),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = stringResource(R.string.action_paste),
                style = MaterialTheme.typography.labelMedium,
              )
            }

            TextButton(
              onClick = onClearClick,
              enabled = value.isNotEmpty(),
              modifier = Modifier.testTag("clear_input_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_clear_input),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(4.dp))
              Text(
                text = stringResource(R.string.action_clear),
                style = MaterialTheme.typography.labelMedium,
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(2.dp))
    }
  }
}
