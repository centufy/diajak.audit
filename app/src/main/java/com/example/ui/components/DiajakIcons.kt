package com.example.ui.components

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

@Composable
fun BellOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val bellPath = Path().apply {
      moveTo(18f * s, 8.5f * s)
      cubicTo(18f * s, 5.19f * s, 15.31f * s, 2.5f * s, 12f * s, 2.5f * s)
      cubicTo(8.69f * s, 2.5f * s, 6f * s, 5.19f * s, 6f * s, 8.5f * s)
      cubicTo(6f * s, 13.5f * s, 3.8f * s, 15.4f * s, 3.5f * s, 16.5f * s)
      cubicTo(3.3f * s, 17.2f * s, 3.8f * s, 17.8f * s, 4.6f * s, 17.8f * s)
      lineTo(19.4f * s, 17.8f * s)
      cubicTo(20.2f * s, 17.8f * s, 20.7f * s, 17.2f * s, 20.5f * s, 16.5f * s)
      cubicTo(20.2f * s, 15.4f * s, 18f * s, 13.5f * s, 18f * s, 8.5f * s)
      close()
    }
    drawPath(bellPath, color = tint, style = stroke)
    val clapper = Path().apply {
      moveTo(10f * s, 18.2f * s)
      cubicTo(10.3f * s, 19.9f * s, 13.7f * s, 19.9f * s, 14f * s, 18.2f * s)
    }
    drawPath(clapper, color = tint, style = stroke)
  }
}

@Composable
fun SearchOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(
      color = tint,
      radius = 7.2f * s,
      center = Offset(10.5f * s, 10.5f * s),
      style = stroke,
    )
    drawLine(
      color = tint,
      start = Offset(15.9f * s, 15.9f * s),
      end = Offset(20.5f * s, 20.5f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun LocationPinOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 15.dp,
  strokeWidth: Dp = 1.6.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val pin = Path().apply {
      moveTo(12f * s, 21f * s)
      cubicTo(12f * s, 21f * s, 19f * s, 15.2f * s, 19f * s, 9.8f * s)
      cubicTo(19f * s, 5.9f * s, 15.87f * s, 2.8f * s, 12f * s, 2.8f * s)
      cubicTo(8.13f * s, 2.8f * s, 5f * s, 5.9f * s, 5f * s, 9.8f * s)
      cubicTo(5f * s, 15.2f * s, 12f * s, 21f * s, 12f * s, 21f * s)
      close()
    }
    drawPath(pin, color = tint, style = stroke)
    drawCircle(
      color = tint,
      radius = 2.4f * s,
      center = Offset(12f * s, 9.8f * s),
      style = stroke,
    )
  }
}

@Composable
fun HeartIcon(
  tint: Color,
  filled: Boolean,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
  outlineColor: Color = tint,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val heart = Path().apply {
      moveTo(12f * s, 20.4f * s)
      cubicTo(11.6f * s, 20.4f * s, 3.2f * s, 15.1f * s, 3.2f * s, 8.9f * s)
      cubicTo(3.2f * s, 5.8f * s, 5.6f * s, 3.6f * s, 8.4f * s, 3.6f * s)
      cubicTo(10.1f * s, 3.6f * s, 11.4f * s, 4.5f * s, 12f * s, 5.6f * s)
      cubicTo(12.6f * s, 4.5f * s, 13.9f * s, 3.6f * s, 15.6f * s, 3.6f * s)
      cubicTo(18.4f * s, 3.6f * s, 20.8f * s, 5.8f * s, 20.8f * s, 8.9f * s)
      cubicTo(20.8f * s, 15.1f * s, 12.4f * s, 20.4f * s, 12f * s, 20.4f * s)
      close()
    }
    if (filled) {
      drawPath(heart, color = tint)
      drawPath(
        heart,
        color = outlineColor,
        style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    } else {
      drawPath(
        heart,
        color = tint,
        style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }
  }
}

@Composable
fun CategoryGridIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val r = CornerRadius(2.2f * s, 2.2f * s)
    val boxSize = Size(6.4f * s, 6.4f * s)
    drawRoundRect(color = tint, topLeft = Offset(3.8f * s, 3.8f * s), size = boxSize, cornerRadius = r, style = stroke)
    drawRoundRect(color = tint, topLeft = Offset(13.8f * s, 3.8f * s), size = boxSize, cornerRadius = r, style = stroke)
    drawRoundRect(color = tint, topLeft = Offset(3.8f * s, 13.8f * s), size = boxSize, cornerRadius = r, style = stroke)
    drawRoundRect(color = tint, topLeft = Offset(13.8f * s, 13.8f * s), size = boxSize, cornerRadius = r, style = stroke)
  }
}

@Composable
fun CategoryDumbbellIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val strokeWidth = 1.7.dp.toPx()
    // Center bar
    drawLine(color = tint, start = Offset(7.5f * s, 12f * s), end = Offset(16.5f * s, 12f * s), strokeWidth = strokeWidth, cap = StrokeCap.Round)
    // Inner plates
    drawLine(color = tint, start = Offset(7.2f * s, 7.2f * s), end = Offset(7.2f * s, 16.8f * s), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(16.8f * s, 7.2f * s), end = Offset(16.8f * s, 16.8f * s), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
    // Outer plates
    drawLine(color = tint, start = Offset(4.2f * s, 9f * s), end = Offset(4.2f * s, 15f * s), strokeWidth = 1.7.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(19.8f * s, 9f * s), end = Offset(19.8f * s, 15f * s), strokeWidth = 1.7.dp.toPx(), cap = StrokeCap.Round)
  }
}

@Composable
fun CategoryStopwatchIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Top button
    drawLine(color = tint, start = Offset(10f * s, 2.8f * s), end = Offset(14f * s, 2.8f * s), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(12f * s, 2.8f * s), end = Offset(12f * s, 5.2f * s), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Side pushers
    drawLine(color = tint, start = Offset(18.2f * s, 6.8f * s), end = Offset(19.8f * s, 5.2f * s), strokeWidth = stroke.width, cap = StrokeCap.Round)
    // Main dial
    drawCircle(color = tint, radius = 7.6f * s, center = Offset(12f * s, 13.2f * s), style = stroke)
    // Hand
    drawLine(color = tint, start = Offset(12f * s, 13.2f * s), end = Offset(15.2f * s, 10.2f * s), strokeWidth = stroke.width, cap = StrokeCap.Round)
  }
}

@Composable
fun CategorySportsIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val innerStroke = 1.6.dp.toPx()
    drawCircle(color = tint, radius = 8.4f * s, center = Offset(12f * s, 12f * s), style = stroke)
    drawLine(color = tint, start = Offset(3.6f * s, 12f * s), end = Offset(20.4f * s, 12f * s), strokeWidth = innerStroke, cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(12f * s, 3.6f * s), end = Offset(12f * s, 20.4f * s), strokeWidth = innerStroke, cap = StrokeCap.Round)
    val arc = Path().apply {
      moveTo(6.5f * s, 5.8f * s)
      cubicTo(10.2f * s, 9.2f * s, 10.2f * s, 14.8f * s, 6.5f * s, 18.2f * s)
    }
    drawPath(arc, color = tint, style = Stroke(width = innerStroke, cap = StrokeCap.Round))
  }
}

@Composable
fun CategoryCommunityIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(color = tint, radius = 3.2f * s, center = Offset(9.2f * s, 8.2f * s), style = stroke)
    val mainBody = Path().apply {
      moveTo(3.5f * s, 19.2f * s)
      cubicTo(3.5f * s, 15.8f * s, 6.0f * s, 14.2f * s, 9.2f * s, 14.2f * s)
      cubicTo(12.4f * s, 14.2f * s, 14.9f * s, 15.8f * s, 14.9f * s, 19.2f * s)
    }
    drawPath(mainBody, color = tint, style = stroke)
    drawCircle(color = tint, radius = 2.5f * s, center = Offset(16.6f * s, 9.2f * s), style = stroke)
    val sideBody = Path().apply {
      moveTo(16.8f * s, 14.4f * s)
      cubicTo(19.0f * s, 14.7f * s, 20.6f * s, 16.2f * s, 20.6f * s, 19.0f * s)
    }
    drawPath(sideBody, color = tint, style = stroke)
  }
}

@Composable
fun NavHomeOutlineIcon(
  tint: Color,
  strokeWidth: Dp,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val houseWithOpenDoor = Path().apply {
      moveTo(9.5f * s, 20.6f * s)
      lineTo(5.5f * s, 20.6f * s)
      cubicTo(4.7f * s, 20.6f * s, 4f * s, 20.0f * s, 4f * s, 19.2f * s)
      lineTo(4f * s, 10.2f * s)
      lineTo(12f * s, 3.6f * s)
      lineTo(20f * s, 10.2f * s)
      lineTo(20f * s, 19.2f * s)
      cubicTo(20f * s, 20.0f * s, 19.3f * s, 20.6f * s, 18.5f * s, 20.6f * s)
      lineTo(14.5f * s, 20.6f * s)
      lineTo(14.5f * s, 14.2f * s)
      cubicTo(14.5f * s, 12.8f * s, 9.5f * s, 12.8f * s, 9.5f * s, 14.2f * s)
      close()
    }
    drawPath(houseWithOpenDoor, color = tint, style = stroke)
  }
}

@Composable
fun NavActivityRouteIcon(
  tint: Color,
  strokeWidth: Dp,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Top-left node circle
    drawCircle(color = tint, radius = 2.4f * s, center = Offset(5.6f * s, 5.8f * s), style = stroke)
    // Bottom-right node circle
    drawCircle(color = tint, radius = 2.4f * s, center = Offset(18.4f * s, 18.2f * s), style = stroke)
    // S-curve route connecting them
    val route = Path().apply {
      moveTo(8.2f * s, 5.8f * s)
      lineTo(16.2f * s, 5.8f * s)
      cubicTo(19.2f * s, 5.8f * s, 19.2f * s, 12.0f * s, 16.2f * s, 12.0f * s)
      lineTo(7.8f * s, 12.0f * s)
      cubicTo(4.8f * s, 12.0f * s, 4.8f * s, 18.2f * s, 7.8f * s, 18.2f * s)
      lineTo(15.8f * s, 18.2f * s)
    }
    drawPath(route, color = tint, style = stroke)
  }
}

@Composable
fun NavMessageBubbleIcon(
  tint: Color,
  strokeWidth: Dp,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val bubble = Path().apply {
      moveTo(12f * s, 4.2f * s)
      cubicTo(16.9f * s, 4.2f * s, 20.6f * s, 7.4f * s, 20.6f * s, 11.4f * s)
      cubicTo(20.6f * s, 15.4f * s, 16.9f * s, 18.6f * s, 12f * s, 18.6f * s)
      cubicTo(10.6f * s, 18.6f * s, 9.2f * s, 18.3f * s, 8.0f * s, 17.8f * s)
      lineTo(4.4f * s, 19.4f * s)
      lineTo(5.4f * s, 15.9f * s)
      cubicTo(4.1f * s, 14.6f * s, 3.4f * s, 13.1f * s, 3.4f * s, 11.4f * s)
      cubicTo(3.4f * s, 7.4f * s, 7.1f * s, 4.2f * s, 12f * s, 4.2f * s)
      close()
    }
    drawPath(bubble, color = tint, style = stroke)
  }
}

@Composable
fun NavWalletOutlineIcon(
  tint: Color,
  strokeWidth: Dp,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Main wallet body
    drawRoundRect(
      color = tint,
      topLeft = Offset(3.4f * s, 6.8f * s),
      size = Size(16.6f * s, 13.0f * s),
      cornerRadius = CornerRadius(2.8f * s, 2.8f * s),
      style = stroke,
    )
    // Top pocket lip
    val topLip = Path().apply {
      moveTo(5.0f * s, 6.8f * s)
      lineTo(5.0f * s, 5.4f * s)
      cubicTo(5.0f * s, 4.4f * s, 5.8f * s, 3.8f * s, 6.8f * s, 3.8f * s)
      lineTo(17.4f * s, 3.8f * s)
      cubicTo(18.2f * s, 3.8f * s, 18.8f * s, 4.4f * s, 18.8f * s, 5.2f * s)
      lineTo(18.8f * s, 6.8f * s)
    }
    drawPath(topLip, color = tint, style = stroke)
    // Right clasp pocket
    val clasp = Path().apply {
      moveTo(20.0f * s, 10.8f * s)
      lineTo(15.6f * s, 10.8f * s)
      cubicTo(14.5f * s, 10.8f * s, 13.8f * s, 11.6f * s, 13.8f * s, 12.6f * s)
      lineTo(13.8f * s, 14.0f * s)
      cubicTo(13.8f * s, 15.0f * s, 14.5f * s, 15.8f * s, 15.6f * s, 15.8f * s)
      lineTo(20.0f * s, 15.8f * s)
    }
    drawPath(clasp, color = tint, style = stroke)
    // Clasp dot
    drawCircle(
      color = tint,
      radius = 0.95f * s,
      center = Offset(16.3f * s, 13.3f * s),
    )
  }
}

@Composable
fun PlusIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val strokePx = strokeWidth.toPx()
    drawLine(
      color = tint,
      start = Offset(12f * s, 5f * s),
      end = Offset(12f * s, 19f * s),
      strokeWidth = strokePx,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(5f * s, 12f * s),
      end = Offset(19f * s, 12f * s),
      strokeWidth = strokePx,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun SendOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val plane = Path().apply {
      moveTo(20.6f * s, 3.6f * s)
      lineTo(3.6f * s, 10.6f * s)
      lineTo(10.6f * s, 13.4f * s)
      lineTo(13.4f * s, 20.4f * s)
      close()
    }
    drawPath(path = plane, color = tint, style = stroke)
    drawLine(
      color = tint,
      start = Offset(20.6f * s, 3.6f * s),
      end = Offset(10.6f * s, 13.4f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun GoogleLogoIcon(
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f

    val bluePath = Path().apply {
      moveTo(22.56f * s, 12.25f * s)
      cubicTo(22.56f * s, 11.47f * s, 22.49f * s, 10.72f * s, 22.36f * s, 10.00f * s)
      lineTo(12.00f * s, 10.00f * s)
      lineTo(12.00f * s, 14.26f * s)
      lineTo(17.92f * s, 14.26f * s)
      cubicTo(17.66f * s, 15.63f * s, 16.88f * s, 16.79f * s, 15.71f * s, 17.57f * s)
      lineTo(19.28f * s, 20.34f * s)
      cubicTo(21.36f * s, 18.42f * s, 22.56f * s, 15.60f * s, 22.56f * s, 12.25f * s)
      close()
    }
    drawPath(path = bluePath, color = Color(0xFF4285F4))

    val greenPath = Path().apply {
      moveTo(12.00f * s, 23.00f * s)
      cubicTo(14.97f * s, 23.00f * s, 17.46f * s, 22.02f * s, 19.28f * s, 20.34f * s)
      lineTo(15.71f * s, 17.57f * s)
      cubicTo(14.73f * s, 18.23f * s, 13.48f * s, 18.63f * s, 12.00f * s, 18.63f * s)
      cubicTo(9.14f * s, 18.63f * s, 6.71f * s, 16.70f * s, 5.84f * s, 14.10f * s)
      lineTo(2.18f * s, 16.93f * s)
      cubicTo(3.99f * s, 20.53f * s, 7.70f * s, 23.00f * s, 12.00f * s, 23.00f * s)
      close()
    }
    drawPath(path = greenPath, color = Color(0xFF34A853))

    val yellowPath = Path().apply {
      moveTo(5.84f * s, 14.10f * s)
      cubicTo(5.62f * s, 13.44f * s, 5.49f * s, 12.74f * s, 5.49f * s, 12.00f * s)
      cubicTo(5.49f * s, 11.27f * s, 5.62f * s, 10.57f * s, 5.84f * s, 9.91f * s)
      lineTo(2.18f * s, 7.07f * s)
      cubicTo(1.43f * s, 8.55f * s, 1.00f * s, 10.22f * s, 1.00f * s, 12.00f * s)
      cubicTo(1.00f * s, 13.78f * s, 1.43f * s, 15.45f * s, 2.18f * s, 16.93f * s)
      lineTo(5.84f * s, 14.10f * s)
      close()
    }
    drawPath(path = yellowPath, color = Color(0xFFFBBC05))

    val redPath = Path().apply {
      moveTo(12.00f * s, 5.38f * s)
      cubicTo(13.62f * s, 5.38f * s, 15.06f * s, 5.94f * s, 16.21f * s, 7.02f * s)
      lineTo(19.36f * s, 3.87f * s)
      cubicTo(17.45f * s, 2.09f * s, 14.97f * s, 1.00f * s, 12.00f * s, 1.00f * s)
      cubicTo(7.70f * s, 1.00f * s, 3.99f * s, 3.47f * s, 2.18f * s, 7.07f * s)
      lineTo(5.84f * s, 9.91f * s)
      cubicTo(6.71f * s, 7.31f * s, 9.14f * s, 5.38f * s, 12.00f * s, 5.38f * s)
      close()
    }
    drawPath(path = redPath, color = Color(0xFFEA4335))
  }
}

