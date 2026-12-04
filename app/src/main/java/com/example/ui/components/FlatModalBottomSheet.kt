package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme

@Composable
fun FlatModalBottomSheet(
  visible: Boolean,
  title: String,
  onDismiss: () -> Unit,
  sheetTestTag: String,
  content: @Composable ColumnScope.() -> Unit,
) {
  val reduceMotion = rememberReduceMotionEnabled()

  if (visible) {
    BackHandler(onBack = onDismiss)
  }

  Box(modifier = Modifier.fillMaxSize()) {
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200)),
      exit = fadeOut(animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200)),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(DiajakTheme.colors.scrim)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          ),
      )
    }

    AnimatedVisibility(
      visible = visible,
      enter = slideInVertically(
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 240),
        initialOffsetY = { it },
      ),
      exit = slideOutVertically(
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200),
        targetOffsetY = { it },
      ),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Surface(
        shape = DiajakTheme.radius.bottomSheetShape,
        color = DiajakTheme.colors.background,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .pointerInput(Unit) { detectTapGestures { /* consume touches on sheet surface */ } }
          .testTag(sheetTestTag),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(bottom = DiajakTheme.spacing.xl),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
              .padding(top = DiajakTheme.spacing.lg, bottom = DiajakTheme.spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = title,
              style = DiajakTheme.typography.sectionTitle,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
            CircleIconButton(
              contentDescription = stringResource(R.string.activity_tag_close_button),
              onClick = onDismiss,
              backgroundColor = DiajakTheme.colors.surfaceSoft,
              modifier = Modifier.testTag("${sheetTestTag}_close_button"),
            ) {
              CloseXIcon(
                tint = DiajakTheme.colors.textPrimary,
                size = DiajakTheme.sizes.searchAndChipIconSize,
              )
            }
          }

          HorizontalDivider(
            thickness = DiajakTheme.sizes.hairline,
            color = DiajakTheme.colors.border,
          )

          content()
        }
      }
    }
  }
}
