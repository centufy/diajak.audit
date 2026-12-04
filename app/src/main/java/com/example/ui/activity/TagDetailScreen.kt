package com.example.ui.activity

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.FlatModalBottomSheet
import com.example.ui.components.HangTagCard
import com.example.ui.components.softClickable
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.theme.DiajakTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TagDetailScreen(
  tagItem: ActivityTagItem,
  participantName: String,
  onBackClick: () -> Unit,
  onViewJejakClick: () -> Unit,
  modifier: Modifier = Modifier,
  quantity: Int = 1,
  onOpenGroupClick: (() -> Unit)? = null,
) {
  val detail = remember(tagItem.eventId) {
    DetailSampleRepository.getDetailForEvent(
      rawEventId = tagItem.eventId,
      favoriteIds = emptySet(),
    )
  }
  val event = detail.event
  val photoRes = remember(tagItem.photoRes, event.artwork) {
    tagItem.photoRes ?: DetailSampleRepository.drawableForArtwork(event.artwork)
  }

  val dateTitle = remember(tagItem.dateTimeLabel, detail.dateTitle) {
    tagItem.dateTimeLabel
      .substringBefore(" · ", detail.dateTitle)
      .trim()
      .ifEmpty { detail.dateTitle }
  }
  val timeSubtitle = remember(tagItem.eventId, tagItem.dateTimeLabel, detail.timeSubtitle) {
    if (tagItem.eventId == "esport_sparring") {
      detail.timeSubtitle
    } else {
      tagItem.dateTimeLabel
        .substringAfter(" · ", detail.timeSubtitle)
        .trim()
        .ifEmpty { detail.timeSubtitle }
    }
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

  val memberCount = remember(event.avatars, event.extraCount) {
    event.avatars.size + event.extraCount
  }

  var showGroupDialog by remember { mutableStateOf(false) }

  BackHandler(onBack = onBackClick)

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      bottomBar = {
        TagDetailBottomBar(
          onOpenGroupClick = {
            if (onOpenGroupClick != null) {
              onOpenGroupClick()
            } else {
              showGroupDialog = true
            }
          },
          onViewJejakClick = onViewJejakClick,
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
            .padding(
              top = DiajakTheme.spacing.lg,
              start = DiajakTheme.spacing.screenHorizontal,
              end = DiajakTheme.spacing.screenHorizontal,
              bottom = DiajakTheme.spacing.screenBottom,
            )
            .testTag("tag_detail_scroll"),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          HangTagCard(
            title = tagItem.title,
            dateTitle = dateTitle,
            timeSubtitle = timeSubtitle,
            participantName = participantName,
            totalPriceLabel = totalPriceLabel,
            location = tagItem.location,
            bookingCode = tagItem.bookingCode,
            photoRes = photoRes,
            gradientColors = tagItem.gradientColors,
            emoji = tagItem.emoji,
            mediaHeight = 210.dp,
            cardTestTag = "tag_detail_card",
          )

          Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = stringResource(R.string.tag_detail_instant_confirmation),
              style = DiajakTheme.typography.statusGreenLabel.copy(
                fontSize = 14.sp,
                lineHeight = 18.sp,
              ),
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(DiajakTheme.spacing.xs))

            Text(
              text = stringResource(R.string.tag_detail_members_hint, memberCount),
              style = DiajakTheme.typography.caption.copy(
                fontSize = 14.sp,
                lineHeight = 20.sp,
              ),
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }

    FlatModalBottomSheet(
      visible = showGroupDialog,
      title = "Grup ${detail.creatorName}",
      onDismiss = { showGroupDialog = false },
      sheetTestTag = "tag_detail_group_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
      ) {
        Text(
          text = "Kamu sudah tergabung bersama $memberCount anggota di grup \"${tagItem.title}\". Tunjukkan kode ${tagItem.bookingCode} saat check-in di ${tagItem.location}.",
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
            text = stringResource(R.string.activity_tag_close_button),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun TagDetailBottomBar(
  onOpenGroupClick: () -> Unit,
  onViewJejakClick: () -> Unit,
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
            .testTag("tag_detail_open_group_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.success_open_group_button),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
            maxLines = 1,
          )
        }

        // Right Button: "Lihat jejak"
        Box(
          modifier = Modifier
            .weight(1f)
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = onViewJejakClick,
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(accentGradient)
            .testTag("tag_detail_view_jejak_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.tag_detail_view_jejak_button),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onAccent,
            maxLines = 1,
          )
        }
      }
    }
  }
}
