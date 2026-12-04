package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DiajakTheme

@Immutable
sealed interface BottomNavIcon {
  data class Vector(
    val draw: @Composable (tint: Color, strokeWidth: Dp, selected: Boolean) -> Unit,
  ) : BottomNavIcon

  data class Avatar(val initial: String) : BottomNavIcon
}

@Immutable
data class BottomNavItem(
  val id: String,
  val label: String,
  val icon: BottomNavIcon,
)

@Composable
fun AppBottomNav(
  items: List<BottomNavItem>,
  selectedId: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .navigationBarsPadding(),
  ) {
    HorizontalDivider(
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(DiajakTheme.sizes.bottomNavHeight)
        .padding(vertical = DiajakTheme.spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      items.forEach { item ->
        val isSelected = item.id == selectedId
        val tint = if (isSelected) DiajakTheme.colors.accent else DiajakTheme.colors.textSecondary
        val strokeWidth =
          if (isSelected) DiajakTheme.sizes.bottomNavStrokeActive
          else DiajakTheme.sizes.bottomNavStrokeInactive
        val interactionSource = remember(item.id) { MutableInteractionSource() }

        Column(
          modifier = Modifier
            .weight(1f)
            .testTag("bottom_nav_${item.id}")
            .semantics { this.selected = isSelected }
            .clickable(
              interactionSource = interactionSource,
              indication = null,
              role = Role.Tab,
              onClick = { onSelect(item.id) },
            ),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Box(
            modifier = Modifier.size(DiajakTheme.sizes.bottomNavIconSize),
            contentAlignment = Alignment.Center,
          ) {
            when (val icon = item.icon) {
              is BottomNavIcon.Vector -> icon.draw(tint, strokeWidth, isSelected)
              is BottomNavIcon.Avatar -> {
                Box(
                  modifier = Modifier
                    .size(DiajakTheme.sizes.bottomNavIconSize)
                    .clip(CircleShape)
                    .background(DiajakTheme.colors.accent),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = icon.initial,
                    style = DiajakTheme.typography.stackedAvatarCount.copy(
                      fontSize = 12.sp,
                      letterSpacing = 0.sp,
                    ),
                    color = DiajakTheme.colors.onAccent,
                    maxLines = 1,
                    softWrap = false,
                  )
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
          Text(
            text = item.label,
            style = DiajakTheme.typography.bottomNavLabel,
            color = tint,
            maxLines = 1,
            softWrap = false,
          )
        }
      }
    }
  }
}
