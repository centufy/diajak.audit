package com.example.ui.messages

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.theme.DiajakTheme

@Composable
fun MessageScreen(
  groupThreads: List<ChatThread>,
  creatorThreads: List<ChatThread>,
  notifications: List<NotificationThreadItem>,
  selectedSegment: MessageSegment = MessageSegment.GRUP,
  onSegmentSelected: (MessageSegment) -> Unit = {},
  onThreadClick: (ChatThread) -> Unit = {},
  onNotificationClick: (NotificationThreadItem) -> Unit = {},
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      AppPageHeader(
        title = stringResource(R.string.message_title),
        modifier = Modifier.statusBarsPadding(),
        bottomPadding = 12.dp,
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
          .testTag("message_thread_list"),
        contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
      ) {
        item(key = "message_segment_row") {
          MessageSegmentFilterRow(
            selectedSegment = selectedSegment,
            onSelectSegment = onSegmentSelected,
            modifier = Modifier
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
              .padding(top = DiajakTheme.spacing.xxs, bottom = DiajakTheme.spacing.sm),
          )
        }

        when (selectedSegment) {
          MessageSegment.GRUP -> {
            items(
              items = groupThreads,
              key = { it.id },
            ) { thread ->
              FlatThreadRow(
                title = thread.title,
                subtitle = thread.lastMessagePreview,
                gradientColors = thread.gradientColors,
                photoRes = thread.photoRes,
                emoji = thread.emoji,
                onClick = { onThreadClick(thread) },
                testTag = "message_group_row_${thread.id}",
              )
            }
          }

          MessageSegment.KREATOR -> {
            items(
              items = creatorThreads,
              key = { it.id },
            ) { thread ->
              FlatThreadRow(
                title = thread.title,
                subtitle = thread.lastMessagePreview,
                gradientColors = thread.gradientColors,
                photoRes = thread.photoRes,
                emoji = thread.emoji,
                onClick = { onThreadClick(thread) },
                testTag = "message_creator_row_${thread.id}",
              )
            }
          }

          MessageSegment.NOTIFIKASI -> {
            items(
              items = notifications,
              key = { it.id },
            ) { item ->
              FlatThreadRow(
                title = item.title,
                subtitle = item.message,
                gradientColors = item.gradientColors,
                photoRes = item.photoRes,
                emoji = item.emoji,
                onClick = { onNotificationClick(item) },
                testTag = "message_notif_row_${item.id}",
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MessageSegmentFilterRow(
  selectedSegment: MessageSegment,
  onSelectSegment: (MessageSegment) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenChips),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    MessageSegment.entries.forEach { segment ->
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
          .testTag("message_segment_${segment.id}"),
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
private fun FlatThreadRow(
  title: String,
  subtitle: String,
  gradientColors: List<androidx.compose.ui.graphics.Color>,
  photoRes: Int?,
  emoji: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .softRowClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          horizontal = DiajakTheme.spacing.screenHorizontal,
          vertical = 12.dp,
        ),
      horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // 40dp Circle Avatar
      Box(
        modifier = Modifier
          .size(DiajakTheme.sizes.avatarMedium)
          .clip(CircleShape)
          .background(Brush.linearGradient(colors = gradientColors)),
        contentAlignment = Alignment.Center,
      ) {
        if (photoRes != null) {
          Image(
            painter = painterResource(id = photoRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else if (emoji.isNotEmpty()) {
          Text(
            text = emoji,
            fontSize = 20.sp,
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

        Text(
          text = subtitle,
          style = DiajakTheme.typography.caption.copy(
            fontSize = 14.sp,
            lineHeight = 18.sp,
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    HorizontalDivider(
      modifier = Modifier.padding(horizontal = DiajakTheme.spacing.screenHorizontal),
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )
  }
}
