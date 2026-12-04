package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DiajakTheme

@Immutable
data class AvatarBadge(
  val initial: String,
  val color: Color,
)

@Composable
fun StackedAvatars(
  avatars: List<AvatarBadge>,
  extraCount: Int,
  modifier: Modifier = Modifier,
  ringColor: Color = DiajakTheme.colors.background,
) {
  val innerSize = DiajakTheme.sizes.avatarSmall
  val ringWidth = DiajakTheme.spacing.avatarRingWidth
  val outerSize = innerSize + ringWidth * 2
  val overlap = -(DiajakTheme.spacing.avatarOverlap + ringWidth)

  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(overlap),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    avatars.forEach { avatar ->
      Box(
        modifier = Modifier
          .size(outerSize)
          .clip(CircleShape)
          .background(ringColor)
          .padding(ringWidth)
          .clip(CircleShape)
          .background(avatar.color),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = avatar.initial,
          style = DiajakTheme.typography.stackedAvatarCount.copy(
            fontSize = 12.sp,
            letterSpacing = 0.sp,
          ),
          color = DiajakTheme.colors.onMedia,
          maxLines = 1,
          softWrap = false,
        )
      }
    }

    if (extraCount > 0) {
      Box(
        modifier = Modifier
          .size(outerSize)
          .clip(CircleShape)
          .background(ringColor)
          .padding(ringWidth)
          .clip(CircleShape)
          .background(DiajakTheme.colors.darkPrimary),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "+$extraCount",
          style = DiajakTheme.typography.stackedAvatarCount,
          color = DiajakTheme.colors.onDarkPrimary,
          maxLines = 1,
          softWrap = false,
        )
      }
    }
  }
}
