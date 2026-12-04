package com.example.ui.payment

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.components.FlatModalBottomSheet
import com.example.ui.components.softClickable
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.detail.VerifiedCheckIcon
import com.example.ui.theme.DiajakTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BookingSuccessScreen(
  eventId: String,
  participantName: String,
  quantity: Int,
  onReadyClick: () -> Unit,
  modifier: Modifier = Modifier,
  onOpenGroupClick: (() -> Unit)? = null,
) {
  val detail = remember(eventId) {
    DetailSampleRepository.getDetailForEvent(
      rawEventId = eventId,
      favoriteIds = emptySet(),
    )
  }
  val event = detail.event
  val photoRes = remember(event.artwork) {
    DetailSampleRepository.drawableForArtwork(event.artwork)
  }

  val totalAmount = event.priceAmount * quantity
  val totalPriceLabel = remember(totalAmount) {
    if (totalAmount == 0) {
      "Gratis"
    } else {
      val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
      "Rp ${formatter.format(totalAmount)}"
    }
  }

  var showGroupDialog by remember { mutableStateOf(false) }

  BackHandler(onBack = onReadyClick)

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      bottomBar = {
        BookingSuccessBottomBar(
          onOpenGroupClick = {
            if (onOpenGroupClick != null) {
              onOpenGroupClick()
            } else {
              showGroupDialog = true
            }
          },
          onReadyClick = onReadyClick,
        )
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(DiajakTheme.colors.background)
          .padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier = Modifier
            .widthIn(max = DiajakTheme.sizes.maxContentWidth)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
            .testTag("booking_success_scroll"),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Spacer(modifier = Modifier.height(12.dp))

          // Celebration Header with floating confetti dots & 48dp/68dp check badge
          CelebrationTopHeader()

          Spacer(modifier = Modifier.height(DiajakTheme.spacing.xl))

          // Physical-inspired Tag Jejak Card with unclipped top cord
          TagJejakCard(
            photoRes = photoRes,
            title = event.title,
            dateTitle = detail.dateTitle,
            timeSubtitle = detail.timeSubtitle,
            participantName = participantName,
            totalPriceLabel = totalPriceLabel,
            location = event.location,
            bookingCode = "DJK-97DA67",
          )

          Spacer(modifier = Modifier.height(DiajakTheme.spacing.screenBottom))
        }
      }
    }

    FlatModalBottomSheet(
      visible = showGroupDialog,
      title = "Grup ${detail.creatorName}",
      onDismiss = { showGroupDialog = false },
      sheetTestTag = "booking_success_group_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
      ) {
        Text(
          text = "Kamu sudah tergabung di grup ajakan \"${event.title}\". Gunakan kode DJK-97DA67 saat bertemu di ${event.location}.",
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textPrimary,
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = { showGroupDialog = false },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Tutup",
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun CelebrationTopHeader() {
  val solidPink = DiajakTheme.colors.accent
  val softPink = Color(0x4DE61E4D)
  val haloPink = Color(0x26E61E4D)

  Box(
    modifier = Modifier.fillMaxWidth(),
    contentAlignment = Alignment.TopCenter,
  ) {
    // Balanced confetti dots left & right around the center badge
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(92.dp),
    ) {
      // Left confetti
      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset(x = 58.dp, y = 18.dp)
          .size(12.dp)
          .clip(CircleShape)
          .background(solidPink),
      )
      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset(x = 96.dp, y = 52.dp)
          .size(8.dp)
          .clip(CircleShape)
          .background(solidPink),
      )
      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset(x = 24.dp, y = 62.dp)
          .size(14.dp)
          .clip(CircleShape)
          .background(softPink),
      )

      // Right confetti
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .offset(x = (-32).dp, y = 12.dp)
          .size(14.dp)
          .clip(CircleShape)
          .background(softPink),
      )
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .offset(x = (-66).dp, y = 44.dp)
          .size(11.dp)
          .clip(CircleShape)
          .background(Color(0x7AE61E4D)),
      )
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .offset(x = (-10).dp, y = 64.dp)
          .size(8.dp)
          .clip(CircleShape)
          .background(solidPink),
      )
    }

    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // 68dp soft pink halo + 48dp solid accent circle + crisp white checkmark
      Box(
        modifier = Modifier
          .size(68.dp)
          .clip(CircleShape)
          .background(haloPink),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(solidPink),
          contentAlignment = Alignment.Center,
        ) {
          VerifiedCheckIcon(
            tint = Color.White,
            size = 20.dp,
            strokeWidth = 2.8.dp,
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = stringResource(R.string.success_title),
        style = DiajakTheme.typography.pageTitle.copy(
          fontSize = 21.sp,
          lineHeight = 26.sp,
        ),
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = stringResource(R.string.success_subtitle),
        style = DiajakTheme.typography.body,
        color = DiajakTheme.colors.textSecondary,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun TagJejakCard(
  photoRes: Int,
  title: String,
  dateTitle: String,
  timeSubtitle: String,
  participantName: String,
  totalPriceLabel: String,
  location: String,
  bookingCode: String,
) {
  val cardShape = DiajakTheme.radius.largeCardShape
  val cardTopOffset = 12.dp

  // Outer unclipped wrapper so the cord can curve above the top edge of the card
  BoxWithConstraints(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("tag_jejak_card"),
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
      // Top Media Area (200dp height)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(200.dp)
          .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
      ) {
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
            TagInfoCell(
              label = stringResource(R.string.tag_label_date),
              value = dateTitle,
              modifier = Modifier.weight(1f),
            )
            TagInfoCell(
              label = stringResource(R.string.tag_label_time),
              value = timeSubtitle,
              modifier = Modifier.weight(1f),
            )
          }

          // Row 2: Guest & Total
          Row(modifier = Modifier.fillMaxWidth()) {
            TagInfoCell(
              label = stringResource(R.string.tag_label_guest),
              value = participantName,
              modifier = Modifier.weight(1f),
            )
            TagInfoCell(
              label = stringResource(R.string.tag_label_total),
              value = totalPriceLabel,
              modifier = Modifier.weight(1f),
            )
          }

          // Row 3: Location
          TagInfoCell(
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
          TagBarcodeCanvas(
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
private fun TagInfoCell(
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
private fun TagBarcodeCanvas(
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
          size = androidx.compose.ui.geometry.Size(w, size.height),
        )
      }
      x += w
    }
  }
}

@Composable
private fun BookingSuccessBottomBar(
  onOpenGroupClick: () -> Unit,
  onReadyClick: () -> Unit,
) {
  val accentGradient = Brush.horizontalGradient(
    colors = listOf(
      DiajakTheme.colors.progressGradientStart,
      DiajakTheme.colors.progressGradientMid,
      DiajakTheme.colors.progressGradientEnd,
    ),
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .navigationBarsPadding(),
  ) {
    HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(DiajakTheme.sizes.bottomActionBarHeight)
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Left Button: "Buka grup"
        Box(
          modifier = Modifier
            .weight(1f)
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = onOpenGroupClick,
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary)
            .testTag("success_open_group_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.success_open_group_button),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
            maxLines = 1,
          )
        }

        // Right Button: "Siap diajak"
        Box(
          modifier = Modifier
            .weight(1f)
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = onReadyClick,
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(accentGradient)
            .testTag("success_ready_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.success_ready_button),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onAccent,
            maxLines = 1,
          )
        }
      }
    }
  }
}
