package com.example.ui.payment

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DiajakTheme
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun PaymentProcessingScreen(
  onProcessingComplete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val latestOnComplete by rememberUpdatedState(onProcessingComplete)

  BackHandler(enabled = true) {
    // Keep user on processing transition until payment finishes
  }

  LaunchedEffect(Unit) {
    delay(2200L)
    latestOnComplete()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(DiajakTheme.colors.background)
      .padding(horizontal = 24.dp)
      .testTag("payment_processing_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      ThreeDotsWaveLoader()

      Spacer(modifier = Modifier.height(36.dp))

      Text(
        text = stringResource(R.string.payment_processing_title),
        style = DiajakTheme.typography.pageTitle.copy(
          fontSize = 22.sp,
          lineHeight = 28.sp,
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("payment_processing_text"),
      )
    }
  }
}

@Composable
private fun ThreeDotsWaveLoader(
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "three_dots_wave")
  val phase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 900, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "wave_phase",
  )

  val amplitudeDp = 7f
  val dotCount = 3

  Row(
    modifier = modifier
      .height(28.dp)
      .testTag("payment_processing_loader"),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    for (index in 0 until dotCount) {
      val shiftedPhase = phase - index * 0.16f
      val offsetYDp = (-amplitudeDp * sin(2.0 * PI * shiftedPhase)).toFloat()

      Box(
        modifier = Modifier
          .offset(y = offsetYDp.dp)
          .size(12.dp)
          .clip(CircleShape)
          .background(DiajakTheme.colors.darkPrimary),
      )
    }
  }
}
