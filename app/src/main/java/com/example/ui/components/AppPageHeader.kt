package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.ui.theme.DiajakTheme

/**
 * Standardized top page header across Diajak screens so page titles, side action buttons,
 * and the vertical distance to the first content element below remain pixel-consistent:
 * - Top padding: DiajakTheme.spacing.screenTop (16.dp)
 * - Header row height: DiajakTheme.sizes.headerHeight (40.dp)
 * - Horizontal padding: DiajakTheme.spacing.screenHorizontal (20.dp)
 * - Bottom gap to first element: DiajakTheme.spacing.headerToFirst (16.dp)
 *   (Total distance from status bar bottom to first content element = 72.dp)
 */
@Composable
fun AppPageHeader(
  title: String,
  modifier: Modifier = Modifier,
  bottomPadding: Dp = DiajakTheme.spacing.headerToFirst,
  centerTitle: Boolean = false,
  leadingContent: (@Composable () -> Unit)? = null,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .widthIn(max = DiajakTheme.sizes.maxContentWidth)
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(
          top = DiajakTheme.spacing.screenTop,
          bottom = bottomPadding,
        )
        .height(DiajakTheme.sizes.headerHeight),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (leadingContent != null) {
        leadingContent()
      } else if (centerTitle && trailingContent != null) {
        Spacer(modifier = Modifier.width(DiajakTheme.sizes.circleButtonSize))
      }

      Text(
        text = title,
        style = DiajakTheme.typography.pageTitleHeader,
        textAlign = if (centerTitle) TextAlign.Center else TextAlign.Start,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .weight(1f)
          .padding(
            start = if (leadingContent != null && !centerTitle) DiajakTheme.spacing.sm else Dp(0f),
          ),
      )

      if (trailingContent != null) {
        trailingContent()
      } else if (centerTitle && leadingContent != null) {
        Spacer(modifier = Modifier.width(DiajakTheme.sizes.circleButtonSize))
      }
    }
  }
}
