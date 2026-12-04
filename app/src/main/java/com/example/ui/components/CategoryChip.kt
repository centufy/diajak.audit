package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.example.ui.theme.DiajakTheme

@Composable
fun CategoryChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: @Composable (tint: Color) -> Unit,
  inactiveIconTint: Color = DiajakTheme.colors.textPrimary,
) {
  val backgroundColor by animateColorAsState(
    targetValue = if (selected) DiajakTheme.colors.darkPrimary else DiajakTheme.colors.background,
    animationSpec = tween(durationMillis = 160),
    label = "chip_bg",
  )
  val textColor by animateColorAsState(
    targetValue = if (selected) DiajakTheme.colors.onDarkPrimary else DiajakTheme.colors.textPrimary,
    animationSpec = tween(durationMillis = 160),
    label = "chip_text",
  )
  val iconTint = if (selected) DiajakTheme.colors.onDarkPrimary else inactiveIconTint

  Row(
    modifier = modifier
      .height(DiajakTheme.sizes.chipHeight)
      .softClickable(
        role = Role.Tab,
        onClick = onClick,
      )
      .clip(CircleShape)
      .background(backgroundColor)
      .then(
        if (selected) {
          Modifier
        } else {
          Modifier.border(
            width = DiajakTheme.sizes.hairline,
            color = DiajakTheme.colors.border,
            shape = CircleShape,
          )
        }
      )
      .semantics { this.selected = selected }
      .padding(horizontal = DiajakTheme.spacing.md),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.xs),
  ) {
    icon(iconTint)
    Text(
      text = label,
      style = DiajakTheme.typography.chipLabel,
      color = textColor,
      maxLines = 1,
    )
  }
}
