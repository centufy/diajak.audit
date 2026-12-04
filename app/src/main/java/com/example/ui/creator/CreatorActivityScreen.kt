package com.example.ui.creator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.FlatModalBottomSheet
import com.example.ui.components.PlusIcon
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.home.EventArtworkType
import com.example.ui.home.EventCategory
import com.example.ui.theme.DiajakTheme

@Immutable
data class EventPhotoDraft(
  val id: String,
  val emoji: String,
  val gradientColors: List<Color>,
  val artwork: EventArtworkType,
)

@Immutable
data class CreatorEventItem(
  val id: String,
  val eventId: String,
  val title: String,
  val dateLabel: String,
  val memberCount: Int,
  val maxMembers: Int = 30,
  val gradientColors: List<Color> = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
  val emoji: String = "\uD83C\uDFAE",
  val description: String = "",
  val category: EventCategory? = null,
  val categoryLabels: List<String> = emptyList(),
  val benefits: List<String> = emptyList(),
  val scheduleFull: String = "",
  val location: String = "",
  val isFree: Boolean = false,
  val priceAmount: Int = 50_000,
  val photos: List<EventPhotoDraft> = emptyList(),
  val coverPhotoId: String? = null,
  val artwork: EventArtworkType = EventArtworkType.ESPORT,
)

object CreatorEventSampleData {
  val photoPresets: List<EventPhotoDraft> = listOf(
    EventPhotoDraft(
      id = "preset_esport",
      emoji = "\uD83C\uDFAE",
      gradientColors = listOf(Color(0xFF3E444F), Color(0xFF5D6675)),
      artwork = EventArtworkType.ESPORT,
    ),
    EventPhotoDraft(
      id = "preset_run",
      emoji = "\uD83C\uDFC3",
      gradientColors = listOf(Color(0xFF2E7D67), Color(0xFF5EB39A)),
      artwork = EventArtworkType.FUN_RUN,
    ),
    EventPhotoDraft(
      id = "preset_futsal",
      emoji = "\u26BD",
      gradientColors = listOf(Color(0xFF2873C5), Color(0xFF69A5E8)),
      artwork = EventArtworkType.FUTSAL_NIGHT,
    ),
    EventPhotoDraft(
      id = "preset_yoga",
      emoji = "\uD83E\uDDD8",
      gradientColors = listOf(Color(0xFFC27947), Color(0xFFE3A87C)),
      artwork = EventArtworkType.YOGA_SUNRISE,
    ),
    EventPhotoDraft(
      id = "preset_coffee",
      emoji = "\u2615",
      gradientColors = listOf(Color(0xFF7C4A2D), Color(0xFFB37A56)),
      artwork = EventArtworkType.COFFEE_DESIGN,
    ),
    EventPhotoDraft(
      id = "preset_boardgame",
      emoji = "\uD83C\uDFB2",
      gradientColors = listOf(Color(0xFF4F46E5), Color(0xFF818CF8)),
      artwork = EventArtworkType.BOARDGAME_CAFE,
    ),
    EventPhotoDraft(
      id = "preset_cycling",
      emoji = "\uD83D\uDEB4",
      gradientColors = listOf(Color(0xFF0D9488), Color(0xFF5EEAD4)),
      artwork = EventArtworkType.CYCLING_MORNING,
    ),
    EventPhotoDraft(
      id = "preset_hiking",
      emoji = "\uD83E\uDD7E",
      gradientColors = listOf(Color(0xFF3B6E4C), Color(0xFF6FA881)),
      artwork = EventArtworkType.HIKING_TRAIL,
    ),
  )

  val initialEvents: List<CreatorEventItem> = listOf(
    CreatorEventItem(
      id = "creator_event_esport_sparring",
      eventId = "esport_sparring",
      title = "Community E-Sport Sparring Night & Watch Party",
      dateLabel = "Jumat, 4 Des",
      memberCount = 24,
      maxMembers = 30,
      gradientColors = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
      emoji = "\uD83C\uDFAE",
      description = "Sparring seru dan nonton bareng bersama komunitas e-sport. Dapat air mineral gratis dan akses penuh ke fasilitas gym selama ajakan berlangsung.",
      category = EventCategory.COMMUNITY,
      benefits = listOf(
        "Air mineral gratis",
        "Jejak digital dengan kode QR",
        "Kenalan dengan komunitas",
        "Foto dokumentasi ajakan",
      ),
      scheduleFull = "Jumat, 4 Des 2026 · 19.00–21.00 WIB",
      location = "GBK Arena, Senayan",
      isFree = false,
      priceAmount = 50_000,
      photos = listOf(
        photoPresets[0].copy(id = "esport_1"),
        photoPresets[5].copy(id = "esport_2"),
        photoPresets[4].copy(id = "esport_3"),
      ),
      coverPhotoId = "esport_1",
      artwork = EventArtworkType.ESPORT,
    ),
  )
}

@Composable
fun CreatorActivityScreen(
  events: List<CreatorEventItem>,
  onCreateEventClick: () -> Unit,
  onEventClick: (CreatorEventItem) -> Unit = {},
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      AppPageHeader(
        title = stringResource(R.string.creator_activity_title),
        modifier = Modifier.statusBarsPadding(),
        trailingContent = {
          CircleIconButton(
            contentDescription = stringResource(R.string.cd_create_activity),
            onClick = onCreateEventClick,
            modifier = Modifier.testTag("creator_activity_create_button"),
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
      if (events.isEmpty()) {
        Box(
          modifier = Modifier
            .widthIn(max = DiajakTheme.sizes.maxContentWidth)
            .fillMaxSize()
            .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.creator_activity_empty),
            style = DiajakTheme.typography.body.copy(
              color = DiajakTheme.colors.textSecondary,
            ),
            textAlign = TextAlign.Center,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .widthIn(max = DiajakTheme.sizes.maxContentWidth)
            .fillMaxSize()
            .testTag("creator_activity_list"),
          contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
        ) {
          itemsIndexed(
            items = events,
            key = { _, event -> event.id },
          ) { index, event ->
            CreatorActivityEventRow(
              event = event,
              showBottomDivider = events.size > 1 && index < events.lastIndex,
              onClick = { onEventClick(event) },
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CreatorActivityEventRow(
  event: CreatorEventItem,
  showBottomDivider: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .softRowClickable(
          role = Role.Button,
          onClick = onClick,
        )
        .padding(vertical = 12.dp)
        .testTag("creator_activity_event_${event.id}"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(DiajakTheme.radius.badgeAndTileShape)
          .background(Brush.linearGradient(colors = event.gradientColors)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = event.emoji,
          style = DiajakTheme.typography.sectionTitle.copy(
            fontSize = 24.sp,
            lineHeight = 28.sp,
          ),
        )
      }

      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = event.title,
          style = DiajakTheme.typography.eventTitle.copy(
            fontSize = 16.sp,
            lineHeight = 20.sp,
          ),
          color = DiajakTheme.colors.textPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

        Text(
          text = stringResource(
            R.string.creator_activity_event_schedule_quota,
            event.dateLabel,
            event.memberCount,
            event.maxMembers,
          ),
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 18.sp,
          ),
          color = DiajakTheme.colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    if (showBottomDivider) {
      HorizontalDivider(
        thickness = DiajakTheme.sizes.hairline,
        color = DiajakTheme.colors.border,
      )
    }
  }
}

@Composable
fun CreatorCreateEventDialog(
  onDismiss: () -> Unit,
  onCreate: (title: String, dateLabel: String, maxMembers: Int) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var dateLabel by remember { mutableStateOf("Sabtu, 12 Des") }
  var quotaText by remember { mutableStateOf("20") }

  FlatModalBottomSheet(
    visible = true,
    title = stringResource(R.string.activity_create_dialog_title),
    onDismiss = onDismiss,
    sheetTestTag = "creator_create_event_sheet",
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(top = DiajakTheme.spacing.md),
      verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
    ) {
      CreatorDialogInputField(
        label = stringResource(R.string.activity_create_title_label),
        value = title,
        onValueChange = { title = it },
        testTag = "creator_create_title_input",
      )
      CreatorDialogInputField(
        label = stringResource(R.string.activity_create_datetime_label),
        value = dateLabel,
        onValueChange = { dateLabel = it },
        testTag = "creator_create_date_input",
      )
      CreatorDialogInputField(
        label = stringResource(R.string.creator_activity_create_quota_label),
        value = quotaText,
        onValueChange = { input -> quotaText = input.filter { it.isDigit() } },
        testTag = "creator_create_quota_input",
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
            .background(DiajakTheme.colors.surfaceSoft)
            .testTag("creator_create_cancel_button"),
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
                val cleanTitle = title.trim().ifEmpty { "Mabar Komunitas Akhir Pekan" }
                val cleanDate = dateLabel.trim().ifEmpty { "Sabtu, 12 Des" }
                val cleanQuota = quotaText.toIntOrNull()?.coerceIn(2, 500) ?: 20
                onCreate(cleanTitle, cleanDate, cleanQuota)
              },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary)
            .testTag("creator_create_confirm_button"),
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
private fun CreatorDialogInputField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  testTag: String,
) {
  val shape = RoundedCornerShape(DiajakTheme.radius.buttonAndField)
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = DiajakTheme.typography.caption,
      color = DiajakTheme.colors.textSecondary,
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
        modifier = Modifier
          .fillMaxWidth()
          .testTag(testTag),
      )
    }
  }
}
