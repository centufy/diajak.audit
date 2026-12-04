package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DiajakTheme

@Composable
fun TagCardHorizontal(
  title: String,
  dateTimeLabel: String,
  location: String,
  gradientColors: List<Color>,
  onTagClick: () -> Unit,
  modifier: Modifier = Modifier,
  @DrawableRes photoRes: Int? = null,
  emoji: String = "",
) {
  val cardShape = DiajakTheme.radius.largeCardShape

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(168.dp)
      .softClickable(
        role = Role.Button,
        onClick = onTagClick,
      )
      .shadow(
        elevation = 10.dp,
        shape = cardShape,
        ambientColor = Color(0x18000000),
        spotColor = Color(0x1F000000),
      )
      .clip(cardShape)
      .background(DiajakTheme.colors.background)
      .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, cardShape),
  ) {
    Row(modifier = Modifier.fillMaxSize()) {
      // Left 38% Media Panel flush to top, bottom, and left edges
      Box(
        modifier = Modifier
          .weight(0.38f)
          .fillMaxHeight()
          .background(Brush.linearGradient(colors = gradientColors)),
      ) {
        if (photoRes != null) {
          Image(
            painter = painterResource(id = photoRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          // Subtle left scrim so the white tag hole & ring remain sharp over bright photos
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(Color(0x45000000), Color.Transparent),
                )
              ),
          )
        } else if (emoji.isNotEmpty()) {
          Text(
            text = emoji,
            fontSize = 42.sp,
            modifier = Modifier
              .align(Alignment.Center)
              .padding(start = 26.dp),
          )
        }

        // Physical tag hole + ring at vertical center, 14dp from left edge
        Box(
          modifier = Modifier
            .align(Alignment.CenterStart)
            .padding(start = 14.dp)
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

      // Right 62% Info Column
      Column(
        modifier = Modifier
          .weight(0.62f)
          .fillMaxHeight()
          .background(DiajakTheme.colors.background)
          .padding(horizontal = DiajakTheme.spacing.md, vertical = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = title,
          style = DiajakTheme.typography.eventTitle.copy(fontSize = 16.sp, lineHeight = 20.sp),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = dateTimeLabel,
          style = DiajakTheme.typography.caption.copy(fontSize = 14.sp, lineHeight = 18.sp),
          color = DiajakTheme.colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

        Text(
          text = location,
          style = DiajakTheme.typography.caption.copy(fontSize = 14.sp, lineHeight = 18.sp),
          color = DiajakTheme.colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
