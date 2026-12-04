package com.example.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ShareOutOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
  strokeWidth: Dp = 1.9.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = Stroke(
      width = strokeWidth.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )
    // Open tray on bottom half
    val trayPath = Path().apply {
      moveTo(w * 0.22f, h * 0.48f)
      lineTo(w * 0.22f, h * 0.78f)
      quadraticTo(w * 0.22f, h * 0.86f, w * 0.30f, h * 0.86f)
      lineTo(w * 0.70f, h * 0.86f)
      quadraticTo(w * 0.78f, h * 0.86f, w * 0.78f, h * 0.78f)
      lineTo(w * 0.78f, h * 0.48f)
    }
    drawPath(path = trayPath, color = tint, style = stroke)

    // Upward stem & arrow head
    drawLine(
      color = tint,
      start = Offset(w * 0.50f, h * 0.62f),
      end = Offset(w * 0.50f, h * 0.16f),
      strokeWidth = strokeWidth.toPx(),
      cap = StrokeCap.Round,
    )
    val arrowPath = Path().apply {
      moveTo(w * 0.34f, h * 0.31f)
      lineTo(w * 0.50f, h * 0.15f)
      lineTo(w * 0.66f, h * 0.31f)
    }
    drawPath(path = arrowPath, color = tint, style = stroke)
  }
}

@Composable
fun MembersOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val stroke = Stroke(
      width = strokeWidth.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )
    // Primary person head & shoulders
    drawCircle(
      color = tint,
      radius = w * 0.16f,
      center = Offset(w * 0.38f, h * 0.34f),
      style = stroke,
    )
    val primaryArc = Path().apply {
      moveTo(w * 0.15f, h * 0.80f)
      cubicTo(w * 0.15f, h * 0.58f, w * 0.61f, h * 0.58f, w * 0.61f, h * 0.80f)
    }
    drawPath(path = primaryArc, color = tint, style = stroke)

    // Secondary person head & shoulder on right
    val secondHead = Path().apply {
      addArc(
        oval = androidx.compose.ui.geometry.Rect(
          left = w * 0.54f,
          top = h * 0.22f,
          right = w * 0.78f,
          bottom = h * 0.46f,
        ),
        startAngleDegrees = -70f,
        sweepAngleDegrees = 160f,
      )
    }
    drawPath(path = secondHead, color = tint, style = stroke)
    val secondArc = Path().apply {
      moveTo(w * 0.68f, h * 0.60f)
      cubicTo(w * 0.80f, h * 0.62f, w * 0.86f, h * 0.70f, w * 0.86f, h * 0.80f)
    }
    drawPath(path = secondArc, color = tint, style = stroke)
  }
}

@Composable
fun VerifiedCheckIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 9.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val path = Path().apply {
      moveTo(w * 0.18f, h * 0.52f)
      lineTo(w * 0.42f, h * 0.76f)
      lineTo(w * 0.84f, h * 0.26f)
    }
    drawPath(
      path = path,
      color = tint,
      style = Stroke(
        width = strokeWidth.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
      ),
    )
  }
}

@Composable
fun RatingStarIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 16.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val cx = this.size.width / 2f
    val cy = this.size.height / 2f
    val outerRadius = this.size.minDimension * 0.47f
    val innerRadius = outerRadius * 0.42f
    val path = Path()
    for (i in 0 until 10) {
      val angleRad = (-90.0 + i * 36.0) * PI / 180.0
      val radius = if (i % 2 == 0) outerRadius else innerRadius
      val x = cx + (radius * cos(angleRad)).toFloat()
      val y = cy + (radius * sin(angleRad)).toFloat()
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = tint)
  }
}
