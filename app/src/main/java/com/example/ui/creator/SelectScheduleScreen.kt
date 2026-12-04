package com.example.ui.creator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch

@Immutable
data class ScheduleDate(
  val year: Int,
  val month: Int,
  val day: Int,
) : Comparable<ScheduleDate> {
  override fun compareTo(other: ScheduleDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  fun shortDayName(): String {
    val cal = Calendar.getInstance(Locale.ROOT).apply {
      set(year, month - 1, day)
    }
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> "Sen"
      Calendar.TUESDAY -> "Sel"
      Calendar.WEDNESDAY -> "Rab"
      Calendar.THURSDAY -> "Kam"
      Calendar.FRIDAY -> "Jum"
      Calendar.SATURDAY -> "Sab"
      else -> "Min"
    }
  }

  fun shortMonthName(): String = when (month) {
    1 -> "Jan"
    2 -> "Feb"
    3 -> "Mar"
    4 -> "Apr"
    5 -> "Mei"
    6 -> "Jun"
    7 -> "Jul"
    8 -> "Agu"
    9 -> "Sep"
    10 -> "Okt"
    11 -> "Nov"
    else -> "Des"
  }
}

@Immutable
data class ScheduleYearMonth(
  val year: Int,
  val month: Int,
) : Comparable<ScheduleYearMonth> {
  override fun compareTo(other: ScheduleYearMonth): Int {
    if (year != other.year) return year.compareTo(other.year)
    return month.compareTo(other.month)
  }

  fun next(): ScheduleYearMonth = if (month == 12) {
    ScheduleYearMonth(year + 1, 1)
  } else {
    ScheduleYearMonth(year, month + 1)
  }

  fun prev(): ScheduleYearMonth = if (month == 1) {
    ScheduleYearMonth(year - 1, 12)
  } else {
    ScheduleYearMonth(year, month - 1)
  }

  fun displayLabel(): String {
    val monthName = when (month) {
      1 -> "Januari"
      2 -> "Februari"
      3 -> "Maret"
      4 -> "April"
      5 -> "Mei"
      6 -> "Juni"
      7 -> "Juli"
      8 -> "Agustus"
      9 -> "September"
      10 -> "Oktober"
      11 -> "November"
      else -> "Desember"
    }
    return "$monthName $year"
  }

  fun daysInMonth(): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    else -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
  }

  /** Returns 0 for Monday .. 6 for Sunday. */
  fun firstWeekdayIndex(): Int {
    val cal = Calendar.getInstance(Locale.ROOT).apply {
      set(year, month - 1, 1)
    }
    val dow = cal.get(Calendar.DAY_OF_WEEK)
    return (dow + 5) % 7
  }
}

@Immutable
data class ScheduleSelectionResult(
  val dates: Set<ScheduleDate>,
  val startHour: Int,
  val startMinute: Int,
  val endHour: Int,
  val endMinute: Int,
  val summaryLabel: String,
)

private val EarliestScheduleDate = ScheduleDate(year = 2026, month = 12, day = 4)
private val EarliestScheduleMonth = ScheduleYearMonth(year = 2026, month = 12)
private val WeekdayHeaders = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
private val HourOptions = (0..23).toList()
private val MinuteOptions = (0..55 step 5).toList()

@Composable
fun SelectScheduleScreen(
  initialSelectedDates: Set<ScheduleDate> = emptySet(),
  initialStartHour: Int = 13,
  initialStartMinute: Int = 0,
  initialEndHour: Int = 17,
  initialEndMinute: Int = 0,
  onBackClick: () -> Unit,
  onSaveClick: (ScheduleSelectionResult) -> Unit,
  modifier: Modifier = Modifier,
) {
  var displayedMonth by remember {
    val firstSelected = initialSelectedDates.minOrNull()
    val startMonth = if (firstSelected != null) {
      val candidate = ScheduleYearMonth(firstSelected.year, firstSelected.month)
      if (candidate >= EarliestScheduleMonth) candidate else EarliestScheduleMonth
    } else {
      EarliestScheduleMonth
    }
    mutableStateOf(startMonth)
  }

  var selectedDates by remember(initialSelectedDates) {
    mutableStateOf(initialSelectedDates)
  }
  var startHour by remember(initialStartHour) { mutableIntStateOf(initialStartHour.coerceIn(0, 23)) }
  var startMinute by remember(initialStartMinute) {
    mutableIntStateOf(((initialStartMinute / 5) * 5).coerceIn(0, 55))
  }
  var endHour by remember(initialEndHour) { mutableIntStateOf(initialEndHour.coerceIn(0, 23)) }
  var endMinute by remember(initialEndMinute) {
    mutableIntStateOf(((initialEndMinute / 5) * 5).coerceIn(0, 55))
  }

  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val emptyDateMessage = stringResource(R.string.select_schedule_empty_error)

  val canGoPrevMonth = displayedMonth > EarliestScheduleMonth
  val pastDateColor = if (DiajakTheme.colors.isLight) Color(0xFFB8B8B8) else Color(0xFF5A5A5A)

  val calendarRows = remember(displayedMonth) {
    val leadingEmpty = displayedMonth.firstWeekdayIndex()
    val totalDays = displayedMonth.daysInMonth()
    val cells = mutableListOf<Int?>()
    repeat(leadingEmpty) { cells.add(null) }
    for (d in 1..totalDays) {
      cells.add(d)
    }
    while (cells.size % 7 != 0) {
      cells.add(null)
    }
    cells.chunked(7)
  }

  BackHandler(onBack = onBackClick)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
          containerColor = DiajakTheme.colors.darkPrimary,
          contentColor = DiajakTheme.colors.onDarkPrimary,
          shape = DiajakTheme.radius.buttonAndFieldShape,
        ) {
          Text(
            text = data.visuals.message,
            style = DiajakTheme.typography.body.copy(
              color = DiajakTheme.colors.onDarkPrimary,
            ),
          )
        }
      }
    },
    topBar = {
      AppPageHeader(
        title = stringResource(R.string.select_schedule_title),
        centerTitle = false,
        modifier = Modifier.statusBarsPadding(),
        leadingContent = {
          CircleIconButton(
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBackClick,
            modifier = Modifier.testTag("select_schedule_back_button"),
          ) {
            BackChevronIcon(
              tint = DiajakTheme.colors.textPrimary,
              size = 20.dp,
            )
          }
        },
      )
    },
    bottomBar = {
      CreatorPickerSaveBottomBar(
        onSaveClick = {
          if (selectedDates.isEmpty()) {
            coroutineScope.launch {
              snackbarHostState.currentSnackbarData?.dismiss()
              snackbarHostState.showSnackbar(emptyDateMessage)
            }
          } else {
            val sorted = selectedDates.sorted()
            val timeRange = String.format(
              Locale.ROOT,
              "%02d.%02d–%02d.%02d WIB",
              startHour,
              startMinute,
              endHour,
              endMinute,
            )
            val summary = if (sorted.size == 1) {
              val d = sorted.first()
              "${d.shortDayName()}, ${d.day} ${d.shortMonthName()} ${d.year} · $timeRange"
            } else {
              "${sorted.size} tanggal · $timeRange"
            }
            onSaveClick(
              ScheduleSelectionResult(
                dates = selectedDates,
                startHour = startHour,
                startMinute = startMinute,
                endHour = endHour,
                endMinute = endMinute,
                summaryLabel = summary,
              ),
            )
          }
        },
        testTag = "select_schedule_save_button",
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
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(bottom = DiajakTheme.spacing.screenBottom)
          .testTag("select_schedule_content"),
      ) {
        // 1. Month Navigation
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CircleIconButton(
            contentDescription = stringResource(R.string.cd_prev_month),
            onClick = {
              if (canGoPrevMonth) {
                displayedMonth = displayedMonth.prev()
              }
            },
            backgroundColor = DiajakTheme.colors.surfaceSoft,
            modifier = Modifier.testTag("select_schedule_prev_month"),
          ) {
            BackChevronIcon(
              tint = if (canGoPrevMonth) DiajakTheme.colors.textPrimary else pastDateColor,
              size = 18.dp,
            )
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = displayedMonth.displayLabel(),
              style = DiajakTheme.typography.body,
              color = DiajakTheme.colors.textSecondary,
              modifier = Modifier.testTag("select_schedule_month_label"),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = stringResource(R.string.select_schedule_selected_count, selectedDates.size),
              style = DiajakTheme.typography.eventTitle.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
              ),
              color = DiajakTheme.colors.accent,
              modifier = Modifier.testTag("select_schedule_count_label"),
            )
          }

          CircleIconButton(
            contentDescription = stringResource(R.string.cd_next_month),
            onClick = { displayedMonth = displayedMonth.next() },
            backgroundColor = DiajakTheme.colors.surfaceSoft,
            modifier = Modifier.testTag("select_schedule_next_month"),
          ) {
            ForwardChevronIcon(
              tint = DiajakTheme.colors.textPrimary,
              size = 18.dp,
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Weekday Headers
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          WeekdayHeaders.forEach { dayName ->
            Text(
              text = dayName,
              style = DiajakTheme.typography.caption.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp,
              ),
              color = DiajakTheme.colors.textSecondary,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1f),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3. 7-Column Calendar Grid
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          calendarRows.forEach { week ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              week.forEach { dayNumber ->
                if (dayNumber == null) {
                  Spacer(
                    modifier = Modifier
                      .weight(1f)
                      .height(44.dp),
                  )
                } else {
                  val date = ScheduleDate(displayedMonth.year, displayedMonth.month, dayNumber)
                  val isPast = date < EarliestScheduleDate
                  val isSelected = date in selectedDates

                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .height(44.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Box(
                      modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                          if (isSelected) DiajakTheme.colors.accent else Color.Transparent,
                        )
                        .then(
                          if (!isPast) {
                            Modifier.clickable(
                              interactionSource = remember(date) { MutableInteractionSource() },
                              indication = null,
                              role = Role.Checkbox,
                              onClick = {
                                selectedDates = if (isSelected) {
                                  selectedDates - date
                                } else {
                                  selectedDates + date
                                }
                              },
                            )
                          } else {
                            Modifier
                          },
                        )
                        .testTag("schedule_day_${date.year}_${date.month}_${date.day}"),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = dayNumber.toString(),
                        style = DiajakTheme.typography.body.copy(
                          fontWeight = if (isPast) FontWeight.Medium else FontWeight.Bold,
                          textDecoration = if (isPast) TextDecoration.LineThrough else TextDecoration.None,
                        ),
                        color = when {
                          isPast -> pastDateColor
                          isSelected -> DiajakTheme.colors.onAccent
                          else -> DiajakTheme.colors.textPrimary
                        },
                      )
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Start & End Time Drum Pickers
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.select_schedule_start_time),
              style = DiajakTheme.typography.body.copy(
                fontSize = 14.sp,
                lineHeight = 18.sp,
              ),
              color = DiajakTheme.colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            TimeDrumPicker(
              selectedHour = startHour,
              selectedMinute = startMinute,
              onHourSelected = { startHour = it },
              onMinuteSelected = { startMinute = it },
              testTagPrefix = "schedule_start_time",
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.select_schedule_end_time),
              style = DiajakTheme.typography.body.copy(
                fontSize = 14.sp,
                lineHeight = 18.sp,
              ),
              color = DiajakTheme.colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            TimeDrumPicker(
              selectedHour = endHour,
              selectedMinute = endMinute,
              onHourSelected = { endHour = it },
              onMinuteSelected = { endMinute = it },
              testTagPrefix = "schedule_end_time",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TimeDrumPicker(
  selectedHour: Int,
  selectedMinute: Int,
  onHourSelected: (Int) -> Unit,
  onMinuteSelected: (Int) -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  val itemHeight = 44.dp
  val pickerHeight = 132.dp

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(pickerHeight),
  ) {
    // Shared centered capsule highlight
    Box(
      modifier = Modifier
        .align(Alignment.Center)
        .fillMaxWidth()
        .height(itemHeight)
        .clip(RoundedCornerShape(16.dp))
        .background(DiajakTheme.colors.surfaceSoft),
    )

    Row(
      modifier = Modifier.fillMaxSize(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      DrumWheelColumn(
        values = HourOptions,
        selectedValue = selectedHour,
        itemHeight = itemHeight,
        onValueSelected = onHourSelected,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .testTag("${testTagPrefix}_hour"),
      )

      Text(
        text = ":",
        style = DiajakTheme.typography.eventTitle.copy(fontSize = 18.sp),
        color = DiajakTheme.colors.textPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 2.dp),
      )

      DrumWheelColumn(
        values = MinuteOptions,
        selectedValue = selectedMinute,
        itemHeight = itemHeight,
        onValueSelected = onMinuteSelected,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .testTag("${testTagPrefix}_minute"),
      )
    }
  }
}

@Composable
private fun DrumWheelColumn(
  values: List<Int>,
  selectedValue: Int,
  itemHeight: Dp,
  onValueSelected: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val initialIndex = remember(values, selectedValue) {
    values.indexOf(selectedValue).coerceAtLeast(0)
  }
  val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
  val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(listState, values) {
    snapshotFlow {
      val info = listState.layoutInfo
      val visible = info.visibleItemsInfo
      if (visible.isEmpty()) {
        null
      } else {
        val viewportCenter = (info.viewportStartOffset + info.viewportEndOffset) / 2
        val closest = visible.minByOrNull { item ->
          abs((item.offset + item.size / 2) - viewportCenter)
        }
        closest?.index
      }
    }
      .mapNotNull { it }
      .distinctUntilChanged()
      .collect { centeredIndex ->
        val value = values.getOrNull(centeredIndex)
        if (value != null) {
          onValueSelected(value)
        }
      }
  }

  LazyColumn(
    state = listState,
    flingBehavior = snapBehavior,
    contentPadding = PaddingValues(vertical = itemHeight),
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier,
  ) {
    items(
      count = values.size,
      key = { idx -> values[idx] },
    ) { index ->
      val value = values[index]
      val isSelected = value == selectedValue
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(itemHeight)
          .clickable(
            interactionSource = remember(index) { MutableInteractionSource() },
            indication = null,
            onClick = {
              onValueSelected(value)
              coroutineScope.launch {
                listState.animateScrollToItem(index)
              }
            },
          ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = String.format(Locale.ROOT, "%02d", value),
          style = DiajakTheme.typography.eventTitle.copy(
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (isSelected) 17.sp else 16.sp,
          ),
          color = DiajakTheme.colors.textPrimary,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun ForwardChevronIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 18.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val path = Path().apply {
      moveTo(9.2f * s, 5.5f * s)
      lineTo(15.5f * s, 12f * s)
      lineTo(9.2f * s, 18.5f * s)
    }
    drawPath(path = path, color = tint, style = stroke)
  }
}
