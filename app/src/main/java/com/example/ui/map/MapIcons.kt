package com.example.ui.map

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
fun BackChevronIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val path = Path().apply {
      moveTo(14.8f * s, 5.5f * s)
      lineTo(8.5f * s, 12f * s)
      lineTo(14.8f * s, 18.5f * s)
    }
    drawPath(path = path, color = tint, style = stroke)
  }
}

@Composable
fun FilterSlidersIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val strokeWidth = 1.7.dp.toPx()
    // Top line + knob
    drawLine(
      color = tint,
      start = Offset(4f * s, 8f * s),
      end = Offset(12.2f * s, 8f * s),
      strokeWidth = strokeWidth,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(17.2f * s, 8f * s),
      end = Offset(20f * s, 8f * s),
      strokeWidth = strokeWidth,
      cap = StrokeCap.Round,
    )
    drawCircle(
      color = tint,
      radius = 2.4f * s,
      center = Offset(14.7f * s, 8f * s),
      style = Stroke(width = strokeWidth),
    )

    // Bottom line + knob
    drawLine(
      color = tint,
      start = Offset(4f * s, 16f * s),
      end = Offset(6.8f * s, 16f * s),
      strokeWidth = strokeWidth,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(11.8f * s, 16f * s),
      end = Offset(20f * s, 16f * s),
      strokeWidth = strokeWidth,
      cap = StrokeCap.Round,
    )
    drawCircle(
      color = tint,
      radius = 2.4f * s,
      center = Offset(9.3f * s, 16f * s),
      style = Stroke(width = strokeWidth),
    )
  }
}

@Composable
fun CloseXIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 18.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = 1.8.dp.toPx()
    drawLine(
      color = tint,
      start = Offset(6f * s, 6f * s),
      end = Offset(18f * s, 18f * s),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(18f * s, 6f * s),
      end = Offset(6f * s, 18f * s),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun CategoryEsportIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawRoundRect(
      color = tint,
      topLeft = Offset(3.2f * s, 7.2f * s),
      size = Size(17.6f * s, 9.6f * s),
      cornerRadius = CornerRadius(4.8f * s, 4.8f * s),
      style = stroke,
    )
    // D-pad left
    drawLine(color = tint, start = Offset(6.5f * s, 12f * s), end = Offset(10.1f * s, 12f * s), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color = tint, start = Offset(8.3f * s, 10.2f * s), end = Offset(8.3f * s, 13.8f * s), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
    // Buttons right
    drawCircle(color = tint, radius = 1.1f * s, center = Offset(14.8f * s, 10.8f * s))
    drawCircle(color = tint, radius = 1.1f * s, center = Offset(17.0f * s, 13.0f * s))
  }
}

@Composable
fun CategoryHikingIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val path = Path().apply {
      moveTo(3.2f * s, 18.2f * s)
      lineTo(9.4f * s, 7.0f * s)
      lineTo(13.8f * s, 14.2f * s)
      lineTo(16.2f * s, 10.6f * s)
      lineTo(20.8f * s, 18.2f * s)
      close()
    }
    drawPath(path = path, color = tint, style = stroke)
  }
}

@Composable
fun CategoryCreativeIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val path = Path().apply {
      moveTo(15.6f * s, 4.6f * s)
      lineTo(19.4f * s, 8.4f * s)
      lineTo(8.6f * s, 19.2f * s)
      lineTo(4.4f * s, 19.6f * s)
      lineTo(4.8f * s, 15.4f * s)
      close()
    }
    drawPath(path = path, color = tint, style = stroke)
    drawLine(
      color = tint,
      start = Offset(13.2f * s, 7.0f * s),
      end = Offset(17.0f * s, 10.8f * s),
      strokeWidth = 1.6.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun CategorySportsPentagonIcon(tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(color = tint, radius = 8.4f * s, center = Offset(12f * s, 12f * s), style = stroke)
    val pentagon = Path().apply {
      moveTo(12f * s, 7.6f * s)
      lineTo(16.2f * s, 10.7f * s)
      lineTo(14.6f * s, 15.6f * s)
      lineTo(9.4f * s, 15.6f * s)
      lineTo(7.8f * s, 10.7f * s)
      close()
    }
    drawPath(path = pentagon, color = tint, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
  }
}
