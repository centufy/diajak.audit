package com.example.ui.map

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.components.CategoryChip
import com.example.ui.components.CategoryDumbbellIcon
import com.example.ui.components.CategoryGridIcon
import com.example.ui.components.CategoryStopwatchIcon
import com.example.ui.components.CircleIconButton
import com.example.ui.components.HeartIcon
import com.example.ui.components.LocationPinOutlineIcon
import com.example.ui.components.softClickable
import com.example.ui.theme.DiajakTheme
import kotlin.math.roundToInt

@Composable
fun MapScreen(
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
  initialQuery: String = "",
  favoriteIds: Set<String> = emptySet(),
  onToggleFavorite: (String) -> Unit = {},
  onEventClick: (MapEventItem) -> Unit = {},
) {
  var draftQuery by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
  var submittedQuery by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
  var selectedChipId by rememberSaveable { mutableStateOf(MapCategory.ALL.id) }
  var appliedFilter by remember { mutableStateOf(MapFilterState()) }
  var showFilterSheet by rememberSaveable { mutableStateOf(false) }
  var selectedEventId by rememberSaveable { mutableStateOf("yoga_sunrise") }
  var isSearchFocused by remember { mutableStateOf(false) }
  var searchBarBounds by remember { mutableStateOf(Rect.Zero) }
  var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  val selectedChipCategory = remember(selectedChipId) {
    MapCategory.entries.firstOrNull { it.id == selectedChipId } ?: MapCategory.ALL
  }

  val filteredEvents = remember(submittedQuery, selectedChipCategory, appliedFilter, favoriteIds) {
    MapSampleData.filterEvents(
      events = MapSampleData.events,
      query = submittedQuery,
      chipCategory = selectedChipCategory,
      filterState = appliedFilter,
    ).map { it.copy(isFavorite = it.id in favoriteIds) }
  }

  LaunchedEffect(filteredEvents) {
    if (filteredEvents.isNotEmpty() && filteredEvents.none { it.id == selectedEventId }) {
      selectedEventId = filteredEvents.first().id
    }
  }

  val selectedEvent = remember(filteredEvents, selectedEventId) {
    filteredEvents.firstOrNull { it.id == selectedEventId } ?: filteredEvents.firstOrNull()
  }

  BackHandler {
    if (showFilterSheet) {
      showFilterSheet = false
    } else {
      focusManager.clearFocus()
      keyboardController?.hide()
      onBackClick()
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFFECECE8))
      .onGloballyPositioned { rootCoords = it }
      .pointerInput(Unit) {
        awaitEachGesture {
          val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
          val coords = rootCoords
          if (isSearchFocused && coords != null && coords.isAttached) {
            val windowPos = coords.localToWindow(down.position)
            if (!searchBarBounds.contains(windowPos)) {
              focusManager.clearFocus()
              keyboardController?.hide()
            }
          }
        }
      },
  ) {
    // 1. Minimalist Map Canvas Background
    MinimalistMapCanvas(
      modifier = Modifier.fillMaxSize(),
    )

    // 2. Price Pins positioned inside safe map viewport (between header & bottom card)
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(top = 128.dp, bottom = 176.dp),
    ) {
      val containerWidthPx = constraints.maxWidth.toFloat()
      val containerHeightPx = constraints.maxHeight.toFloat()

      filteredEvents.forEach { event ->
        val isSelected = event.id == selectedEvent?.id
        MapPricePin(
          label = event.pinPriceLabel,
          selected = isSelected,
          onClick = { selectedEventId = event.id },
          xFraction = event.mapXFraction,
          yFraction = event.mapYFraction,
          containerWidthPx = containerWidthPx,
          containerHeightPx = containerHeightPx,
          modifier = Modifier
            .zIndex(if (isSelected) 2f else 1f)
            .testTag("map_pin_${event.id}"),
        )
      }
    }

    // 3. Floating Header (Search Bar + Category Chips)
    Column(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .widthIn(max = DiajakTheme.sizes.maxContentWidth)
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(top = 12.dp),
    ) {
      FloatingMapSearchBar(
        query = draftQuery,
        onQueryChange = { draftQuery = it },
        onSearchSubmit = {
          submittedQuery = draftQuery
          focusManager.clearFocus()
          keyboardController?.hide()
        },
        onClearSearch = {
          draftQuery = ""
          submittedQuery = ""
          focusManager.clearFocus()
          keyboardController?.hide()
        },
        onBackClick = {
          focusManager.clearFocus()
          keyboardController?.hide()
          onBackClick()
        },
        onFilterClick = {
          focusManager.clearFocus()
          keyboardController?.hide()
          showFilterSheet = true
        },
        onFocusChanged = { isSearchFocused = it },
        onBoundsChanged = { searchBarBounds = it },
        modifier = Modifier.padding(horizontal = DiajakTheme.spacing.screenHorizontal),
      )

      Spacer(modifier = Modifier.height(DiajakTheme.spacing.sm))

      MapCategoryChipsRow(
        selectedCategory = selectedChipCategory,
        onSelectCategory = { selectedChipId = it.id },
      )
    }

    // 4. Floating Preview Card at Bottom
    if (selectedEvent != null) {
      FloatingEventPreviewCard(
        event = selectedEvent,
        onToggleFavorite = { onToggleFavorite(selectedEvent.id) },
        onClick = { onEventClick(selectedEvent) },
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(
            start = DiajakTheme.spacing.screenHorizontal,
            end = DiajakTheme.spacing.screenHorizontal,
            bottom = DiajakTheme.spacing.lg,
          ),
      )
    } else {
      MapEmptyResultsBanner(
        onResetFilters = {
          draftQuery = ""
          submittedQuery = ""
          selectedChipId = MapCategory.ALL.id
          appliedFilter = MapFilterState()
        },
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(
            start = DiajakTheme.spacing.screenHorizontal,
            end = DiajakTheme.spacing.screenHorizontal,
            bottom = DiajakTheme.spacing.lg,
          ),
      )
    }

    // 5. Filter Bottom Sheet Overlay
    AnimatedVisibility(
      visible = showFilterSheet,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(DiajakTheme.colors.scrim)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = { showFilterSheet = false },
            ),
        )
      }
    }

    AnimatedVisibility(
      visible = showFilterSheet,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      FilterBottomSheetContent(
        initialFilter = appliedFilter,
        allEvents = MapSampleData.events,
        searchQuery = submittedQuery,
        chipCategory = selectedChipCategory,
        onDismiss = { showFilterSheet = false },
        onApply = { newFilter ->
          appliedFilter = newFilter
          showFilterSheet = false
        },
      )
    }
  }
}

@Composable
private fun MinimalistMapCanvas(
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier) {
    val mapWidth = maxWidth
    val mapHeight = maxHeight

    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Base soft gray
      drawRect(color = Color(0xFFECECE8))

      // Light green park blocks
      val parkGreen = Color(0xFFCFE6CD)
      // Top-right large park block
      drawRoundRect(
        color = parkGreen,
        topLeft = Offset(w * 0.58f, h * 0.21f),
        size = Size(w * 0.48f, h * 0.19f),
        cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx()),
      )
      // Mid-left park block
      drawRoundRect(
        color = parkGreen,
        topLeft = Offset(w * 0.10f, h * 0.32f),
        size = Size(w * 0.24f, h * 0.11f),
        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
      )
      // Bottom-left park block
      drawRoundRect(
        color = parkGreen,
        topLeft = Offset(-w * 0.04f, h * 0.71f),
        size = Size(w * 0.42f, h * 0.22f),
        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
      )

      // Subtle secondary minor streets
      val minorRoad = Color(0xFFF6F6F3)
      val minorStroke = 7.dp.toPx()
      drawLine(minorRoad, Offset(w * 0.17f, h * 0.48f), Offset(w * 0.19f, h * 0.70f), strokeWidth = minorStroke, cap = StrokeCap.Round)
      drawLine(minorRoad, Offset(w * 0.62f, h * 0.49f), Offset(w * 0.98f, h * 0.64f), strokeWidth = minorStroke, cap = StrokeCap.Round)
      drawLine(minorRoad, Offset(w * 0.37f, h * 0.90f), Offset(w * 0.37f, h), strokeWidth = minorStroke, cap = StrokeCap.Round)

      // Major white roads
      val roadColor = Color.White
      val majorStroke = 18.dp.toPx()
      val mediumStroke = 13.dp.toPx()

      // Main north-south avenue
      drawLine(roadColor, Offset(w * 0.48f, 0f), Offset(w * 0.38f, h), strokeWidth = majorStroke)
      // Right north-south avenue
      drawLine(roadColor, Offset(w * 0.78f, 0f), Offset(w * 0.85f, h), strokeWidth = majorStroke)
      // Left diagonal street
      drawLine(roadColor, Offset(w * 0.22f, h * 0.60f), Offset(w * 0.12f, h), strokeWidth = mediumStroke)
      // Top cross street
      drawLine(roadColor, Offset(0f, h * 0.24f), Offset(w, h * 0.31f), strokeWidth = majorStroke)
      // Mid cross street
      drawLine(roadColor, Offset(0f, h * 0.43f), Offset(w, h * 0.56f), strokeWidth = majorStroke)
      // Lower cross street
      drawLine(roadColor, Offset(0f, h * 0.65f), Offset(w, h * 0.69f), strokeWidth = majorStroke)
      // Bottom cross street
      drawLine(roadColor, Offset(0f, h * 0.80f), Offset(w, h * 0.77f), strokeWidth = mediumStroke)

      // User location dot with transparent blue halo
      val userCenter = Offset(w * 0.50f, h * 0.61f)
      drawCircle(
        color = Color(0x402563EB),
        radius = 22.dp.toPx(),
        center = userCenter,
      )
      drawCircle(
        color = Color.White,
        radius = 11.dp.toPx(),
        center = userCenter,
      )
      drawCircle(
        color = Color(0xFF2563EB),
        radius = 7.dp.toPx(),
        center = userCenter,
      )
    }

    // Subtle Map Area Labels
    Text(
      text = stringResource(R.string.map_area_tanah_abang),
      style = DiajakTheme.typography.overlineLabel.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 1.6.sp,
      ),
      color = Color(0xFF7B7F7D),
      modifier = Modifier.offset(x = mapWidth * 0.64f, y = mapHeight * 0.255f),
    )
    Text(
      text = stringResource(R.string.map_area_senayan),
      style = DiajakTheme.typography.overlineLabel.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 1.6.sp,
      ),
      color = Color(0xFF7B7F7D),
      modifier = Modifier.offset(x = mapWidth * 0.51f, y = mapHeight * 0.405f),
    )
  }
}

@Composable
private fun FloatingMapSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onClearSearch: () -> Unit,
  onBackClick: () -> Unit,
  onFilterClick: () -> Unit,
  onFocusChanged: (Boolean) -> Unit,
  onBoundsChanged: (Rect) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  val floatingGlassBg = if (DiajakTheme.colors.isLight) Color(0xEBFFFFFF) else Color(0xEB1C1C1E)

  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(52.dp)
      .onGloballyPositioned { onBoundsChanged(it.boundsInWindow()) }
      .shadow(
        elevation = 4.dp,
        shape = CircleShape,
        ambientColor = Color(0x18000000),
        spotColor = Color(0x1F000000),
      )
      .clip(CircleShape)
      .background(floatingGlassBg)
      .border(DiajakTheme.sizes.hairline, Color(0x1A000000), CircleShape)
      .padding(horizontal = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CircleIconButton(
      contentDescription = stringResource(R.string.cd_back),
      onClick = onBackClick,
      modifier = Modifier.testTag("map_back_button"),
    ) {
      BackChevronIcon(
        tint = DiajakTheme.colors.textPrimary,
        size = DiajakTheme.sizes.searchAndChipIconSize,
      )
    }

    Box(
      modifier = Modifier
        .weight(1f)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {
            focusRequester.requestFocus()
            keyboardController?.show()
          },
        )
        .padding(horizontal = DiajakTheme.spacing.sm),
      contentAlignment = Alignment.CenterStart,
    ) {
      if (query.isEmpty()) {
        Text(
          text = stringResource(R.string.map_search_placeholder),
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = DiajakTheme.typography.body,
        cursorBrush = SolidColor(DiajakTheme.colors.accent),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
        modifier = Modifier
          .fillMaxWidth()
          .focusRequester(focusRequester)
          .onFocusChanged { onFocusChanged(it.isFocused) }
          .onPreviewKeyEvent { keyEvent ->
            if (
              keyEvent.type == KeyEventType.KeyUp &&
              (keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter)
            ) {
              onSearchSubmit()
              true
            } else {
              false
            }
          }
          .testTag("map_search_input"),
      )
    }

    if (query.isNotEmpty()) {
      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(CircleShape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button,
            onClick = onClearSearch,
          )
          .testTag("map_clear_search_button"),
        contentAlignment = Alignment.Center,
      ) {
        CloseXIcon(
          tint = DiajakTheme.colors.textSecondary,
          size = 15.dp,
        )
      }
      Spacer(modifier = Modifier.width(4.dp))
    }

    CircleIconButton(
      contentDescription = stringResource(R.string.cd_open_filter),
      onClick = onFilterClick,
      modifier = Modifier.testTag("map_filter_button"),
    ) {
      FilterSlidersIcon(
        tint = DiajakTheme.colors.accent,
        size = DiajakTheme.sizes.searchAndChipIconSize,
      )
    }
  }
}

@Composable
private fun MapCategoryChipsRow(
  selectedCategory: MapCategory,
  onSelectCategory: (MapCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = DiajakTheme.spacing.screenHorizontal),
    horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenChips),
  ) {
    items(
      items = MapCategory.entries,
      key = { it.id },
    ) { category ->
      Box(
        modifier = Modifier.shadow(
          elevation = 2.dp,
          shape = CircleShape,
          ambientColor = Color(0x18000000),
          spotColor = Color(0x1F000000),
        ),
      ) {
        CategoryChip(
          label = category.label,
          selected = category == selectedCategory,
          onClick = { onSelectCategory(category) },
          inactiveIconTint = DiajakTheme.colors.textPrimary,
          modifier = Modifier.testTag("map_category_chip_${category.id}"),
          icon = { tint ->
            val iconSize = DiajakTheme.sizes.searchAndChipIconSize
            when (category) {
              MapCategory.ALL -> CategoryGridIcon(tint = tint, size = iconSize)
              MapCategory.FITNESS -> CategoryDumbbellIcon(tint = tint, size = iconSize)
              MapCategory.RUNNING -> CategoryStopwatchIcon(tint = tint, size = iconSize)
              MapCategory.SPORTS -> CategorySportsPentagonIcon(tint = tint, size = iconSize)
              MapCategory.ESPORT -> CategoryEsportIcon(tint = tint, size = iconSize)
              MapCategory.HIKING -> CategoryHikingIcon(tint = tint, size = iconSize)
              MapCategory.CREATIVE -> CategoryCreativeIcon(tint = tint, size = iconSize)
            }
          },
        )
      }
    }
  }
}

@Composable
private fun MapPricePin(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  xFraction: Float,
  yFraction: Float,
  containerWidthPx: Float,
  containerHeightPx: Float,
  modifier: Modifier = Modifier,
) {
  var pinSize by remember { mutableStateOf(IntSize.Zero) }
  val scale by animateFloatAsState(
    targetValue = if (selected) 1.06f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "pin_scale",
  )

  val xPos = (containerWidthPx * xFraction - pinSize.width / 2f)
    .coerceIn(0f, (containerWidthPx - pinSize.width).coerceAtLeast(0f))
  val yPos = (containerHeightPx * yFraction - pinSize.height / 2f)
    .coerceIn(0f, (containerHeightPx - pinSize.height).coerceAtLeast(0f))

  val floatingGlassBg = if (DiajakTheme.colors.isLight) Color(0xEBFFFFFF) else Color(0xEB1C1C1E)

  Box(
    modifier = modifier
      .offset { IntOffset(xPos.roundToInt(), yPos.roundToInt()) }
      .onSizeChanged { pinSize = it }
      .scale(scale)
      .softClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .shadow(
        elevation = if (selected) 6.dp else 4.dp,
        shape = CircleShape,
        ambientColor = Color(0x18000000),
        spotColor = Color(0x1F000000),
      )
      .clip(CircleShape)
      .background(if (selected) DiajakTheme.colors.accent else floatingGlassBg)
      .then(
        if (selected) {
          Modifier
        } else {
          Modifier.border(DiajakTheme.sizes.hairline, Color(0x1A000000), CircleShape)
        },
      )
      .padding(horizontal = 14.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = DiajakTheme.typography.eventTitleSmall.copy(fontSize = 14.sp, lineHeight = 18.sp),
      color = if (selected) DiajakTheme.colors.onAccent else DiajakTheme.colors.textPrimary,
      maxLines = 1,
      softWrap = false,
    )
  }
}

@Composable
private fun FloatingEventPreviewCard(
  event: MapEventItem,
  onToggleFavorite: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val heartScale by animateFloatAsState(
    targetValue = if (event.isFavorite) 1.12f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "preview_heart_scale",
  )

  Box(
    modifier = modifier
      .softClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .shadow(
        elevation = 8.dp,
        shape = DiajakTheme.radius.largeCardShape,
        ambientColor = Color(0x18000000),
        spotColor = Color(0x1F000000),
      )
      .clip(DiajakTheme.radius.largeCardShape)
      .background(DiajakTheme.colors.background)
      .padding(DiajakTheme.spacing.md)
      .testTag("map_preview_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left 108dp square thumbnail with 16dp radius & heart icon
      Box(
        modifier = Modifier
          .size(108.dp)
          .clip(DiajakTheme.radius.homeCardMediaShape),
      ) {
        MapEventArtwork(
          artwork = event.artwork,
          modifier = Modifier.fillMaxSize(),
        )

        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .size(40.dp)
            .clip(CircleShape)
            .testTag("map_preview_favorite")
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              role = Role.Button,
              onClickLabel = stringResource(
                if (event.isFavorite) R.string.cd_favorite_remove else R.string.cd_favorite_add
              ),
              onClick = onToggleFavorite,
            ),
          contentAlignment = Alignment.Center,
        ) {
          HeartIcon(
            tint = if (event.isFavorite) DiajakTheme.colors.accent else Color.White,
            filled = event.isFavorite,
            outlineColor = Color.White,
            size = 20.dp,
            strokeWidth = 2.0.dp,
            modifier = Modifier.scale(heartScale),
          )
        }
      }

      // Right Event Info
      Column(
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = event.title,
          style = DiajakTheme.typography.eventTitleSmall,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LocationPinOutlineIcon(
            tint = DiajakTheme.colors.textSecondary,
            size = 14.dp,
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = event.location,
            style = DiajakTheme.typography.caption,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = event.fullPriceLabel,
          style = DiajakTheme.typography.priceSmall,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun MapEmptyResultsBanner(
  onResetFilters: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .shadow(
        elevation = 8.dp,
        shape = DiajakTheme.radius.largeCardShape,
        ambientColor = Color(0x18000000),
        spotColor = Color(0x1F000000),
      )
      .clip(DiajakTheme.radius.largeCardShape)
      .background(DiajakTheme.colors.background)
      .padding(DiajakTheme.spacing.md),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.empty_events_title),
        style = DiajakTheme.typography.eventTitleSmall,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = stringResource(R.string.empty_events_subtitle),
        style = DiajakTheme.typography.caption,
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = stringResource(R.string.filter_clear_all),
      style = DiajakTheme.typography.changeButtonLabel,
      color = DiajakTheme.colors.accent,
      modifier = Modifier
        .softClickable(
          role = Role.Button,
          onClick = onResetFilters,
        )
        .clip(DiajakTheme.radius.badgeAndTileShape)
        .padding(horizontal = 8.dp, vertical = 6.dp),
    )
  }
}
