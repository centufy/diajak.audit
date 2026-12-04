package com.example.ui.auth

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GoogleLogoIcon
import com.example.ui.components.softClickable
import com.example.ui.theme.DiajakTheme
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
  onBackClick: () -> Unit,
  onLoginSuccess: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val reduceMotion = remember(context) {
    runCatching {
      Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
      ) == 0f
    }.getOrDefault(false)
  }

  var showAccountSheet by remember { mutableStateOf(false) }
  var isLoading by remember { mutableStateOf(false) }
  var isExiting by remember { mutableStateOf(false) }

  LaunchedEffect(isLoading) {
    if (isLoading) {
      delay(900L)
      if (reduceMotion) {
        onLoginSuccess()
      } else {
        isExiting = true
        delay(300L)
        onLoginSuccess()
      }
    }
  }

  val exitAlpha by animateFloatAsState(
    targetValue = if (isExiting) 0f else 1f,
    animationSpec = tween(durationMillis = if (reduceMotion) 0 else 300),
    label = "login_exit_alpha",
  )
  val exitScale by animateFloatAsState(
    targetValue = if (isExiting) 1.02f else 1f,
    animationSpec = tween(durationMillis = if (reduceMotion) 0 else 300),
    label = "login_exit_scale",
  )

  BackHandler(enabled = !isLoading && !isExiting) {
    if (showAccountSheet) {
      showAccountSheet = false
    } else {
      onBackClick()
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .graphicsLayer {
        alpha = exitAlpha
        scaleX = exitScale
        scaleY = exitScale
      }
      .background(DiajakTheme.colors.background)
      .pointerInput(Unit) { detectTapGestures { /* block touches to underlying screen */ } }
      .testTag("login_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = DiajakTheme.sizes.maxContentWidth)
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(
          horizontal = DiajakTheme.spacing.screenHorizontal,
          vertical = DiajakTheme.spacing.xl,
        ),
    ) {
      // 1. Wordmark Logo
      Row(
        modifier = Modifier.testTag("login_wordmark"),
        verticalAlignment = Alignment.Top,
      ) {
        Text(
          text = stringResource(R.string.login_brand_name),
          style = DiajakTheme.typography.profileNameSuccessTitle,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Box(
          modifier = Modifier
            .padding(top = 6.dp)
            .size(8.dp)
            .clip(CircleShape)
            .background(DiajakTheme.colors.accent),
        )
      }

      // 2. Centered Stacked Hang-Tag Illustration
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        LoginHangTagsIllustration()
      }

      // 3. Headline
      Text(
        text = stringResource(R.string.login_headline),
        style = DiajakTheme.typography.pageTitle,
        modifier = Modifier.testTag("login_headline"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      // 4. Subtitle
      Text(
        text = stringResource(R.string.login_subtitle),
        style = DiajakTheme.typography.body,
        color = DiajakTheme.colors.textSecondary,
        modifier = Modifier.testTag("login_subtitle"),
      )

      Spacer(modifier = Modifier.height(24.dp))

      // 5. Continue with Google Button
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(DiajakTheme.sizes.primaryButtonHeight)
          .softClickable(
            enabled = !isLoading && !isExiting,
            role = Role.Button,
            onClick = { showAccountSheet = true },
          )
          .alpha(if (isLoading) 0.7f else 1f)
          .clip(DiajakTheme.radius.buttonAndFieldShape)
          .background(DiajakTheme.colors.background)
          .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, DiajakTheme.radius.buttonAndFieldShape)
          .testTag("login_google_button"),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (isLoading) {
          LoginLoadingSpinner(
            reduceMotion = reduceMotion,
            modifier = Modifier.size(24.dp),
          )
          Text(
            text = stringResource(R.string.login_google_connecting),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.textPrimary,
          )
        } else {
          GoogleLogoIcon(size = 24.dp)
          Text(
            text = stringResource(R.string.login_google_button),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.textPrimary,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 6. Legal Note
      Text(
        text = stringResource(R.string.login_legal_note),
        style = DiajakTheme.typography.caption,
        textAlign = TextAlign.Center,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp),
      )
    }

    // Scrim for Account Picker Bottom Sheet
    AnimatedVisibility(
      visible = showAccountSheet,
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
            onClick = { showAccountSheet = false },
          ),
      )
    }

    // Account Picker Bottom Sheet
    AnimatedVisibility(
      visible = showAccountSheet,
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
      GoogleAccountPickerBottomSheet(
        onDismiss = { showAccountSheet = false },
        onAccountSelected = {
          showAccountSheet = false
          isLoading = true
        },
      )
    }
  }
}

@Composable
private fun LoginHangTagsIllustration() {
  val cardShape = DiajakTheme.radius.largeCardShape
  val gradStart = DiajakTheme.colors.progressGradientStart
  val gradMid = DiajakTheme.colors.progressGradientMid
  val gradEnd = DiajakTheme.colors.progressGradientEnd

  Box(
    modifier = Modifier.fillMaxWidth(),
    contentAlignment = Alignment.Center,
  ) {
    // Back Tag (left)
    Box(
      modifier = Modifier
        .offset(x = (-30).dp, y = 10.dp)
        .rotate(-9f)
        .size(width = 200.dp, height = 248.dp)
        .clip(cardShape)
        .background(DiajakTheme.colors.surfaceSoft)
        .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, cardShape),
    ) {
      LoginTagHole(holeFillColor = DiajakTheme.colors.background)

      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(start = 20.dp, end = 20.dp, top = 56.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "☕",
          fontSize = 48.sp,
        )
        Column {
          Text(
            text = stringResource(R.string.login_tag_back_title),
            style = DiajakTheme.typography.eventTitle.copy(fontWeight = FontWeight.ExtraBold),
            color = DiajakTheme.colors.textSecondary,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.login_tag_back_caption),
            style = DiajakTheme.typography.caption,
            color = DiajakTheme.colors.textSecondary.copy(alpha = 0.85f),
          )
        }
      }
    }

    // Front Tag (right, stacked on top)
    Box(
      modifier = Modifier
        .offset(x = 26.dp, y = (-6).dp)
        .rotate(6f)
        .size(width = 200.dp, height = 248.dp)
        .shadow(
          elevation = 8.dp,
          shape = cardShape,
          ambientColor = Color(0x18000000),
          spotColor = Color(0x1F000000),
        )
        .clip(cardShape)
        .drawBehind {
          drawRect(
            brush = Brush.linearGradient(
              colorStops = arrayOf(
                0.0f to gradStart,
                0.55f to gradMid,
                1.0f to gradEnd,
              ),
              start = Offset.Zero,
              end = Offset(size.width, size.height),
            ),
          )
        },
    ) {
      LoginTagHole(holeFillColor = DiajakTheme.colors.surfaceSoft)

      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(start = 20.dp, end = 20.dp, top = 56.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "\uD83C\uDFB2",
          fontSize = 48.sp,
        )
        Column {
          Text(
            text = stringResource(R.string.login_tag_front_title),
            style = DiajakTheme.typography.eventTitle.copy(fontWeight = FontWeight.ExtraBold),
            color = DiajakTheme.colors.onAccent,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.login_tag_front_caption),
            style = DiajakTheme.typography.caption,
            color = DiajakTheme.colors.onAccent.copy(alpha = 0.85f),
          )
        }
      }
    }
  }
}

@Composable
private fun LoginTagHole(
  holeFillColor: Color,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(top = 13.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    Box(
      modifier = Modifier
        .size(DiajakTheme.sizes.tagRingDiameter)
        .clip(CircleShape)
        .background(holeFillColor)
        .border(
          width = DiajakTheme.sizes.tagRingBorder,
          color = DiajakTheme.colors.tagHoleRing,
          shape = CircleShape,
        ),
    )
  }
}

@Composable
private fun LoginLoadingSpinner(
  reduceMotion: Boolean,
  modifier: Modifier = Modifier,
) {
  val trackColor = DiajakTheme.colors.border
  val arcColor = DiajakTheme.colors.accent

  val rotation = if (reduceMotion) {
    0f
  } else {
    val infiniteTransition = rememberInfiniteTransition(label = "login_spinner_transition")
    val animatedAngle by infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 800, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
      label = "login_spinner_angle",
    )
    animatedAngle
  }

  Canvas(modifier = modifier) {
    val strokePx = 3.dp.toPx()
    drawCircle(
      color = trackColor,
      style = Stroke(width = strokePx),
    )
    drawArc(
      color = arcColor,
      startAngle = rotation - 90f,
      sweepAngle = 90f,
      useCenter = false,
      style = Stroke(width = strokePx, cap = StrokeCap.Round),
    )
  }
}
