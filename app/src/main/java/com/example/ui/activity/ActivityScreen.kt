package com.example.ui.activity

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.FlatModalBottomSheet
import com.example.ui.components.PlusIcon
import com.example.ui.components.TagCardHorizontal
import com.example.ui.components.softClickable
import com.example.ui.detail.RatingStarIcon
import com.example.ui.theme.DiajakTheme

enum class ActivitySegment(val id: String, val labelRes: Int) {
  DIAJAK("diajak", R.string.activity_segment_diajak),
  JEJAK("jejak", R.string.activity_segment_jejak),
  AJAKAN("ajakan", R.string.activity_segment_ajakan),
}

@Immutable
data class ActivityTagItem(
  val id: String,
  val eventId: String,
  val title: String,
  val dateTimeLabel: String,
  val location: String,
  val gradientColors: List<Color>,
  @DrawableRes val photoRes: Int? = null,
  val emoji: String = "",
  val bookingCode: String = "DJK-97DA67",
  val segment: ActivitySegment = ActivitySegment.DIAJAK,
)

object ActivitySampleData {
  val diajakItems: List<ActivityTagItem> = listOf(
    ActivityTagItem(
      id = "tag_esport_sparring",
      eventId = "esport_sparring",
      title = "Community E-Sport Sparring Night & Watch Party",
      dateTimeLabel = "Jumat, 4 Des 2026 · 19.00 WIB",
      location = "GBK Arena, Senayan",
      gradientColors = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
      photoRes = R.drawable.img_esport_night_1796337147560,
      emoji = "\uD83C\uDFAE",
      bookingCode = "DJK-97DA67",
      segment = ActivitySegment.DIAJAK,
    ),
    ActivityTagItem(
      id = "tag_fun_run_5k",
      eventId = "fun_run_5k",
      title = "Fun Run 5K Pagi di Jalan Sudirman",
      dateTimeLabel = "Minggu, 6 Des 2026 · 05.30–08.00 WIB",
      location = "Bundaran HI, Jakarta",
      gradientColors = listOf(Color(0xFF4AA470), Color(0xFF7EC599)),
      photoRes = R.drawable.img_fun_run_1796337149773,
      emoji = "\uD83C\uDFC3",
      bookingCode = "DJK-42FR5K",
      segment = ActivitySegment.DIAJAK,
    ),
    ActivityTagItem(
      id = "tag_futsal_kemang",
      eventId = "futsal_kemang",
      title = "Mabar Futsal Malam Mingguan",
      dateTimeLabel = "Sabtu, 5 Des 2026 · 20.00 WIB",
      location = "Lapangan Kemang Futsal",
      gradientColors = listOf(Color(0xFF2873C5), Color(0xFF69A5E8)),
      photoRes = R.drawable.img_futsal_night_1796338370561,
      emoji = "\u26BD",
      bookingCode = "DJK-88FT12",
      segment = ActivitySegment.DIAJAK,
    ),
    ActivityTagItem(
      id = "tag_yoga_sunrise",
      eventId = "yoga_sunrise",
      title = "Yoga Sunrise di Taman Kota",
      dateTimeLabel = "Minggu, 6 Des 2026 · 06.00–07.30 WIB",
      location = "Taman Suropati, Menteng",
      gradientColors = listOf(Color(0xFFC27947), Color(0xFFE3A87C)),
      photoRes = R.drawable.img_yoga_sunrise_1796337374683,
      emoji = "\uD83E\uDDD8",
      bookingCode = "DJK-55YG09",
      segment = ActivitySegment.DIAJAK,
    ),
  )

  val jejakItems: List<ActivityTagItem> = listOf(
    ActivityTagItem(
      id = "jejak_yoga_sunrise",
      eventId = "yoga_sunrise",
      title = "Yoga Sunrise di Taman Kota",
      dateTimeLabel = "Minggu, 6 Des 2026 · 06.00–07.30 WIB",
      location = "Taman Suropati, Menteng",
      gradientColors = listOf(Color(0xFFC27947), Color(0xFFE3A87C)),
      photoRes = R.drawable.img_yoga_sunrise_1796337374683,
      emoji = "\uD83E\uDDD8",
      bookingCode = "DJK-55YG09",
      segment = ActivitySegment.JEJAK,
    ),
    ActivityTagItem(
      id = "jejak_futsal_kemang",
      eventId = "futsal_kemang",
      title = "Mabar Futsal Malam Mingguan",
      dateTimeLabel = "Sabtu, 5 Des 2026 · 20.00 WIB",
      location = "Lapangan Kemang Futsal",
      gradientColors = listOf(Color(0xFF2873C5), Color(0xFF69A5E8)),
      photoRes = R.drawable.img_futsal_night_1796338370561,
      emoji = "\u26BD",
      bookingCode = "DJK-88FT12",
      segment = ActivitySegment.JEJAK,
    ),
    ActivityTagItem(
      id = "jejak_esport_sparring",
      eventId = "esport_sparring",
      title = "Community E-Sport Sparring Night & Watch Party",
      dateTimeLabel = "Jumat, 4 Des 2026 · 19.00 WIB",
      location = "GBK Arena, Senayan",
      gradientColors = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
      photoRes = R.drawable.img_esport_night_1796337147560,
      emoji = "\uD83C\uDFAE",
      bookingCode = "DJK-97DA67",
      segment = ActivitySegment.JEJAK,
    ),
    ActivityTagItem(
      id = "jejak_fun_run_5k",
      eventId = "fun_run_5k",
      title = "Fun Run 5K Pagi di Jalan Sudirman",
      dateTimeLabel = "Minggu, 6 Des 2026 · 05.30–08.00 WIB",
      location = "Bundaran HI, Jakarta",
      gradientColors = listOf(Color(0xFF4AA470), Color(0xFF7EC599)),
      photoRes = R.drawable.img_fun_run_1796337149773,
      emoji = "\uD83C\uDFC3",
      bookingCode = "DJK-42FR5K",
      segment = ActivitySegment.JEJAK,
    ),
  )

  val ajakanItems: List<ActivityTagItem> = listOf(
    ActivityTagItem(
      id = "tag_gowes_sudirman",
      eventId = "gowes_sudirman",
      title = "Gowes Pagi Sudirman Loop 25K",
      dateTimeLabel = "Rabu, 9 Des 2026 · 06.00 WIB",
      location = "FX Sudirman, Jakarta",
      gradientColors = listOf(Color(0xFF2E7D67), Color(0xFF5EB39A)),
      photoRes = R.drawable.img_cycling_morning_1796338698194,
      emoji = "\uD83D\uDEB4",
      bookingCode = "DJK-61AJ11",
      segment = ActivitySegment.AJAKAN,
    ),
    ActivityTagItem(
      id = "tag_boardgame_scbd",
      eventId = "boardgame_scbd",
      title = "Board Game Night & Social Meetup",
      dateTimeLabel = "Senin, 14 Des 2026 · 19.00 WIB",
      location = "SCBD Park, Jakarta",
      gradientColors = listOf(Color(0xFF4F46E5), Color(0xFF818CF8)),
      photoRes = R.drawable.img_boardgame_cafe_1796338699413,
      emoji = "\uD83C\uDFB2",
      bookingCode = "DJK-73AJ45",
      segment = ActivitySegment.AJAKAN,
    ),
  )
}

@Composable
fun ActivityScreen(
  modifier: Modifier = Modifier,
  selectedSegment: ActivitySegment = ActivitySegment.DIAJAK,
  onSegmentSelected: (ActivitySegment) -> Unit = {},
  extraDiajakItems: List<ActivityTagItem> = emptyList(),
  extraAjakanItems: List<ActivityTagItem> = emptyList(),
  traceReviews: Map<String, TraceReview> = emptyMap(),
  onCreateEventClick: (() -> Unit)? = null,
  onWriteTraceClick: (ActivityTagItem) -> Unit = {},
  onTagClick: (ActivityTagItem) -> Unit = {},
  bottomBar: @Composable () -> Unit = {},
) {
  val customAjakanItems = remember { mutableStateListOf<ActivityTagItem>() }
  var showCreateDialog by remember { mutableStateOf(false) }

  val visibleItems = remember(
    selectedSegment,
    extraDiajakItems,
    extraAjakanItems,
    customAjakanItems.toList(),
  ) {
    when (selectedSegment) {
      ActivitySegment.DIAJAK -> {
        val merged = extraDiajakItems + ActivitySampleData.diajakItems
        merged.distinctBy { it.eventId }
      }
      ActivitySegment.JEJAK -> {
        val merged = extraDiajakItems.map { it.copy(id = "jejak_${it.eventId}", segment = ActivitySegment.JEJAK) } +
          ActivitySampleData.jejakItems
        merged.distinctBy { it.eventId }
      }
      ActivitySegment.AJAKAN -> {
        val merged = extraAjakanItems + customAjakanItems + ActivitySampleData.ajakanItems
        merged.distinctBy { it.eventId }
      }
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      topBar = {
        AppPageHeader(
          title = stringResource(R.string.activity_title),
          modifier = Modifier.statusBarsPadding(),
          bottomPadding = 12.dp,
          trailingContent = {
            CircleIconButton(
              contentDescription = stringResource(R.string.cd_create_activity),
              onClick = {
                if (onCreateEventClick != null) {
                  onCreateEventClick()
                } else {
                  showCreateDialog = true
                }
              },
              modifier = Modifier.testTag("activity_create_button"),
            ) {
              PlusIcon(
                tint = DiajakTheme.colors.textPrimary,
                size = DiajakTheme.sizes.searchAndChipIconSize,
              )
            }
          },
        )
      },
      bottomBar = bottomBar,
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(DiajakTheme.colors.background)
          .padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        LazyColumn(
          modifier = Modifier
            .widthIn(max = DiajakTheme.sizes.maxContentWidth)
            .fillMaxSize()
            .testTag("activity_tag_list"),
          contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
        ) {
          item(key = "activity_segment_row") {
            ActivitySegmentFilterRow(
              selectedSegment = selectedSegment,
              onSelectSegment = onSegmentSelected,
              modifier = Modifier
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
                .padding(top = DiajakTheme.spacing.xxs, bottom = DiajakTheme.spacing.lg),
            )
          }

          if (selectedSegment == ActivitySegment.JEJAK) {
            itemsIndexed(
              items = visibleItems,
              key = { _, item -> item.id },
            ) { index, item ->
              TraceTimelineRow(
                item = item,
                traceReview = traceReviews[item.eventId],
                isFirst = index == 0,
                isLast = index == visibleItems.lastIndex,
                onWriteTraceClick = { onWriteTraceClick(item) },
                onCardClick = { onTagClick(item) },
              )
            }
          } else {
            items(
              items = visibleItems,
              key = { it.id },
            ) { item ->
              TagCardHorizontal(
                title = item.title,
                dateTimeLabel = item.dateTimeLabel,
                location = item.location,
                gradientColors = item.gradientColors,
                photoRes = item.photoRes,
                emoji = item.emoji,
                onTagClick = { onTagClick(item) },
                modifier = Modifier
                  .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
                  .padding(bottom = DiajakTheme.spacing.md)
                  .testTag("activity_tag_card_${item.id}"),
              )
            }
          }
        }
      }
    }

    CreateAjakanSheet(
      visible = showCreateDialog,
      onDismiss = { showCreateDialog = false },
      onCreate = { title, dateTime, location ->
        val nextItem = ActivityTagItem(
          id = "custom_ajakan_${customAjakanItems.size + 1}",
          eventId = "gowes_sudirman",
          title = title,
          dateTimeLabel = dateTime,
          location = location,
          gradientColors = listOf(Color(0xFF3E444F), Color(0xFF5D6675)),
          photoRes = R.drawable.img_coffee_design_1796337149330,
          bookingCode = "DJK-NEW${10 + customAjakanItems.size}",
          segment = ActivitySegment.AJAKAN,
        )
        customAjakanItems.add(0, nextItem)
        onSegmentSelected(ActivitySegment.AJAKAN)
        showCreateDialog = false
      },
    )
  }
}

@Composable
private fun ActivitySegmentFilterRow(
  selectedSegment: ActivitySegment,
  onSelectSegment: (ActivitySegment) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenChips),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    ActivitySegment.entries.forEach { segment ->
      val isSelected = segment == selectedSegment

      Box(
        modifier = Modifier
          .height(DiajakTheme.sizes.chipHeight)
          .softClickable(
            role = Role.Tab,
            onClick = { onSelectSegment(segment) },
          )
          .clip(CircleShape)
          .background(
            if (isSelected) DiajakTheme.colors.darkPrimary else DiajakTheme.colors.background
          )
          .then(
            if (isSelected) {
              Modifier
            } else {
              Modifier.border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape)
            }
          )
          .semantics { this.selected = isSelected }
          .padding(horizontal = 18.dp)
          .testTag("activity_segment_${segment.id}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(segment.labelRes),
          style = DiajakTheme.typography.chipLabel,
          color = if (isSelected) DiajakTheme.colors.onDarkPrimary else DiajakTheme.colors.textPrimary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun CreateAjakanSheet(
  visible: Boolean,
  onDismiss: () -> Unit,
  onCreate: (title: String, dateTime: String, location: String) -> Unit,
) {
  var title by remember(visible) { mutableStateOf("") }
  var dateTime by remember(visible) { mutableStateOf("Sabtu, 19 Des 2026 · 07.00 WIB") }
  var location by remember(visible) { mutableStateOf("Taman Kota, Jakarta") }

  FlatModalBottomSheet(
    visible = visible,
    title = stringResource(R.string.activity_create_dialog_title),
    onDismiss = onDismiss,
    sheetTestTag = "activity_create_sheet",
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(top = DiajakTheme.spacing.md),
      verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
    ) {
      DialogFlatInputField(
        label = stringResource(R.string.activity_create_title_label),
        value = title,
        onValueChange = { title = it },
      )
      DialogFlatInputField(
        label = stringResource(R.string.activity_create_datetime_label),
        value = dateTime,
        onValueChange = { dateTime = it },
      )
      DialogFlatInputField(
        label = stringResource(R.string.activity_create_location_label),
        value = location,
        onValueChange = { location = it },
      )
      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xs))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = onDismiss,
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.surfaceSoft),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.activity_create_cancel),
            style = DiajakTheme.typography.changeButtonLabel,
            color = DiajakTheme.colors.textPrimary,
          )
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = {
                val cleanTitle = title.trim().ifEmpty { "Kumpul Santai Komunitas" }
                val cleanDate = dateTime.trim().ifEmpty { "Sabtu, 19 Des 2026 · 07.00 WIB" }
                val cleanLocation = location.trim().ifEmpty { "Jakarta Selatan" }
                onCreate(cleanTitle, cleanDate, cleanLocation)
              },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.activity_create_save),
            style = DiajakTheme.typography.changeButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun DialogFlatInputField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
) {
  val shape = RoundedCornerShape(DiajakTheme.radius.buttonAndField)
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = DiajakTheme.typography.caption,
      color = DiajakTheme.colors.textPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(shape)
        .background(DiajakTheme.colors.background)
        .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = shape)
        .padding(horizontal = 16.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = DiajakTheme.typography.body,
        cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun TraceTimelineRow(
  item: ActivityTagItem,
  traceReview: TraceReview?,
  isFirst: Boolean,
  isLast: Boolean,
  onWriteTraceClick: () -> Unit,
  onCardClick: () -> Unit,
) {
  val lineColor = DiajakTheme.colors.border
  val dotColor = DiajakTheme.colors.accent
  val bottomGap = if (isLast) 0.dp else DiajakTheme.spacing.md

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(IntrinsicSize.Min)
      .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
  ) {
    // Left continuous hairline timeline rail (4dp left inset) + 8dp accent dot centered on card
    val railWidth = DiajakTheme.sizes.hairline
    Box(
      modifier = Modifier
        .width(20.dp)
        .fillMaxHeight(),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val lineX = 4.dp.toPx()
        val gapPx = bottomGap.toPx()
        val cardHeightPx = (size.height - gapPx).coerceAtLeast(0f)
        val lineStartY = if (isFirst) 0f else 0f
        val lineEndY = if (isLast) cardHeightPx else size.height

        drawLine(
          color = lineColor,
          start = Offset(lineX, lineStartY),
          end = Offset(lineX, lineEndY),
          strokeWidth = railWidth.toPx(),
        )
        drawCircle(
          color = dotColor,
          radius = 4.dp.toPx(),
          center = Offset(lineX, cardHeightPx / 2f),
        )
      }
    }

    TraceTimelineCard(
      item = item,
      traceReview = traceReview,
      onWriteTraceClick = onWriteTraceClick,
      onCardClick = onCardClick,
      modifier = Modifier
        .weight(1f)
        .padding(bottom = bottomGap),
    )
  }
}

@Composable
private fun TraceTimelineCard(
  item: ActivityTagItem,
  traceReview: TraceReview?,
  onWriteTraceClick: () -> Unit,
  onCardClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val cardShape = DiajakTheme.radius.largeCardShape
  val summaryText = remember(item.dateTimeLabel, item.location) {
    item.toJejakSummary()
  }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .softClickable(
        scaleDown = 0.985f,
        role = Role.Button,
        onClick = onCardClick,
      )
      .clip(cardShape)
      .background(DiajakTheme.colors.background)
      .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, cardShape)
      .padding(DiajakTheme.spacing.md)
      .testTag("jejak_card_${item.eventId}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left 104x104 square thumbnail (no tag hole)
      Box(
        modifier = Modifier
          .size(104.dp)
          .clip(DiajakTheme.radius.homeCardMediaShape)
          .background(Brush.linearGradient(colors = item.gradientColors)),
        contentAlignment = Alignment.Center,
      ) {
        if (item.photoRes != null) {
          Image(
            painter = painterResource(id = item.photoRes),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else if (item.emoji.isNotEmpty()) {
          Text(
            text = item.emoji,
            fontSize = 40.sp,
          )
        }
      }

      // Right Info & Action / Review State
      Column(
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = item.title,
          style = DiajakTheme.typography.eventTitle.copy(
            fontSize = 16.sp,
            lineHeight = 20.sp,
          ),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

        Text(
          text = summaryText,
          style = DiajakTheme.typography.caption,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.sm))

        if (traceReview == null) {
          Box(
            modifier = Modifier
              .height(40.dp)
              .softClickable(
                role = Role.Button,
                onClick = onWriteTraceClick,
              )
              .clip(DiajakTheme.radius.buttonAndFieldShape)
              .background(DiajakTheme.colors.surfaceSoft)
              .padding(horizontal = 20.dp)
              .testTag("jejak_write_button_${item.eventId}"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.jejak_write_button),
              style = DiajakTheme.typography.changeButtonLabel,
              color = DiajakTheme.colors.textPrimary,
              maxLines = 1,
            )
          }
        } else {
          Column(
            modifier = Modifier.testTag("jejak_written_review_${item.eventId}"),
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.xxs),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              repeat(traceReview.rating.coerceIn(1, 5)) {
                RatingStarIcon(
                  tint = DiajakTheme.colors.textPrimary,
                  size = 18.dp,
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = "\"${traceReview.comment}\"",
              style = DiajakTheme.typography.body,
              color = DiajakTheme.colors.textPrimary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

private fun ActivityTagItem.toJejakSummary(): String {
  val dayPart = dateTimeLabel.substringBefore(",").trim()
  val timeRaw = dateTimeLabel
    .substringAfter("·", "")
    .trim()
    .substringBefore("–")
    .substringBefore(" WIB")
    .trim()
  return if (timeRaw.isNotEmpty()) {
    "$dayPart, $timeRaw · $location"
  } else {
    "$dateTimeLabel · $location"
  }
}
