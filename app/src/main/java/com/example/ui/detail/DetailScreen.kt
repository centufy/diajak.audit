package com.example.ui.detail

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.ui.components.CircleIconButton
import com.example.ui.components.HeartIcon
import com.example.ui.components.LocationPinOutlineIcon
import com.example.ui.components.NavMessageBubbleIcon
import com.example.ui.components.rememberReduceMotionEnabled
import com.example.ui.components.softClickable
import com.example.ui.favorite.EventCardGrid
import com.example.ui.map.BackChevronIcon
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme
import kotlinx.coroutines.launch

private var activeDetailStatusBarCount = 0

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }

@Composable
fun DetailScreen(
  eventId: String,
  favoriteIds: Set<String>,
  onToggleFavorite: (String) -> Unit,
  onBackClick: () -> Unit,
  onOpenEventDetail: (String) -> Unit,
  onOpenMapLocation: (String) -> Unit,
  onJoinClick: () -> Unit = {},
  onCreatorProfileClick: (creatorName: String, creatorInitial: String, eventId: String) -> Unit = { _, _, _ -> },
  onReviewerProfileClick: (DetailReviewItem) -> Unit = {},
  onChatCreatorClick: ((creatorName: String, creatorInitial: String, eventId: String) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val detail = remember(eventId, favoriteIds) {
    DetailSampleRepository.getDetailForEvent(
      rawEventId = eventId,
      favoriteIds = favoriteIds,
    )
  }

  val context = LocalContext.current
  val view = LocalView.current
  val isLightTheme = DiajakTheme.colors.isLight
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  var expandedReviewIds by rememberSaveable(eventId) { mutableStateOf(emptySet<String>()) }
  var isJoined by rememberSaveable(eventId) { mutableStateOf(false) }
  var showMembersDialog by remember { mutableStateOf(false) }
  var showCreatorMessageDialog by remember { mutableStateOf(false) }
  var showAllReviewsDialog by remember { mutableStateOf(false) }

  if (!view.isInEditMode) {
    DisposableEffect(view, eventId, isLightTheme) {
      activeDetailStatusBarCount += 1
      val window = view.context.findActivity()?.window
      if (window != null) {
        WindowInsetsControllerCompat(window, view).isAppearanceLightStatusBars = false
      }
      onDispose {
        activeDetailStatusBarCount = (activeDetailStatusBarCount - 1).coerceAtLeast(0)
        if (activeDetailStatusBarCount == 0 && window != null) {
          WindowInsetsControllerCompat(window, view).isAppearanceLightStatusBars = isLightTheme
        }
      }
    }
  }

  BackHandler(onBack = onBackClick)

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      bottomBar = {
        DetailBottomActionBar(
          priceLabel = detail.event.fullPriceLabel,
          isJoined = isJoined,
          onJoinClick = onJoinClick,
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
        LazyColumn(
          state = listState,
          modifier = Modifier
            .widthIn(max = DiajakTheme.sizes.maxContentWidth)
            .fillMaxSize()
            .testTag("detail_scroll_list"),
          contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
        ) {
          // 1 & 2 & 3. Full-bleed non-sticky Hero Pager + floating buttons + curved white top sheet cap
          item(key = "detail_hero") {
            DetailHeroSection(
              slideDrawables = detail.slideDrawables,
              contentDescription = detail.event.title,
              isFavorite = detail.event.isFavorite,
              onBackClick = onBackClick,
              onToggleFavorite = { onToggleFavorite(detail.event.id) },
              onShareClick = {
                val shareText = "${detail.event.title}\n${detail.dateTitle} · ${detail.timeSubtitle}\n${detail.event.location} (${detail.event.fullPriceLabel})"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, detail.event.title))
              },
            )
          }

          // 3. Title Header + Rating summary
          item(key = "detail_title_header") {
            DetailTitleSection(
              title = detail.event.title,
              ratingText = detail.ratingText,
              reviewCountText = detail.reviewCountText,
              onReviewsLinkClick = {
                coroutineScope.launch {
                  listState.animateScrollToItem(index = 5)
                }
              },
            )
          }

          // 4. Three Main Info Rows
          item(key = "detail_info_rows") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            ) {
              DetailInfoRow(
                leadingIcon = {
                  DetailCalendarOutlineIcon(
                    tint = DiajakTheme.colors.textPrimary,
                    size = 20.dp,
                    strokeWidth = 1.6.dp,
                  )
                },
                title = detail.dateTitle,
                subtitle = detail.timeSubtitle,
              )
              HorizontalDivider(
                thickness = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
              )

              DetailInfoRow(
                leadingIcon = {
                  LocationPinOutlineIcon(
                    tint = DiajakTheme.colors.textPrimary,
                    size = 20.dp,
                    strokeWidth = 1.6.dp,
                  )
                },
                title = detail.event.location,
                subtitle = detail.locationAreaSubtitle,
                actionDescription = stringResource(R.string.cd_open_map_location),
                onActionClick = { onOpenMapLocation(detail.event.location) },
                actionIcon = {
                  LocationPinOutlineIcon(
                    tint = DiajakTheme.colors.textPrimary,
                    size = 20.dp,
                    strokeWidth = 1.6.dp,
                  )
                },
              )
              HorizontalDivider(
                thickness = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
              )

              DetailInfoRow(
                leadingIcon = {
                  MembersOutlineIcon(
                    tint = DiajakTheme.colors.textPrimary,
                    size = 20.dp,
                    strokeWidth = 1.6.dp,
                  )
                },
                title = detail.memberCountTitle,
                subtitle = detail.remainingSlotsSubtitle,
                actionDescription = stringResource(R.string.cd_view_members),
                onActionClick = { showMembersDialog = true },
                actionIcon = {
                  MembersOutlineIcon(
                    tint = DiajakTheme.colors.textPrimary,
                    size = 20.dp,
                    strokeWidth = 1.6.dp,
                  )
                },
              )
              HorizontalDivider(
                thickness = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
              )
            }
          }

          // 5. About & Benefits
          item(key = "detail_about_and_benefits") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            ) {
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))
              Text(
                text = stringResource(R.string.detail_about_title),
                style = DiajakTheme.typography.sectionTitle,
              )
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.sm))
              Text(
                text = detail.aboutDescription,
                style = DiajakTheme.typography.body.copy(lineHeight = 22.sp),
                color = DiajakTheme.colors.textPrimary,
              )

              Spacer(modifier = Modifier.height(22.dp))
              Text(
                text = stringResource(R.string.detail_included_title),
                style = DiajakTheme.typography.sectionTitle,
              )
              Spacer(modifier = Modifier.height(14.dp))
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                detail.benefits.forEach { benefit ->
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = "✓",
                      style = DiajakTheme.typography.eventTitleSmall,
                      color = DiajakTheme.colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = benefit,
                      style = DiajakTheme.typography.body,
                      color = DiajakTheme.colors.textPrimary,
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(22.dp))
              HorizontalDivider(
                thickness = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
              )
            }
          }

          // 6. Creator Row
          item(key = "detail_creator_row") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            ) {
              DetailCreatorRow(
                creatorInitial = detail.creatorInitial,
                creatorName = detail.creatorName,
                onProfileClick = {
                  onCreatorProfileClick(detail.creatorName, detail.creatorInitial, detail.event.id)
                },
                onChatClick = {
                  if (onChatCreatorClick != null) {
                    onChatCreatorClick(detail.creatorName, detail.creatorInitial, detail.event.id)
                  } else {
                    showCreatorMessageDialog = true
                  }
                },
              )
              HorizontalDivider(
                thickness = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
              )
            }
          }

          // 7. Reviews / Jejak Section
          item(key = "detail_reviews_section") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            ) {
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))
              Row(verticalAlignment = Alignment.CenterVertically) {
                RatingStarIcon(
                  tint = DiajakTheme.colors.textPrimary,
                  size = 18.dp,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "${detail.ratingText} · ${detail.reviewCountText}",
                  style = DiajakTheme.typography.sectionTitle,
                )
              }

              Spacer(modifier = Modifier.height(18.dp))

              Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                detail.reviews.forEach { review ->
                  val isExpanded = review.id in expandedReviewIds
                  DetailReviewBlock(
                    review = review,
                    expanded = isExpanded,
                    onProfileClick = { onReviewerProfileClick(review) },
                    onToggleExpand = {
                      expandedReviewIds = if (isExpanded) {
                        expandedReviewIds - review.id
                      } else {
                        expandedReviewIds + review.id
                      }
                    },
                  )
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .softClickable(
                    role = Role.Button,
                    onClick = { showAllReviewsDialog = true },
                  )
                  .clip(DiajakTheme.radius.buttonAndFieldShape)
                  .background(DiajakTheme.colors.surfaceSoft)
                  .testTag("detail_see_all_reviews_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(R.string.detail_see_all_reviews),
                  style = DiajakTheme.typography.changeButtonLabel,
                  color = DiajakTheme.colors.textPrimary,
                )
              }

              Spacer(modifier = Modifier.height(22.dp))
              HorizontalDivider(
                thickness = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
              )
            }
          }

          // 8. Recommendations ("Mungkin kamu suka") horizontally scrollable LazyRow reusing EventCardGrid
          item(key = "detail_recommendations") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = DiajakTheme.spacing.screenBottom),
            ) {
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))
              Text(
                text = stringResource(R.string.detail_recommendations_title),
                style = DiajakTheme.typography.sectionTitle,
                modifier = Modifier.padding(horizontal = DiajakTheme.spacing.screenHorizontal),
              )
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.md))
              LazyRow(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("detail_recommendations_row"),
                contentPadding = PaddingValues(horizontal = DiajakTheme.spacing.screenHorizontal),
                horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenSmallItems),
              ) {
                items(
                  items = detail.recommendations,
                  key = { it.id },
                ) { rec ->
                  EventCardGrid(
                    event = rec,
                    onToggleFavorite = { onToggleFavorite(rec.id) },
                    onClick = { onOpenEventDetail(rec.id) },
                    modifier = Modifier.width(166.dp),
                  )
                }
              }
            }
          }
        }
      }
    }

    DetailFlatModalBottomSheet(
      visible = showMembersDialog,
      title = detail.memberCountTitle,
      onDismiss = { showMembersDialog = false },
      sheetTestTag = "detail_members_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
      ) {
        Text(
          text = "${detail.remainingSlotsSubtitle} untuk ajakan ini.",
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textSecondary,
        )
        detail.reviews.take(4).forEach { member ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(DiajakTheme.sizes.avatarMedium)
                .clip(CircleShape)
                .background(member.avatarColor),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = member.authorInitial,
                style = DiajakTheme.typography.eventTitle.copy(fontSize = 16.sp),
                color = DiajakTheme.colors.onMedia,
              )
            }
            Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = member.authorName,
                style = DiajakTheme.typography.eventTitleSmall,
              )
              Text(
                text = member.city,
                style = DiajakTheme.typography.caption,
              )
            }
          }
        }
      }
    }

    DetailFlatModalBottomSheet(
      visible = showCreatorMessageDialog,
      title = detail.creatorName,
      onDismiss = { showCreatorMessageDialog = false },
      sheetTestTag = "detail_creator_message_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
      ) {
        Text(
          text = "Kamu bisa menanyakan detail perlengkapan, titik kumpul, dan jadwal ajakan langsung kepada kreator.",
          style = DiajakTheme.typography.body.copy(lineHeight = 22.sp),
          color = DiajakTheme.colors.textPrimary,
        )
      }
    }

    DetailFlatModalBottomSheet(
      visible = showAllReviewsDialog,
      title = "★ ${detail.ratingText} · ${detail.reviewCountText}",
      onDismiss = { showAllReviewsDialog = false },
      sheetTestTag = "detail_all_reviews_sheet",
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 440.dp),
        contentPadding = PaddingValues(
          horizontal = DiajakTheme.spacing.screenHorizontal,
          vertical = DiajakTheme.spacing.md,
        ),
        verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
      ) {
        items(
          items = detail.reviews,
          key = { it.id },
        ) { review ->
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(DiajakTheme.sizes.avatarMedium)
                  .clip(CircleShape)
                  .background(review.avatarColor),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = review.authorInitial,
                  style = DiajakTheme.typography.eventTitle.copy(fontSize = 16.sp),
                  color = DiajakTheme.colors.onMedia,
                )
              }
              Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = review.authorName,
                  style = DiajakTheme.typography.eventTitleSmall,
                )
                Text(
                  text = "${review.city} · ${review.dateLabel}",
                  style = DiajakTheme.typography.caption,
                )
              }
            }
            Spacer(modifier = Modifier.height(DiajakTheme.spacing.xs))
            Text(
              text = review.fullComment,
              style = DiajakTheme.typography.body.copy(lineHeight = 21.sp),
              color = DiajakTheme.colors.textPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DetailFlatModalBottomSheet(
  visible: Boolean,
  title: String,
  onDismiss: () -> Unit,
  sheetTestTag: String,
  content: @Composable ColumnScope.() -> Unit,
) {
  val reduceMotion = rememberReduceMotionEnabled()

  if (visible) {
    BackHandler(onBack = onDismiss)
  }

  Box(modifier = Modifier.fillMaxSize()) {
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200)),
      exit = fadeOut(animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200)),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(DiajakTheme.colors.scrim)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          ),
      )
    }

    AnimatedVisibility(
      visible = visible,
      enter = slideInVertically(
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 240),
        initialOffsetY = { it },
      ),
      exit = slideOutVertically(
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200),
        targetOffsetY = { it },
      ),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = DiajakTheme.colors.background,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .pointerInput(Unit) { detectTapGestures { /* consume touches on sheet surface */ } }
          .testTag(sheetTestTag),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = DiajakTheme.spacing.xl),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
              .padding(top = DiajakTheme.spacing.lg, bottom = DiajakTheme.spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = title,
              style = DiajakTheme.typography.sectionTitle,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
            CircleIconButton(
              contentDescription = stringResource(R.string.activity_tag_close_button),
              onClick = onDismiss,
              backgroundColor = DiajakTheme.colors.surfaceSoft,
              modifier = Modifier.testTag("${sheetTestTag}_close_button"),
            ) {
              CloseXIcon(
                tint = DiajakTheme.colors.textPrimary,
                size = DiajakTheme.sizes.searchAndChipIconSize,
              )
            }
          }

          HorizontalDivider(
            thickness = DiajakTheme.sizes.hairline,
            color = DiajakTheme.colors.border,
          )

          content()
        }
      }
    }
  }
}

@Composable
private fun DetailHeroSection(
  slideDrawables: List<Int>,
  contentDescription: String,
  isFavorite: Boolean,
  onBackClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onShareClick: () -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { slideDrawables.size })

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(DiajakTheme.sizes.detailHeroHeight),
  ) {
    HorizontalPager(
      state = pagerState,
      modifier = Modifier
        .fillMaxSize()
        .testTag("detail_hero_pager"),
    ) { page ->
      Image(
        painter = painterResource(id = slideDrawables[page]),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Top subtle dark scrim for floating controls & status bar readability
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(104.dp)
        .align(Alignment.TopCenter)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0x55000000), Color.Transparent),
          )
        ),
    )

    // Non-sticky floating action circles (16dp below status bar, 20dp horizontal)
    val floatingGlassBg = if (DiajakTheme.colors.isLight) Color(0xEBFFFFFF) else Color(0xEB1C1C1E)
    val floatingGlassBorder = Color(0x1A000000)

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .padding(
          horizontal = DiajakTheme.spacing.screenHorizontal,
          vertical = DiajakTheme.spacing.md,
        ),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CircleIconButton(
        contentDescription = stringResource(R.string.cd_back),
        onClick = onBackClick,
        backgroundColor = floatingGlassBg,
        borderWidth = DiajakTheme.sizes.hairline,
        borderColor = floatingGlassBorder,
        shadowElevation = 4.dp,
        modifier = Modifier.testTag("detail_back_button"),
      ) {
        BackChevronIcon(
          tint = DiajakTheme.colors.textPrimary,
          size = DiajakTheme.sizes.searchAndChipIconSize,
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.xs)) {
        CircleIconButton(
          contentDescription = stringResource(
            if (isFavorite) R.string.cd_favorite_remove else R.string.cd_favorite_add
          ),
          onClick = onToggleFavorite,
          backgroundColor = floatingGlassBg,
          borderWidth = DiajakTheme.sizes.hairline,
          borderColor = floatingGlassBorder,
          shadowElevation = 4.dp,
          modifier = Modifier.testTag("detail_favorite_button"),
        ) {
          HeartIcon(
            tint = if (isFavorite) DiajakTheme.colors.accent else DiajakTheme.colors.textPrimary,
            filled = isFavorite,
            outlineColor = if (isFavorite) DiajakTheme.colors.accent else DiajakTheme.colors.textPrimary,
            size = DiajakTheme.sizes.searchAndChipIconSize,
            strokeWidth = 1.9.dp,
          )
        }

        CircleIconButton(
          contentDescription = stringResource(R.string.cd_share),
          onClick = onShareClick,
          backgroundColor = floatingGlassBg,
          borderWidth = DiajakTheme.sizes.hairline,
          borderColor = floatingGlassBorder,
          shadowElevation = 4.dp,
          modifier = Modifier.testTag("detail_share_button"),
        ) {
          ShareOutOutlineIcon(
            tint = DiajakTheme.colors.textPrimary,
            size = DiajakTheme.sizes.searchAndChipIconSize,
          )
        }
      }
    }

    // Page indicator pill ("1 / 3") above curved white sheet cap
    Box(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = DiajakTheme.spacing.screenHorizontal, bottom = 30.dp)
        .clip(CircleShape)
        .background(DiajakTheme.colors.scrim)
        .padding(horizontal = 12.dp, vertical = 5.dp)
        .testTag("detail_page_indicator"),
    ) {
      Text(
        text = "${pagerState.currentPage + 1} / ${slideDrawables.size}",
        style = DiajakTheme.typography.photoBadge.copy(lineHeight = 16.sp),
        color = DiajakTheme.colors.onMedia,
        maxLines = 1,
      )
    }

    // Curved white top cap overlapping bottom 18dp of the hero photo seamlessly
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(18.dp)
        .align(Alignment.BottomCenter)
        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        .background(DiajakTheme.colors.background),
    )
  }
}

@Composable
private fun DetailTitleSection(
  title: String,
  ratingText: String,
  reviewCountText: String,
  onReviewsLinkClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = title,
      style = DiajakTheme.typography.pageTitle,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(DiajakTheme.spacing.xs))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onReviewsLinkClick,
      ),
    ) {
      RatingStarIcon(
        tint = DiajakTheme.colors.textSecondary,
        size = 15.dp,
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = "$ratingText · ",
        style = DiajakTheme.typography.body,
        color = DiajakTheme.colors.textSecondary,
      )
      Text(
        text = reviewCountText,
        style = DiajakTheme.typography.body,
        color = DiajakTheme.colors.textSecondary,
        textDecoration = TextDecoration.Underline,
      )
    }
    Spacer(modifier = Modifier.height(14.dp))
    HorizontalDivider(
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )
  }
}

@Composable
private fun DetailInfoRow(
  leadingIcon: @Composable () -> Unit,
  title: String,
  subtitle: String,
  actionDescription: String? = null,
  onActionClick: (() -> Unit)? = null,
  actionIcon: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(DiajakTheme.sizes.circleButtonSize)
        .clip(DiajakTheme.radius.badgeAndTileShape)
        .background(DiajakTheme.colors.surfaceSoft),
      contentAlignment = Alignment.Center,
    ) {
      leadingIcon()
    }
    Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = DiajakTheme.typography.eventTitleSmall,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = subtitle,
        style = DiajakTheme.typography.caption,
      )
    }
    if (onActionClick != null && actionIcon != null && actionDescription != null) {
      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
      Box(
        modifier = Modifier
          .size(DiajakTheme.sizes.circleButtonSize)
          .softClickable(
            role = Role.Button,
            onClickLabel = actionDescription,
            onClick = onActionClick,
          )
          .clip(CircleShape)
          .background(DiajakTheme.colors.background)
          .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        actionIcon()
      }
    }
  }
}

@Composable
private fun DetailCalendarOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 20.dp,
  strokeWidth: Dp = 1.6.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(
      width = strokeWidth.toPx(),
      cap = StrokeCap.Round,
      join = StrokeJoin.Round,
    )
    drawRoundRect(
      color = tint,
      topLeft = Offset(3.8f * s, 5.6f * s),
      size = Size(16.4f * s, 14.6f * s),
      cornerRadius = CornerRadius(2.8f * s, 2.8f * s),
      style = stroke,
    )
    drawLine(
      color = tint,
      start = Offset(3.8f * s, 10.2f * s),
      end = Offset(20.2f * s, 10.2f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(8.2f * s, 3.2f * s),
      end = Offset(8.2f * s, 7.0f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(15.8f * s, 3.2f * s),
      end = Offset(15.8f * s, 7.0f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
private fun DetailCreatorRow(
  creatorInitial: String,
  creatorName: String,
  onProfileClick: () -> Unit,
  onChatClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier
        .weight(1f)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          role = Role.Button,
          onClick = onProfileClick,
        )
        .testTag("detail_creator_profile_row"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.size(44.dp)) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(DiajakTheme.colors.accent),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = creatorInitial,
            style = DiajakTheme.typography.eventTitle.copy(fontSize = 18.sp),
            color = DiajakTheme.colors.onAccent,
          )
        }
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .size(16.dp)
            .clip(CircleShape)
            .background(DiajakTheme.colors.accent)
            .border(1.5.dp, Color.White, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          VerifiedCheckIcon(
            tint = Color.White,
            size = 8.dp,
          )
        }
      }
      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.detail_creator_label),
          style = DiajakTheme.typography.caption,
        )
        Text(
          text = creatorName,
          style = DiajakTheme.typography.eventTitleSmall,
        )
      }
    }
    Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
    Box(
      modifier = Modifier
        .size(DiajakTheme.sizes.circleButtonSize)
        .softClickable(
          role = Role.Button,
          onClickLabel = stringResource(R.string.cd_chat_creator),
          onClick = onChatClick,
        )
        .clip(CircleShape)
        .background(DiajakTheme.colors.background)
        .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      NavMessageBubbleIcon(
        tint = DiajakTheme.colors.textPrimary,
        size = 20.dp,
        strokeWidth = 1.6.dp,
      )
    }
  }
}

@Composable
private fun DetailReviewBlock(
  review: DetailReviewItem,
  expanded: Boolean,
  onProfileClick: () -> Unit,
  onToggleExpand: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          role = Role.Button,
          onClick = onProfileClick,
        )
        .testTag("detail_reviewer_${review.id}"),
    ) {
      Box(
        modifier = Modifier
          .size(DiajakTheme.sizes.avatarMedium)
          .clip(CircleShape)
          .background(review.avatarColor),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = review.authorInitial,
          style = DiajakTheme.typography.eventTitle.copy(fontSize = 16.sp),
          color = DiajakTheme.colors.onMedia,
        )
      }
      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))
      Column {
        Text(
          text = review.authorName,
          style = DiajakTheme.typography.eventTitleSmall,
        )
        Text(
          text = review.city,
          style = DiajakTheme.typography.caption,
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
      Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(review.rating) {
          RatingStarIcon(
            tint = DiajakTheme.colors.textPrimary,
            size = 13.dp,
          )
        }
      }
      Text(
        text = " · ${review.dateLabel}",
        style = DiajakTheme.typography.caption,
      )
    }

    Spacer(modifier = Modifier.height(6.dp))

    Text(
      text = if (expanded) review.fullComment else review.previewComment,
      style = DiajakTheme.typography.body.copy(lineHeight = 21.sp),
      color = DiajakTheme.colors.textPrimary,
      maxLines = if (expanded) Int.MAX_VALUE else 4,
      overflow = TextOverflow.Ellipsis,
    )

    if (review.isExpandable) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(
          if (expanded) R.string.detail_show_less else R.string.detail_show_more
        ),
        style = DiajakTheme.typography.chipLabel,
        color = DiajakTheme.colors.textPrimary,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onToggleExpand,
        ),
      )
    }
  }
}

@Composable
private fun DetailBottomActionBar(
  priceLabel: String,
  isJoined: Boolean,
  onJoinClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .navigationBarsPadding(),
  ) {
    HorizontalDivider(
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(DiajakTheme.sizes.bottomActionBarHeight)
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = priceLabel,
          style = DiajakTheme.typography.price,
          maxLines = 1,
        )
        Text(
          text = stringResource(R.string.detail_free_cancellation),
          style = DiajakTheme.typography.statusGreenLabel,
          maxLines = 1,
        )
      }

      Box(
        modifier = Modifier
          .height(DiajakTheme.sizes.primaryButtonHeight)
          .widthIn(min = 160.dp)
          .softClickable(
            role = Role.Button,
            onClick = onJoinClick,
          )
          .clip(DiajakTheme.radius.buttonAndFieldShape)
          .background(
            if (isJoined) DiajakTheme.colors.darkPrimary else DiajakTheme.colors.accent
          )
          .padding(horizontal = DiajakTheme.spacing.xl)
          .testTag("detail_join_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(
            if (isJoined) R.string.detail_joined_button else R.string.detail_join_button
          ),
          style = DiajakTheme.typography.primaryButtonLabel,
          color = if (isJoined) DiajakTheme.colors.onDarkPrimary else DiajakTheme.colors.onAccent,
          maxLines = 1,
        )
      }
    }
  }
}
