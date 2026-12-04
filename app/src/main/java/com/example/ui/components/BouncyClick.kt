package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import com.example.ui.theme.DiajakTheme

@Composable
fun rememberReduceMotionEnabled(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    runCatching {
      Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
      ) == 0f
    }.getOrDefault(false)
  }
}

fun Modifier.softClickable(
  enabled: Boolean = true,
  scaleDown: Float = 0.97f,
  role: Role? = null,
  onClickLabel: String? = null,
  onClick: () -> Unit,
): Modifier = composed {
  val reduceMotion = rememberReduceMotionEnabled()
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled && !reduceMotion) scaleDown else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "soft_clickable_scale",
  )

  val alpha by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.90f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "soft_clickable_alpha",
  )

  val appliedScale = if (reduceMotion) 1f else scale
  val appliedAlpha = if (reduceMotion) {
    if (isPressed && enabled) 0.90f else 1f
  } else {
    alpha
  }

  this
    .graphicsLayer {
      scaleX = appliedScale
      scaleY = appliedScale
      this.alpha = appliedAlpha
    }
    .clickable(
      interactionSource = interactionSource,
      indication = null,
      enabled = enabled,
      onClickLabel = onClickLabel,
      role = role,
      onClick = onClick,
    )
}

fun Modifier.softRowClickable(
  enabled: Boolean = true,
  role: Role? = Role.Button,
  onClickLabel: String? = null,
  onClick: () -> Unit,
): Modifier = composed {
  val reduceMotion = rememberReduceMotionEnabled()
  val isLight = DiajakTheme.colors.isLight
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val highlightColor = if (isLight) Color(0x0A000000) else Color(0x14FFFFFF)
  val backgroundColor by animateColorAsState(
    targetValue = if (isPressed && enabled) highlightColor else Color.Transparent,
    animationSpec = tween(durationMillis = if (reduceMotion) 0 else 110),
    label = "soft_row_highlight",
  )

  this
    .background(backgroundColor)
    .clickable(
      interactionSource = interactionSource,
      indication = null,
      enabled = enabled,
      onClickLabel = onClickLabel,
      role = role,
      onClick = onClick,
    )
}
