package com.example.ui.favorite

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.HeartIcon
import com.example.ui.components.LocationPinOutlineIcon
import com.example.ui.components.softClickable
import com.example.ui.theme.DiajakTheme

enum class FavoriteFilter(val id: String, val labelRes: Int) {
  ALL("semua", R.string.favorite_filter_all),
  RECENT("terakhir_dilihat", R.string.favorite_filter_recent),
  THIS_WEEK("minggu_ini", R.string.favorite_filter_this_week),
  FREE("gratis", R.string.favorite_filter_free),
  PAID("berbayar", R.string.favorite_filter_paid),
}

@Immutable
data class FavoriteEventItem(
  val id: String,
  val monthLabel: String,
  val dayNumber: String,
  val title: String,
  val location: String,
  val priceLabel: String,
  val priceAmount: Int,
  @DrawableRes val photoRes: Int,
  val isRecentlyViewed: Boolean = false,
  val isThisWeek: Boolean = false,
  val isFavorite: Boolean = true,
)

private object FavoriteSampleData {
  val items: List<FavoriteEventItem> = listOf(
    FavoriteEventItem(
      id = "fav_esport",
      monthLabel = "DES",
      dayNumber = "4",
      title = "Community E-Sport Sparring Night & Watch Party",
      location = "GBK Arena, Senayan",
      priceLabel = "Rp 50.000",
      priceAmount = 50_000,
      photoRes = R.drawable.img_esport_night_1796337147560,
      isRecentlyViewed = true,
      isThisWeek = true,
    ),
    FavoriteEventItem(
      id = "fav_fun_run",
      monthLabel = "DES",
      dayNumber = "6",
      title = "Fun Run 5K Pagi di Jalan Sudirman",
      location = "Bundaran HI, Jakarta",
      priceLabel = "Rp 35.000",
      priceAmount = 35_000,
      photoRes = R.drawable.img_fun_run_1796337149773,
      isRecentlyViewed = true,
      isThisWeek = true,
    ),
    FavoriteEventItem(
      id = "fav_futsal",
      monthLabel = "DES",
      dayNumber = "5",
      title = "Mabar Futsal Malam Mingguan",
      location = "Lapangan Kemang Futsal",
      priceLabel = "Rp 45.000",
      priceAmount = 45_000,
      photoRes = R.drawable.img_futsal_night_1796338370561,
      isRecentlyViewed = false,
      isThisWeek = true,
    ),
    FavoriteEventItem(
      id = "fav_yoga",
      monthLabel = "DES",
      dayNumber = "6",
      title = "Yoga Sunrise di Taman Kota",
      location = "Taman Suropati, Menteng",
      priceLabel = "Rp 60.000",
      priceAmount = 60_000,
      photoRes = R.drawable.img_yoga_sunrise_1796337374683,
      isRecentlyViewed = true,
      isThisWeek = true,
    ),
    FavoriteEventItem(
      id = "fav_ngopi_desain",
      monthLabel = "DES",
      dayNumber = "12",
      title = "Ngopi & Diskusi Desain Aplikasi",
      location = "Kemang, Jakarta Selatan",
      priceLabel = "Rp 25.000",
      priceAmount = 25_000,
      photoRes = R.drawable.img_coffee_design_1796337149330,
      isRecentlyViewed = true,
      isThisWeek = false,
    ),
    FavoriteEventItem(
      id = "fav_hiking",
      monthLabel = "DES",
      dayNumber = "13",
      title = "Hiking Pagi Bukit Sikunir",
      location = "Sentul, Bogor",
      priceLabel = "Rp 75.000",
      priceAmount = 75_000,
      photoRes = R.drawable.img_hiking_sunrise_1796338372536,
      isRecentlyViewed = false,
      isThisWeek = false,
    ),
  )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavoriteScreen(
  modifier: Modifier = Modifier,
  onEventClick: (FavoriteEventItem) -> Unit = {},
) {
  var selectedFilterId by rememberSaveable { mutableStateOf(FavoriteFilter.ALL.id) }
  var favoriteIds by rememberSaveable {
    mutableStateOf(FavoriteSampleData.items.map { it.id }.toSet())
  }

  val selectedFilter = remember(selectedFilterId) {
    FavoriteFilter.entries.firstOrNull { it.id == selectedFilterId } ?: FavoriteFilter.ALL
  }

  val filteredItems = remember(selectedFilter, favoriteIds) {
    FavoriteSampleData.items
      .map { it.copy(isFavorite = it.id in favoriteIds) }
      .filter { item ->
        when (selectedFilter) {
          FavoriteFilter.ALL -> true
          FavoriteFilter.RECENT -> item.isRecentlyViewed
          FavoriteFilter.THIS_WEEK -> item.isThisWeek
          FavoriteFilter.FREE -> item.priceAmount == 0
          FavoriteFilter.PAID -> item.priceAmount > 0
        }
      }
  }

  val gridRows = remember(filteredItems) {
    filteredItems.chunked(2)
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(DiajakTheme.colors.background)
      .statusBarsPadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = DiajakTheme.sizes.maxContentWidth)
        .fillMaxSize()
        .testTag("favorite_grid_list"),
      contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
    ) {
      stickyHeader(key = "favorite_sticky_header") {
        AppPageHeader(
          title = stringResource(R.string.favorite_title),
        )
      }

      item(key = "favorite_filter_row") {
        FavoriteFilterChipsRow(
          selectedFilter = selectedFilter,
          onSelectFilter = { selectedFilterId = it.id },
          modifier = Modifier.padding(
            bottom = DiajakTheme.spacing.betweenLargeCards,
          ),
        )
      }

      if (gridRows.isEmpty()) {
        item(key = "favorite_empty_state") {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(
                horizontal = DiajakTheme.spacing.screenHorizontal,
                vertical = DiajakTheme.spacing.xl,
              ),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = stringResource(R.string.favorite_empty_title),
              style = DiajakTheme.typography.eventTitle,
            )
            Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
            Text(
              text = stringResource(R.string.favorite_empty_subtitle),
              style = DiajakTheme.typography.caption,
            )
          }
        }
      } else {
        items(
          items = gridRows,
          key = { row -> row.joinToString("_") { it.id } },
        ) { rowItems ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
              .padding(bottom = DiajakTheme.spacing.betweenLargeCards),
            horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenSmallItems),
          ) {
            EventCardGrid(
              event = rowItems[0],
              onToggleFavorite = {
                val id = rowItems[0].id
                favoriteIds = if (id in favoriteIds) favoriteIds - id else favoriteIds + id
              },
              onClick = { onEventClick(rowItems[0]) },
              modifier = Modifier.weight(1f),
            )
            if (rowItems.size > 1) {
              EventCardGrid(
                event = rowItems[1],
                onToggleFavorite = {
                  val id = rowItems[1].id
                  favoriteIds = if (id in favoriteIds) favoriteIds - id else favoriteIds + id
                },
                onClick = { onEventClick(rowItems[1]) },
                modifier = Modifier.weight(1f),
              )
            } else {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FavoriteFilterChipsRow(
  selectedFilter: FavoriteFilter,
  onSelectFilter: (FavoriteFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = DiajakTheme.spacing.screenHorizontal),
    horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenChips),
  ) {
    items(
      items = FavoriteFilter.entries,
      key = { it.id },
    ) { filter ->
      val isSelected = filter == selectedFilter

      Box(
        modifier = Modifier
          .height(DiajakTheme.sizes.chipHeight)
          .softClickable(
            role = Role.Tab,
            onClick = { onSelectFilter(filter) },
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
          .padding(horizontal = DiajakTheme.spacing.md)
          .testTag("favorite_filter_${filter.id}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(filter.labelRes),
          style = DiajakTheme.typography.chipLabel,
          color = if (isSelected) DiajakTheme.colors.onDarkPrimary else DiajakTheme.colors.textPrimary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun EventCardGrid(
  event: FavoriteEventItem,
  onToggleFavorite: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val heartScale by animateFloatAsState(
    targetValue = if (event.isFavorite) 1.0f else 0.92f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "grid_favorite_scale",
  )

  Column(
    modifier = modifier
      .softClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .testTag("favorite_card_${event.id}"),
  ) {
    // 1:1 Thumbnail (minHeight 128dp, corner radius 16dp)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 128.dp)
        .aspectRatio(1f)
        .clip(DiajakTheme.radius.homeCardMediaShape),
    ) {
      Image(
        painter = painterResource(id = event.photoRes),
        contentDescription = event.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      // Subtle top scrim so date badge & heart remain crisp over photos
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(64.dp)
          .align(Alignment.TopCenter)
          .background(
            Brush.verticalGradient(
              colors = listOf(Color(0x45000000), Color.Transparent),
            )
          ),
      )

      // Top-left white Date Badge
      Column(
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(start = 10.dp, top = 10.dp)
          .sizeIn(minWidth = 44.dp)
          .clip(DiajakTheme.radius.badgeAndTileShape)
          .background(Color.White)
          .padding(horizontal = 9.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = event.monthLabel,
          style = DiajakTheme.typography.photoBadge.copy(fontSize = 11.sp, lineHeight = 13.sp),
          color = Color(0xFF222222),
          maxLines = 1,
        )
        Text(
          text = event.dayNumber,
          style = DiajakTheme.typography.sectionTitle.copy(
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 20.sp,
          ),
          color = Color(0xFF222222),
          maxLines = 1,
        )
      }

      // Top-right Favorite Heart (48dp touch target places 24dp icon at 12dp from top & right)
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .size(48.dp)
          .clip(CircleShape)
          .testTag("favorite_heart_${event.id}")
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

    Spacer(modifier = Modifier.height(10.dp))

    // Text area directly on white background (no Card, no border)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.cardTextHorizontalInset),
    ) {
      Text(
        text = event.title,
        style = DiajakTheme.typography.eventTitleSmall,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

      Row(
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LocationPinOutlineIcon(
          tint = DiajakTheme.colors.textSecondary,
          size = 14.dp,
        )
        Spacer(modifier = Modifier.width(DiajakTheme.spacing.xxs))
        Text(
          text = event.location,
          style = DiajakTheme.typography.caption,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

      Text(
        text = event.priceLabel,
        style = DiajakTheme.typography.priceSmall,
        maxLines = 1,
      )
    }
  }
}
