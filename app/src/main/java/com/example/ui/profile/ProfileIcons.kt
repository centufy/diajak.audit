package com.example.ui.profile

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
fun CameraOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 18.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val body = Path().apply {
      moveTo(4.2f * s, 7.6f * s)
      lineTo(7.4f * s, 7.6f * s)
      lineTo(9.0f * s, 5.2f * s)
      lineTo(15.0f * s, 5.2f * s)
      lineTo(16.6f * s, 7.6f * s)
      lineTo(19.8f * s, 7.6f * s)
      cubicTo(20.8f * s, 7.6f * s, 21.4f * s, 8.2f * s, 21.4f * s, 9.2f * s)
      lineTo(21.4f * s, 17.8f * s)
      cubicTo(21.4f * s, 18.8f * s, 20.8f * s, 19.4f * s, 19.8f * s, 19.4f * s)
      lineTo(4.2f * s, 19.4f * s)
      cubicTo(3.2f * s, 19.4f * s, 2.6f * s, 18.8f * s, 2.6f * s, 17.8f * s)
      lineTo(2.6f * s, 9.2f * s)
      cubicTo(2.6f * s, 8.2f * s, 3.2f * s, 7.6f * s, 4.2f * s, 7.6f * s)
      close()
    }
    drawPath(path = body, color = tint, style = stroke)
    drawCircle(
      color = tint,
      radius = 3.4f * s,
      center = Offset(12f * s, 13.3f * s),
      style = stroke,
    )
  }
}

@Composable
fun ChevronRightIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
  strokeWidth: Dp = 1.7.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val arrow = Path().apply {
      moveTo(9.2f * s, 6.2f * s)
      lineTo(15.2f * s, 12.0f * s)
      lineTo(9.2f * s, 17.8f * s)
    }
    drawPath(path = arrow, color = tint, style = stroke)
  }
}

@Composable
fun SwapModeArrowsIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val topArrow = Path().apply {
      moveTo(4.2f * s, 10.6f * s)
      lineTo(4.2f * s, 7.6f * s)
      lineTo(19.2f * s, 7.6f * s)
    }
    drawPath(path = topArrow, color = tint, style = stroke)
    val topHead = Path().apply {
      moveTo(16.2f * s, 4.6f * s)
      lineTo(19.4f * s, 7.6f * s)
      lineTo(16.2f * s, 10.6f * s)
    }
    drawPath(path = topHead, color = tint, style = stroke)

    val bottomArrow = Path().apply {
      moveTo(19.8f * s, 13.4f * s)
      lineTo(19.8f * s, 16.4f * s)
      lineTo(4.8f * s, 16.4f * s)
    }
    drawPath(path = bottomArrow, color = tint, style = stroke)
    val bottomHead = Path().apply {
      moveTo(7.8f * s, 13.4f * s)
      lineTo(4.6f * s, 16.4f * s)
      lineTo(7.8f * s, 19.4f * s)
    }
    drawPath(path = bottomHead, color = tint, style = stroke)
  }
}

@Composable
fun GearOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val cx = 12f * s
    val cy = 12f * s
    val outerR = 9.2f * s
    val innerR = 7.1f * s
    val teeth = 8
    val path = Path()
    val step = (2.0 * PI) / teeth
    for (i in 0 until teeth) {
      val baseAngle = i * step - PI / 2.0
      val a0 = baseAngle - step * 0.24
      val a1 = baseAngle - step * 0.14
      val a2 = baseAngle + step * 0.14
      val a3 = baseAngle + step * 0.24
      val p0x = cx + (innerR * cos(a0)).toFloat()
      val p0y = cy + (innerR * sin(a0)).toFloat()
      val p1x = cx + (outerR * cos(a1)).toFloat()
      val p1y = cy + (outerR * sin(a1)).toFloat()
      val p2x = cx + (outerR * cos(a2)).toFloat()
      val p2y = cy + (outerR * sin(a2)).toFloat()
      val p3x = cx + (innerR * cos(a3)).toFloat()
      val p3y = cy + (innerR * sin(a3)).toFloat()
      if (i == 0) {
        path.moveTo(p0x, p0y)
      } else {
        path.lineTo(p0x, p0y)
      }
      path.lineTo(p1x, p1y)
      path.lineTo(p2x, p2y)
      path.lineTo(p3x, p3y)
    }
    path.close()
    drawPath(path = path, color = tint, style = stroke)
    drawCircle(
      color = tint,
      radius = 2.8f * s,
      center = Offset(cx, cy),
      style = stroke,
    )
  }
}

@Composable
fun MenuLinesIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val strokePx = strokeWidth.toPx()
    val startX = 3.8f * s
    val endX = 20.2f * s
    listOf(6.5f, 12.0f, 17.5f).forEach { y ->
      drawLine(
        color = tint,
        start = Offset(startX, y * s),
        end = Offset(endX, y * s),
        strokeWidth = strokePx,
        cap = StrokeCap.Round,
      )
    }
  }
}

@Composable
fun HelpCircleOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(
      color = tint,
      radius = 9.0f * s,
      center = Offset(12f * s, 12f * s),
      style = stroke,
    )
    val qMark = Path().apply {
      moveTo(9.4f * s, 9.4f * s)
      cubicTo(9.6f * s, 7.4f * s, 11.4f * s, 6.8f * s, 12.6f * s, 7.1f * s)
      cubicTo(14.0f * s, 7.4f * s, 14.8f * s, 8.6f * s, 14.4f * s, 10.0f * s)
      cubicTo(14.0f * s, 11.2f * s, 12.0f * s, 11.7f * s, 12.0f * s, 13.4f * s)
    }
    drawPath(path = qMark, color = tint, style = stroke)
    drawCircle(
      color = tint,
      radius = 1.0.dp.toPx(),
      center = Offset(12f * s, 16.5f * s),
    )
  }
}

@Composable
fun PersonOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(
      color = tint,
      radius = 3.5f * s,
      center = Offset(12f * s, 7.7f * s),
      style = stroke,
    )
    val shoulders = Path().apply {
      moveTo(5.2f * s, 19.4f * s)
      cubicTo(5.2f * s, 15.6f * s, 8.1f * s, 13.8f * s, 12f * s, 13.8f * s)
      cubicTo(15.9f * s, 13.8f * s, 18.8f * s, 15.6f * s, 18.8f * s, 19.4f * s)
    }
    drawPath(path = shoulders, color = tint, style = stroke)
  }
}

@Composable
fun IdCardOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val thinStroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawRoundRect(
      color = tint,
      topLeft = Offset(3.0f * s, 5.4f * s),
      size = Size(18.0f * s, 13.2f * s),
      cornerRadius = CornerRadius(2.4f * s, 2.4f * s),
      style = stroke,
    )
    drawCircle(
      color = tint,
      radius = 1.6f * s,
      center = Offset(7.9f * s, 10.3f * s),
      style = thinStroke,
    )
    val miniShoulder = Path().apply {
      moveTo(5.4f * s, 14.9f * s)
      cubicTo(5.4f * s, 13.4f * s, 6.5f * s, 12.8f * s, 7.9f * s, 12.8f * s)
      cubicTo(9.3f * s, 12.8f * s, 10.4f * s, 13.4f * s, 10.4f * s, 14.9f * s)
    }
    drawPath(path = miniShoulder, color = tint, style = thinStroke)
    drawLine(
      color = tint,
      start = Offset(13.0f * s, 10.0f * s),
      end = Offset(18.0f * s, 10.0f * s),
      strokeWidth = thinStroke.width,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(13.0f * s, 13.6f * s),
      end = Offset(18.0f * s, 13.6f * s),
      strokeWidth = thinStroke.width,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun LockOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawRoundRect(
      color = tint,
      topLeft = Offset(4.8f * s, 10.2f * s),
      size = Size(14.4f * s, 9.6f * s),
      cornerRadius = CornerRadius(2.4f * s, 2.4f * s),
      style = stroke,
    )
    val shackle = Path().apply {
      moveTo(8.0f * s, 10.2f * s)
      lineTo(8.0f * s, 7.6f * s)
      cubicTo(8.0f * s, 5.2f * s, 9.7f * s, 3.8f * s, 12.0f * s, 3.8f * s)
      cubicTo(14.3f * s, 3.8f * s, 16.0f * s, 5.2f * s, 16.0f * s, 7.6f * s)
      lineTo(16.0f * s, 10.2f * s)
    }
    drawPath(path = shackle, color = tint, style = stroke)
  }
}

@Composable
fun PersonAddOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(
      color = tint,
      radius = 3.3f * s,
      center = Offset(9.2f * s, 7.8f * s),
      style = stroke,
    )
    val shoulders = Path().apply {
      moveTo(3.4f * s, 19.2f * s)
      cubicTo(3.4f * s, 15.8f * s, 6.0f * s, 13.8f * s, 9.2f * s, 13.8f * s)
      cubicTo(12.4f * s, 13.8f * s, 15.0f * s, 15.8f * s, 15.0f * s, 19.2f * s)
    }
    drawPath(path = shoulders, color = tint, style = stroke)
    drawLine(
      color = tint,
      start = Offset(18.2f * s, 8.0f * s),
      end = Offset(18.2f * s, 13.4f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(15.5f * s, 10.7f * s),
      end = Offset(20.9f * s, 10.7f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun MegaphoneOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val horn = Path().apply {
      moveTo(4.2f * s, 11.4f * s)
      lineTo(18.6f * s, 5.6f * s)
      lineTo(18.6f * s, 17.2f * s)
      lineTo(4.2f * s, 13.2f * s)
      close()
    }
    drawPath(path = horn, color = tint, style = stroke)
    val handle = Path().apply {
      moveTo(7.2f * s, 14.0f * s)
      lineTo(8.2f * s, 18.4f * s)
      lineTo(11.0f * s, 18.4f * s)
      lineTo(10.3f * s, 14.9f * s)
    }
    drawPath(path = handle, color = tint, style = stroke)
  }
}

@Composable
fun DocumentOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawRoundRect(
      color = tint,
      topLeft = Offset(4.8f * s, 4.4f * s),
      size = Size(14.4f * s, 15.2f * s),
      cornerRadius = CornerRadius(2.8f * s, 2.8f * s),
      style = stroke,
    )
    drawLine(
      color = tint,
      start = Offset(8.4f * s, 9.8f * s),
      end = Offset(15.6f * s, 9.8f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(8.4f * s, 13.6f * s),
      end = Offset(13.8f * s, 13.6f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun DoorExitOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val door = Path().apply {
      moveTo(7.2f * s, 19.6f * s)
      lineTo(7.2f * s, 4.4f * s)
      lineTo(16.8f * s, 4.4f * s)
      lineTo(16.8f * s, 19.6f * s)
    }
    drawPath(path = door, color = tint, style = stroke)
    drawLine(
      color = tint,
      start = Offset(4.4f * s, 19.6f * s),
      end = Offset(19.6f * s, 19.6f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
    drawCircle(
      color = tint,
      radius = 0.95.dp.toPx(),
      center = Offset(10.0f * s, 12.2f * s),
    )
  }
}

@Composable
fun FootprintsOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 19.dp,
  strokeWidth: Dp = 1.8.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Left footprint (slightly higher)
    val leftFoot = Path().apply {
      moveTo(7.4f * s, 3.6f * s)
      cubicTo(9.4f * s, 3.6f * s, 10.6f * s, 5.4f * s, 10.4f * s, 7.6f * s)
      cubicTo(10.3f * s, 9.2f * s, 9.6f * s, 10.6f * s, 9.7f * s, 12.4f * s)
      cubicTo(9.9f * s, 14.0f * s, 9.5f * s, 15.8f * s, 7.6f * s, 15.8f * s)
      cubicTo(5.8f * s, 15.8f * s, 5.2f * s, 14.2f * s, 5.3f * s, 12.4f * s)
      cubicTo(5.4f * s, 10.6f * s, 4.7f * s, 9.2f * s, 4.7f * s, 7.4f * s)
      cubicTo(4.7f * s, 5.2f * s, 5.7f * s, 3.6f * s, 7.4f * s, 3.6f * s)
      close()
    }
    drawPath(path = leftFoot, color = tint, style = stroke)

    // Right footprint (slightly lower)
    val rightFoot = Path().apply {
      moveTo(16.6f * s, 8.2f * s)
      cubicTo(18.4f * s, 8.2f * s, 19.3f * s, 9.8f * s, 19.3f * s, 12.0f * s)
      cubicTo(19.3f * s, 13.8f * s, 18.6f * s, 15.2f * s, 18.7f * s, 17.0f * s)
      cubicTo(18.8f * s, 18.8f * s, 18.2f * s, 20.4f * s, 16.4f * s, 20.4f * s)
      cubicTo(14.5f * s, 20.4f * s, 14.1f * s, 18.6f * s, 14.3f * s, 17.0f * s)
      cubicTo(14.4f * s, 15.2f * s, 13.7f * s, 13.8f * s, 13.6f * s, 12.2f * s)
      cubicTo(13.4f * s, 10.0f * s, 14.6f * s, 8.2f * s, 16.6f * s, 8.2f * s)
      close()
    }
    drawPath(path = rightFoot, color = tint, style = stroke)
  }
}
