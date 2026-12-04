package com.example.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CategoryChip
import com.example.ui.components.CategoryDumbbellIcon
import com.example.ui.components.CategoryStopwatchIcon
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.theme.DiajakTheme
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheetContent(
  initialFilter: MapFilterState,
  allEvents: List<MapEventItem>,
  searchQuery: String,
  chipCategory: MapCategory,
  onDismiss: () -> Unit,
  onApply: (MapFilterState) -> Unit,
  modifier: Modifier = Modifier,
) {
  var draftFilter by remember(initialFilter) { mutableStateOf(initialFilter) }

  val matchingCount = remember(draftFilter, allEvents, searchQuery, chipCategory) {
    MapSampleData.filterEvents(
      events = allEvents,
      query = searchQuery,
      chipCategory = chipCategory,
      filterState = draftFilter,
    ).size
  }

  val filterCategories = remember {
    listOf(
      MapCategory.FITNESS,
      MapCategory.RUNNING,
      MapCategory.SPORTS,
      MapCategory.ESPORT,
      MapCategory.HIKING,
      MapCategory.CREATIVE,
    )
  }

  Column(
    modifier = modifier
      .widthIn(max = DiajakTheme.sizes.maxContentWidth)
      .fillMaxWidth()
      .fillMaxHeight(0.86f)
      .clip(DiajakTheme.radius.bottomSheetShape)
      .background(DiajakTheme.colors.background)
      .pointerInput(Unit) { detectTapGestures { /* consume touches on sheet surface */ } }
      .testTag("filter_bottom_sheet"),
  ) {
    // Sheet Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          horizontal = DiajakTheme.spacing.screenHorizontal,
          vertical = DiajakTheme.spacing.md,
        ),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.filter_title),
        style = DiajakTheme.typography.sectionTitle.copy(fontSize = 18.sp, lineHeight = 24.sp),
      )
      CircleIconButton(
        contentDescription = stringResource(R.string.cd_close_filter),
        onClick = onDismiss,
        modifier = Modifier.testTag("filter_close_button"),
      ) {
        CloseXIcon(
          tint = DiajakTheme.colors.textPrimary,
          size = 18.dp,
        )
      }
    }

    // Scrollable Filter Body
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
    ) {
      // Section 1: Kategori
      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xs))
      Text(
        text = stringResource(R.string.filter_category_title),
        style = DiajakTheme.typography.sectionTitle,
      )
      Spacer(modifier = Modifier.height(14.dp))
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenChips),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        filterCategories.forEach { category ->
          val isSelected = category in draftFilter.selectedCategories
          CategoryChip(
            label = category.label,
            selected = isSelected,
            onClick = {
              val next = if (isSelected) {
                draftFilter.selectedCategories - category
              } else {
                draftFilter.selectedCategories + category
              }
              draftFilter = draftFilter.copy(selectedCategories = next)
            },
            inactiveIconTint = DiajakTheme.colors.textPrimary,
            modifier = Modifier.testTag("filter_chip_${category.id}"),
            icon = { tint ->
              val iconSize = DiajakTheme.sizes.searchAndChipIconSize
              when (category) {
                MapCategory.FITNESS -> CategoryDumbbellIcon(tint = tint, size = iconSize)
                MapCategory.RUNNING -> CategoryStopwatchIcon(tint = tint, size = iconSize)
                MapCategory.SPORTS -> CategorySportsPentagonIcon(tint = tint, size = iconSize)
                MapCategory.ESPORT -> CategoryEsportIcon(tint = tint, size = iconSize)
                MapCategory.HIKING -> CategoryHikingIcon(tint = tint, size = iconSize)
                MapCategory.CREATIVE -> CategoryCreativeIcon(tint = tint, size = iconSize)
                MapCategory.ALL -> Unit
              }
            },
          )
        }
      }

      Spacer(modifier = Modifier.height(22.dp))
      HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)

      // Section 2: Harga per orang
      Spacer(modifier = Modifier.height(22.dp))
      Text(
        text = stringResource(R.string.filter_price_title),
        style = DiajakTheme.typography.sectionTitle,
      )
      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
      Text(
        text = stringResource(R.string.filter_price_subtitle),
        style = DiajakTheme.typography.body,
        color = DiajakTheme.colors.textSecondary,
      )

      Spacer(modifier = Modifier.height(DiajakTheme.spacing.md))

      PriceHistogramBars(
        events = allEvents,
        minPrice = draftFilter.minPrice,
        maxPrice = draftFilter.maxPrice,
        maxLimit = MapFilterState.MAX_PRICE_LIMIT,
        accentColor = DiajakTheme.colors.accent,
        inactiveColor = DiajakTheme.colors.border,
        modifier = Modifier
          .fillMaxWidth()
          .height(64.dp),
      )

      DiajakDualRangeSlider(
        startFraction = draftFilter.minPrice / MapFilterState.MAX_PRICE_LIMIT.toFloat(),
        endFraction = draftFilter.maxPrice / MapFilterState.MAX_PRICE_LIMIT.toFloat(),
        minGapFraction = 0.05f,
        onValuesChange = { startF, endF ->
          val step = 5_000
          val newMin = ((startF * MapFilterState.MAX_PRICE_LIMIT) / step).roundToInt() * step
          val newMax = ((endF * MapFilterState.MAX_PRICE_LIMIT) / step).roundToInt() * step
          draftFilter = draftFilter.copy(
            minPrice = newMin.coerceIn(0, MapFilterState.MAX_PRICE_LIMIT - step),
            maxPrice = newMax.coerceIn((newMin + step), MapFilterState.MAX_PRICE_LIMIT),
          )
        },
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(DiajakTheme.spacing.sm))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
      ) {
        RangeValueBox(
          label = stringResource(R.string.filter_minimum),
          value = formatRupiah(draftFilter.minPrice),
          modifier = Modifier.weight(1f),
        )
        RangeValueBox(
          label = stringResource(R.string.filter_maximum),
          value = if (draftFilter.maxPrice >= MapFilterState.MAX_PRICE_LIMIT) {
            "Rp 100.000+"
          } else {
            formatRupiah(draftFilter.maxPrice)
          },
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(22.dp))
      HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)

      // Section 3: Jarak
      Spacer(modifier = Modifier.height(22.dp))
      Text(
        text = stringResource(R.string.filter_distance_title),
        style = DiajakTheme.typography.sectionTitle,
      )
      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
      Text(
        text = stringResource(R.string.filter_distance_subtitle),
        style = DiajakTheme.typography.body,
        color = DiajakTheme.colors.textSecondary,
      )

      // Mandatory 16dp vertical gap so slider thumb never collides with subtitle text
      Spacer(modifier = Modifier.height(DiajakTheme.spacing.md))

      DiajakDualRangeSlider(
        startFraction = draftFilter.minDistanceKm / MapFilterState.MAX_DISTANCE_LIMIT.toFloat(),
        endFraction = draftFilter.maxDistanceKm / MapFilterState.MAX_DISTANCE_LIMIT.toFloat(),
        minGapFraction = 0.2f,
        onValuesChange = { startF, endF ->
          val newMin = (startF * MapFilterState.MAX_DISTANCE_LIMIT).roundToInt()
            .coerceIn(0, MapFilterState.MAX_DISTANCE_LIMIT - 1)
          val newMax = (endF * MapFilterState.MAX_DISTANCE_LIMIT).roundToInt()
            .coerceIn(newMin + 1, MapFilterState.MAX_DISTANCE_LIMIT)
          draftFilter = draftFilter.copy(
            minDistanceKm = newMin,
            maxDistanceKm = newMax,
          )
        },
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(DiajakTheme.spacing.sm))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
      ) {
        RangeValueBox(
          label = stringResource(R.string.filter_minimum),
          value = "${draftFilter.minDistanceKm} km",
          modifier = Modifier.weight(1f),
        )
        RangeValueBox(
          label = stringResource(R.string.filter_maximum),
          value = if (draftFilter.maxDistanceKm >= MapFilterState.MAX_DISTANCE_LIMIT) {
            "5 km+"
          } else {
            "${draftFilter.maxDistanceKm} km"
          },
          modifier = Modifier.weight(1f),
        )
      }

      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xl))
    }

    // Sticky Bottom Action Bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(DiajakTheme.colors.background)
        .navigationBarsPadding(),
    ) {
      HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(DiajakTheme.sizes.bottomActionBarHeight)
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .softClickable(
              role = Role.Button,
              onClick = { draftFilter = MapFilterState() },
            )
            .clip(DiajakTheme.radius.badgeAndTileShape)
            .padding(horizontal = 4.dp)
            .testTag("filter_clear_all"),
          contentAlignment = Alignment.CenterStart,
        ) {
          Text(
            text = stringResource(R.string.filter_clear_all),
            style = DiajakTheme.typography.changeButtonLabel,
            color = DiajakTheme.colors.textPrimary,
            textDecoration = TextDecoration.Underline,
          )
        }

        Box(
          modifier = Modifier
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = { onApply(draftFilter) },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.accent)
            .padding(horizontal = DiajakTheme.spacing.xl)
            .testTag("filter_apply_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.filter_show_results, matchingCount),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onAccent,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun PriceHistogramBars(
  events: List<MapEventItem>,
  minPrice: Int,
  maxPrice: Int,
  maxLimit: Int,
  accentColor: Color,
  inactiveColor: Color,
  modifier: Modifier = Modifier,
) {
  val bucketCount = 10
  val bucketHeights = remember(events, maxLimit) {
    val counts = IntArray(bucketCount)
    events.forEach { event ->
      val idx = ((event.priceAmount.toFloat() / maxLimit) * (bucketCount - 1))
        .roundToInt()
        .coerceIn(0, bucketCount - 1)
      counts[idx]++
    }
    val maxCount = counts.maxOrNull()?.coerceAtLeast(1) ?: 1
    counts.map { count ->
      if (count == 0) 0.03f else 0.35f + 0.55f * (count.toFloat() / maxCount)
    }
  }

  Canvas(modifier = modifier) {
    val count = bucketHeights.size
    val gap = 3.dp.toPx()
    val barWidth = (size.width - gap * (count - 1)) / count
    val corner = 2.dp.toPx()

    bucketHeights.forEachIndexed { index, ratio ->
      val bucketStart = (index / count.toFloat()) * maxLimit
      val bucketEnd = ((index + 1) / count.toFloat()) * maxLimit
      val inRange = bucketEnd >= minPrice && bucketStart <= maxPrice
      val barColor = if (inRange) accentColor else inactiveColor
      val barHeight = (size.height * ratio).coerceAtLeast(2.dp.toPx())
      val left = index * (barWidth + gap)
      val top = size.height - barHeight

      drawRoundRect(
        color = barColor,
        topLeft = Offset(left, top),
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(corner, corner),
      )
    }
  }
}

@Composable
private fun DiajakDualRangeSlider(
  startFraction: Float,
  endFraction: Float,
  minGapFraction: Float,
  onValuesChange: (start: Float, end: Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val thumbSize = 30.dp
  val density = LocalDensity.current
  val thumbPx = with(density) { thumbSize.toPx() }
  val currentStart by rememberUpdatedState(startFraction.coerceIn(0f, 1f))
  val currentEnd by rememberUpdatedState(endFraction.coerceIn(0f, 1f))
  val currentOnChange by rememberUpdatedState(onValuesChange)
  var activeThumb by remember { mutableStateOf<Int?>(null) }

  BoxWithConstraints(
    modifier = modifier
      .height(44.dp)
      .pointerInput(thumbPx, minGapFraction) {
        detectHorizontalDragGestures(
          onDragStart = { offset ->
            val usableWidth = (size.width - thumbPx).coerceAtLeast(1f)
            val startCenter = thumbPx / 2f + currentStart * usableWidth
            val endCenter = thumbPx / 2f + currentEnd * usableWidth
            activeThumb =
              if (abs(offset.x - startCenter) <= abs(offset.x - endCenter)) 0 else 1
          },
          onDragEnd = { activeThumb = null },
          onDragCancel = { activeThumb = null },
          onHorizontalDrag = { change, _ ->
            change.consume()
            val usableWidth = (size.width - thumbPx).coerceAtLeast(1f)
            val fraction = ((change.position.x - thumbPx / 2f) / usableWidth).coerceIn(0f, 1f)
            when (activeThumb) {
              0 -> {
                val clamped = fraction.coerceAtMost((currentEnd - minGapFraction).coerceAtLeast(0f))
                currentOnChange(clamped, currentEnd)
              }
              1 -> {
                val clamped = fraction.coerceAtLeast((currentStart + minGapFraction).coerceAtMost(1f))
                currentOnChange(currentStart, clamped)
              }
            }
          },
        )
      },
    contentAlignment = Alignment.CenterStart,
  ) {
    val usableWidthPx = (constraints.maxWidth - thumbPx).coerceAtLeast(1f)
    val startOffsetPx = currentStart * usableWidthPx
    val endOffsetPx = currentEnd * usableWidthPx
    val activeColor = DiajakTheme.colors.accent
    val inactiveColor = DiajakTheme.colors.border

    // Track
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(4.dp),
    ) {
      val trackHeight = 3.dp.toPx()
      val centerY = size.height / 2f
      val startX = thumbPx / 2f + startOffsetPx
      val endX = thumbPx / 2f + endOffsetPx

      drawLine(
        color = inactiveColor,
        start = Offset(thumbPx / 2f, centerY),
        end = Offset(size.width - thumbPx / 2f, centerY),
        strokeWidth = trackHeight,
      )
      drawLine(
        color = activeColor,
        start = Offset(startX, centerY),
        end = Offset(endX, centerY),
        strokeWidth = trackHeight,
      )
    }

    // Start Thumb
    Box(
      modifier = Modifier
        .offset { IntOffset(startOffsetPx.roundToInt(), 0) }
        .size(thumbSize)
        .shadow(
          elevation = 4.dp,
          shape = CircleShape,
          ambientColor = Color(0x18000000),
          spotColor = Color(0x1F000000),
        )
        .clip(CircleShape)
        .background(Color.White)
        .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape),
    )

    // End Thumb
    Box(
      modifier = Modifier
        .offset { IntOffset(endOffsetPx.roundToInt(), 0) }
        .size(thumbSize)
        .shadow(
          elevation = 4.dp,
          shape = CircleShape,
          ambientColor = Color(0x18000000),
          spotColor = Color(0x1F000000),
        )
        .clip(CircleShape)
        .background(Color.White)
        .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape),
    )
  }
}

@Composable
private fun RangeValueBox(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(DiajakTheme.radius.largeCardShape)
      .border(
        width = DiajakTheme.sizes.hairline,
        color = DiajakTheme.colors.border,
        shape = DiajakTheme.radius.largeCardShape,
      )
      .padding(horizontal = 16.dp, vertical = 14.dp),
  ) {
    Text(
      text = label,
      style = DiajakTheme.typography.caption,
      maxLines = 1,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = DiajakTheme.typography.tagValue,
      maxLines = 1,
    )
  }
}

private fun formatRupiah(amount: Int): String {
  val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
  return "Rp ${formatter.format(amount)}"
}
