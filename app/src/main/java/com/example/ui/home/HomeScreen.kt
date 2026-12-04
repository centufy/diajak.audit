package com.example.ui.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BellOutlineIcon
import com.example.ui.components.CategoryChip
import com.example.ui.components.CategoryCommunityIcon
import com.example.ui.components.CategoryDumbbellIcon
import com.example.ui.components.CategoryGridIcon
import com.example.ui.components.CategorySportsIcon
import com.example.ui.components.CategoryStopwatchIcon
import com.example.ui.components.CircleIconButton
import com.example.ui.components.HeartIcon
import com.example.ui.components.LocationPinOutlineIcon
import com.example.ui.components.SearchOutlineIcon
import com.example.ui.components.StackedAvatars
import com.example.ui.components.softClickable
import com.example.ui.map.CloseXIcon
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.DiajakTheme
import java.util.Calendar
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
  modifier: Modifier = Modifier,
  userName: String = "Anggy",
  eventsSource: List<HomeEventItem> = HomeSampleData.events,
  favoriteIds: Set<String> = emptySet(),
  onToggleFavorite: (String) -> Unit = {},
  onSearchSubmit: (String) -> Unit = {},
  onNotificationClick: () -> Unit = {},
  onEventClick: (HomeEventItem) -> Unit = {},
) {
  var currentHour by remember {
    mutableIntStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
  }
  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }
  LaunchedEffect(Unit) {
    while (true) {
      currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
      delay(30_000L)
    }
  }
  val firstName = remember(userName) {
    userName.trim().substringBefore(" ").ifEmpty { "Anggy" }
  }
  val greetingRes = when (currentHour) {
    in 4..10 -> R.string.home_greeting_morning
    in 11..14 -> R.string.home_greeting_afternoon
    in 15..17 -> R.string.home_greeting_evening
    else -> R.string.home_greeting_night
  }
  val greetingText = stringResource(greetingRes, firstName)

  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategoryId by rememberSaveable { mutableStateOf(EventCategory.ALL.id) }
  var isSearchFocused by remember { mutableStateOf(false) }
  var searchBarBounds by remember { mutableStateOf(Rect.Zero) }
  var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  val selectedCategory = remember(selectedCategoryId) {
    EventCategory.entries.firstOrNull { it.id == selectedCategoryId } ?: EventCategory.ALL
  }

  val events = remember(eventsSource, selectedCategory, favoriteIds) {
    eventsSource
      .map { item -> item.copy(isFavorite = item.id in favoriteIds) }
      .filter { item ->
        selectedCategory == EventCategory.ALL || selectedCategory in item.categories
      }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(DiajakTheme.colors.background)
      .statusBarsPadding()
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
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = DiajakTheme.sizes.maxContentWidth)
        .fillMaxSize()
        .testTag("home_event_list"),
      contentPadding = PaddingValues(
        top = DiajakTheme.spacing.screenTop,
        bottom = DiajakTheme.spacing.screenBottom,
      ),
    ) {
      item(key = "home_header") {
        HomeHeader(
          greetingText = greetingText,
          onNotificationClick = onNotificationClick,
          modifier = Modifier
            .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
            .padding(bottom = DiajakTheme.spacing.xs),
        )
      }

      stickyHeader(key = "home_sticky_search") {
        HomeStickySearchBar(
          query = searchQuery,
          onQueryChange = { searchQuery = it },
          onSearchSubmit = {
            focusManager.clearFocus()
            keyboardController?.hide()
            onSearchSubmit(searchQuery)
          },
          onFocusChanged = { isSearchFocused = it },
          onBoundsChanged = { searchBarBounds = it },
        )
      }

      item(key = "home_categories") {
        HomeCategoryRow(
          selectedCategory = selectedCategory,
          onCategorySelected = { selectedCategoryId = it.id },
          modifier = Modifier.padding(
            top = DiajakTheme.spacing.xs,
            bottom = DiajakTheme.spacing.betweenLargeCards,
          ),
        )
      }

      if (events.isEmpty()) {
        item(key = "home_empty_state") {
          HomeEmptyState(
            modifier = Modifier
              .fillMaxWidth()
              .padding(
                horizontal = DiajakTheme.spacing.screenHorizontal,
                vertical = DiajakTheme.spacing.xl,
              ),
          )
        }
      } else {
        items(
          items = events,
          key = { it.id },
        ) { event ->
          HomeEventCard(
            event = event,
            onToggleFavorite = { onToggleFavorite(event.id) },
            onClick = { onEventClick(event) },
            modifier = Modifier
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
              .padding(bottom = DiajakTheme.spacing.betweenLargeCards),
          )
        }
      }
    }
  }
}

@Composable
private fun HomeHeader(
  greetingText: String,
  onNotificationClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(DiajakTheme.sizes.headerHeight),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = greetingText,
      style = DiajakTheme.typography.pageTitleHeader,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    CircleIconButton(
      contentDescription = stringResource(R.string.cd_notifications),
      onClick = onNotificationClick,
      modifier = Modifier.testTag("notification_button"),
    ) {
      BellOutlineIcon(
        tint = DiajakTheme.colors.textPrimary,
        size = DiajakTheme.sizes.searchAndChipIconSize,
      )
    }
  }
}

@Composable
private fun HomeStickySearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  onSearchSubmit: () -> Unit,
  onFocusChanged: (Boolean) -> Unit,
  onBoundsChanged: (Rect) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current

  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
      .padding(top = DiajakTheme.spacing.xs, bottom = DiajakTheme.spacing.sm),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(DiajakTheme.sizes.searchBarHeight)
        .onGloballyPositioned { onBoundsChanged(it.boundsInWindow()) }
        .clip(CircleShape)
        .background(DiajakTheme.colors.surfaceSoft)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {
            focusRequester.requestFocus()
            keyboardController?.show()
          },
        )
        .padding(horizontal = DiajakTheme.spacing.md)
        .testTag("home_search_bar"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(28.dp)
          .clip(CircleShape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button,
            onClick = onSearchSubmit,
          ),
        contentAlignment = Alignment.Center,
      ) {
        SearchOutlineIcon(
          tint = DiajakTheme.colors.textSecondary,
          size = DiajakTheme.sizes.searchAndChipIconSize,
        )
      }
      Spacer(modifier = Modifier.width(DiajakTheme.spacing.xs))
      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (query.isEmpty()) {
          Text(
            text = stringResource(R.string.search_placeholder),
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
            .testTag("home_search_input"),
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
              onClick = { onQueryChange("") },
            )
            .testTag("clear_search_button"),
          contentAlignment = Alignment.Center,
        ) {
          CloseXIcon(
            tint = DiajakTheme.colors.textSecondary,
            size = 16.dp,
          )
        }
      }
    }
  }
}

@Composable
private fun HomeCategoryRow(
  selectedCategory: EventCategory,
  onCategorySelected: (EventCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = DiajakTheme.spacing.screenHorizontal),
    horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenChips),
  ) {
    items(
      items = EventCategory.entries,
      key = { it.id },
    ) { category ->
      CategoryChip(
        label = category.label,
        selected = category == selectedCategory,
        onClick = { onCategorySelected(category) },
        inactiveIconTint = DiajakTheme.colors.textPrimary,
        modifier = Modifier.testTag("category_chip_${category.id}"),
        icon = { tint ->
          when (category) {
            EventCategory.ALL -> CategoryGridIcon(tint = tint, size = DiajakTheme.sizes.searchAndChipIconSize)
            EventCategory.FITNESS -> CategoryDumbbellIcon(tint = tint, size = DiajakTheme.sizes.searchAndChipIconSize)
            EventCategory.RUNNING -> CategoryStopwatchIcon(tint = tint, size = DiajakTheme.sizes.searchAndChipIconSize)
            EventCategory.SPORTS -> CategorySportsIcon(tint = tint, size = DiajakTheme.sizes.searchAndChipIconSize)
            EventCategory.COMMUNITY -> CategoryCommunityIcon(tint = tint, size = DiajakTheme.sizes.searchAndChipIconSize)
          }
        },
      )
    }
  }
}

@Composable
private fun HomeEventCard(
  event: HomeEventItem,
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
    label = "favorite_scale",
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .softClickable(
        scaleDown = 0.985f,
        role = Role.Button,
        onClick = onClick,
      )
      .testTag("event_card_${event.id}"),
  ) {
    // 4:3 Media Area
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(4f / 3f)
        .clip(DiajakTheme.radius.homeCardMediaShape),
    ) {
      EventCardArtwork(
        artwork = event.artwork,
        modifier = Modifier.fillMaxSize(),
      )

      // Top-left Date Badge
      Column(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(
            start = DiajakTheme.sizes.favoriteHeartInset,
            top = DiajakTheme.sizes.favoriteHeartInset,
          )
          .sizeIn(minWidth = 48.dp)
          .clip(DiajakTheme.radius.badgeAndTileShape)
          .background(Color.White)
          .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = event.monthLabel,
          style = DiajakTheme.typography.photoBadge.copy(fontSize = 12.sp, lineHeight = 14.sp),
          color = Color(0xFF222222),
          maxLines = 1,
        )
        Text(
          text = event.dayNumber,
          style = DiajakTheme.typography.sectionTitle.copy(
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 22.sp,
          ),
          color = Color(0xFF222222),
          maxLines = 1,
        )
      }

      // Top-right Favorite Heart (48dp touch target, icon sits 16dp from top & right)
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = 4.dp, end = 4.dp)
          .size(48.dp)
          .clip(CircleShape)
          .testTag("favorite_button_${event.id}")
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
          size = DiajakTheme.sizes.favoriteHeartSize,
          strokeWidth = 2.0.dp,
          modifier = Modifier.scale(heartScale),
        )
      }
    }

    Spacer(modifier = Modifier.height(DiajakTheme.spacing.cardTextTopGap))

    // Text area sitting directly on the screen background (no Card, no box, no border)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.cardTextHorizontalInset),
    ) {
      Text(
        text = event.title,
        style = DiajakTheme.typography.eventTitle,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

      Row(
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LocationPinOutlineIcon(
          tint = DiajakTheme.colors.textSecondary,
          size = 15.dp,
        )
        Spacer(modifier = Modifier.width(DiajakTheme.spacing.xxs))
        Text(
          text = event.location,
          style = DiajakTheme.typography.body.copy(fontSize = 14.sp, lineHeight = 18.sp),
          color = DiajakTheme.colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = event.fullPriceLabel,
          style = DiajakTheme.typography.price,
          maxLines = 1,
        )
        StackedAvatars(
          avatars = event.avatars,
          extraCount = event.extraCount,
        )
      }
    }
  }
}

@Composable
private fun HomeEmptyState(
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.empty_events_title),
      style = DiajakTheme.typography.eventTitle,
    )
    Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
    Text(
      text = stringResource(R.string.empty_events_subtitle),
      style = DiajakTheme.typography.caption,
    )
  }
}
