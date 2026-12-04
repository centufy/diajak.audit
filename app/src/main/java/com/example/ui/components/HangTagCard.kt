package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.theme.DiajakTheme

@Composable
fun HangTagCard(
  title: String,
  dateTitle: String,
  timeSubtitle: String,
  participantName: String,
  totalPriceLabel: String,
  location: String,
  bookingCode: String,
  modifier: Modifier = Modifier,
  @DrawableRes photoRes: Int? = null,
  gradientColors: List<Color> = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
  emoji: String = "",
  mediaHeight: Dp = 200.dp,
  cardTestTag: String = "tag_jejak_card",
) {
  val cardShape = DiajakTheme.radius.largeCardShape
  val cardTopOffset = 12.dp

  // Outer unclipped wrapper so the cord can curve above the top edge of the card
  BoxWithConstraints(
    modifier = modifier
      .fillMaxWidth()
      .testTag(cardTestTag),
  ) {
    val totalWidth = maxWidth

    // Tag White Card sitting 12dp below top of wrapper
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = cardTopOffset)
        .shadow(
          elevation = 16.dp,
          shape = cardShape,
          ambientColor = Color(0x18000000),
          spotColor = Color(0x1F000000),
        )
        .clip(cardShape)
        .background(DiajakTheme.colors.background)
        .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, cardShape),
    ) {
      // Top Media Area
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(mediaHeight)
          .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
          .background(Brush.linearGradient(colors = gradientColors)),
      ) {
        if (photoRes != null) {
          Image(
            painter = painterResource(id = photoRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(72.dp)
              .align(Alignment.TopCenter)
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0x45000000), Color.Transparent),
                )
              ),
          )
        } else if (emoji.isNotEmpty()) {
          Text(
            text = emoji,
            fontSize = 68.sp,
            modifier = Modifier
              .align(Alignment.Center)
              .padding(top = 12.dp),
          )
        }

        // Centered Tag Hole + Ring (24dp from top edge of card)
        Box(
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = DiajakTheme.sizes.tagHoleTopOffset)
            .size(DiajakTheme.sizes.tagRingDiameter)
            .clip(CircleShape)
            .background(Color.White)
            .border(
              width = DiajakTheme.sizes.tagRingBorder,
              color = DiajakTheme.colors.tagHoleRing,
              shape = CircleShape,
            ),
        )
      }

      // Bottom Info Details (20dp padding)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(DiajakTheme.spacing.lg),
      ) {
        Text(
          text = title,
          style = DiajakTheme.typography.eventTitle,
        )

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.md))

        Column(verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm)) {
          // Row 1: Date & Time
          Row(modifier = Modifier.fillMaxWidth()) {
            HangTagInfoCell(
              label = stringResource(R.string.tag_label_date),
              value = dateTitle,
              modifier = Modifier.weight(1f),
            )
            HangTagInfoCell(
              label = stringResource(R.string.tag_label_time),
              value = timeSubtitle,
              modifier = Modifier.weight(1f),
            )
          }

          // Row 2: Guest & Total
          Row(modifier = Modifier.fillMaxWidth()) {
            HangTagInfoCell(
              label = stringResource(R.string.tag_label_guest),
              value = participantName,
              modifier = Modifier.weight(1f),
            )
            HangTagInfoCell(
              label = stringResource(R.string.tag_label_total),
              value = totalPriceLabel,
              modifier = Modifier.weight(1f),
            )
          }

          // Row 3: Location
          HangTagInfoCell(
            label = stringResource(R.string.tag_label_location),
            value = location,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Subtle dashed ticket tear line
        val tearColor = DiajakTheme.colors.border
        val tearHeight = DiajakTheme.sizes.hairline
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(tearHeight),
        ) {
          drawLine(
            color = tearColor,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = tearHeight.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Barcode + Monospace Code
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          HangTagBarcodeCanvas(
            modifier = Modifier
              .fillMaxWidth(0.85f)
              .height(40.dp),
          )
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.xs))
          Text(
            text = bookingCode,
            style = DiajakTheme.typography.barcodeNumber,
            modifier = Modifier.testTag("tag_booking_code"),
          )
        }
      }
    }

    // Two dark curved cord strands emerging from the tag hole and looping past the top edge of card
    val cordColor = DiajakTheme.colors.darkPrimary
    val holeCenterOffsetDp = cardTopOffset + DiajakTheme.sizes.tagHoleTopOffset + DiajakTheme.sizes.tagRingDiameter / 2
    Canvas(
      modifier = Modifier
        .size(width = totalWidth, height = 64.dp)
        .align(Alignment.TopCenter)
        .zIndex(2f),
    ) {
      val holeCenterX = size.width / 2f
      val holeCenterY = holeCenterOffsetDp.toPx()
      val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)

      // Upper strand curving up-left above the top card edge
      val strandOne = Path().apply {
        moveTo(holeCenterX, holeCenterY)
        cubicTo(
          holeCenterX - 30.dp.toPx(),
          holeCenterY - 8.dp.toPx(),
          holeCenterX - 42.dp.toPx(),
          2.dp.toPx(),
          holeCenterX - 72.dp.toPx(),
          2.dp.toPx(),
        )
      }
      drawPath(path = strandOne, color = cordColor, style = stroke)

      // Lower companion strand curving slightly flatter to the left
      val strandTwo = Path().apply {
        moveTo(holeCenterX - 2.dp.toPx(), holeCenterY + 1.dp.toPx())
        cubicTo(
          holeCenterX - 28.dp.toPx(),
          holeCenterY - 2.dp.toPx(),
          holeCenterX - 46.dp.toPx(),
          12.dp.toPx(),
          holeCenterX - 74.dp.toPx(),
          12.dp.toPx(),
        )
      }
      drawPath(path = strandTwo, color = cordColor, style = stroke)
    }
  }
}

@Composable
private fun HangTagInfoCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.padding(end = 8.dp)) {
    Text(
      text = label,
      style = DiajakTheme.typography.overlineLabel,
      maxLines = 1,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = DiajakTheme.typography.tagValue,
    )
  }
}

@Composable
private fun HangTagBarcodeCanvas(
  modifier: Modifier = Modifier,
) {
  val barColor = DiajakTheme.colors.darkPrimary
  // Deterministic crisp Code-128 style bar/gap weights
  val barWidths = remember {
    listOf(
      3, 1, 2, 1, 4, 2, 1, 3, 1, 2, 3, 1, 1, 3, 2, 1, 4, 1, 2, 2,
      1, 3, 2, 1, 2, 4, 1, 2, 1, 3, 2, 1, 1, 4, 2, 1, 3, 1, 2, 1,
      3, 2, 1, 4, 1, 2, 3, 1, 2, 1, 3, 2,
    )
  }

  Canvas(modifier = modifier) {
    val totalUnits = barWidths.sum().toFloat()
    val unitWidth = size.width / totalUnits
    var x = 0f
    barWidths.forEachIndexed { index, units ->
      val w = units * unitWidth
      if (index % 2 == 0) {
        drawRect(
          color = barColor,
          topLeft = Offset(x, 0f),
          size = Size(w, size.height),
        )
      }
      x += w
    }
  }
}
