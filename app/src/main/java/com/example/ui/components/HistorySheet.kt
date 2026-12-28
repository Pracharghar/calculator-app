package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.HistoryEntry
import com.example.ui.theme.CalcTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryBottomSheet(
  history: List<HistoryEntry>,
  onDismiss: () -> Unit,
  onClearHistory: () -> Unit,
  onSelectEntry: (HistoryEntry) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val colors = CalcTheme.colors

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colors.elevatedPanel,
    contentColor = colors.displayText,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    HistoryPanelContent(
      history = history,
      onClearHistory = onClearHistory,
      onSelectEntry = onSelectEntry,
      onClose = onDismiss,
      modifier = Modifier
        .fillMaxWidth()
        .height(420.dp),
    )
  }
}

@Composable
fun HistoryPanelContent(
  history: List<HistoryEntry>,
  onClearHistory: () -> Unit,
  onSelectEntry: (HistoryEntry) -> Unit,
  onClose: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = CalcTheme.colors

  Column(modifier = modifier) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 20.dp, end = 8.dp, top = 4.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = stringResource(R.string.history_title),
          style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = SpaceGroteskFontFamily,
          ),
          color = colors.displayText,
        )
        if (history.isNotEmpty()) {
          Text(
            text = stringResource(R.string.history_tap_hint),
            style = MaterialTheme.typography.labelMedium,
            color = colors.expressionText,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (history.isNotEmpty()) {
          TextButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("clear_history_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteOutline,
              contentDescription = stringResource(R.string.cd_clear_history),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .padding(end = 4.dp)
                .size(18.dp),
            )
            Text(
              text = stringResource(R.string.history_clear),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        if (onClose != null) {
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("close_history_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_close_history),
              tint = colors.expressionText,
            )
          }
        }
      }
    }

    HorizontalDivider(color = colors.subtleDivider.copy(alpha = 0.7f))

    if (history.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(32.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Box(
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(colors.utilityKey),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.History,
              contentDescription = null,
              tint = colors.expressionText,
              modifier = Modifier.size(28.dp),
            )
          }
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = stringResource(R.string.history_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = colors.displayText,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.history_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = SpaceGroteskFontFamily,
            ),
            color = colors.expressionText,
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .testTag("history_list"),
        contentPadding = PaddingValues(vertical = 8.dp),
      ) {
        items(items = history, key = { it.id }) { entry ->
          HistoryRow(
            entry = entry,
            onClick = { onSelectEntry(entry) },
          )
        }
      }
    }
  }
}

@Composable
private fun HistoryRow(
  entry: HistoryEntry,
  onClick: () -> Unit,
) {
  val colors = CalcTheme.colors
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 14.dp)
      .testTag("history_item_${entry.id}"),
    horizontalAlignment = Alignment.End,
  ) {
    Text(
      text = entry.expression,
      style = MaterialTheme.typography.bodyMedium.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 15.sp,
        fontFeatureSettings = "tnum",
      ),
      color = colors.expressionText,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.End,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = "= ${entry.result}",
      style = MaterialTheme.typography.titleLarge.copy(
        fontFamily = SpaceGroteskFontFamily,
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum",
      ),
      color = MaterialTheme.colorScheme.primary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.End,
    )
  }
  HorizontalDivider(
    modifier = Modifier.padding(horizontal = 20.dp),
    thickness = 0.5.dp,
    color = colors.subtleDivider.copy(alpha = 0.45f),
  )
}
