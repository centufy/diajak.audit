package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DiajakTheme

@Composable
fun CircleIconButton(
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  backgroundColor: Color = DiajakTheme.colors.surfaceSoft,
  borderWidth: Dp = 0.dp,
  borderColor: Color = Color.Transparent,
  shadowElevation: Dp = 0.dp,
  iconContent: @Composable () -> Unit,
) {
  Box(
    modifier = modifier
      .size(DiajakTheme.sizes.circleButtonSize)
      .softClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .then(
        if (shadowElevation > 0.dp) {
          Modifier.shadow(
            elevation = shadowElevation,
            shape = CircleShape,
            ambientColor = Color(0x18000000),
            spotColor = Color(0x1F000000),
          )
        } else {
          Modifier
        },
      )
      .clip(CircleShape)
      .background(backgroundColor)
      .then(
        if (borderWidth > 0.dp) {
          Modifier.border(width = borderWidth, color = borderColor, shape = CircleShape)
        } else {
          Modifier
        },
      )
      .semantics { this.contentDescription = contentDescription },
    contentAlignment = Alignment.Center,
  ) {
    iconContent()
  }
}
