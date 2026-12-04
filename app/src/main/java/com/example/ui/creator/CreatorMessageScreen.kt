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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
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
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.messages.ChatThread
import com.example.ui.theme.DiajakTheme

enum class CreatorMessageSegment(val id: String, val labelRes: Int) {
  GRUP("grup", R.string.message_segment_grup),
  ANGGOTA("anggota", R.string.creator_message_segment_anggota),
}

@Composable
fun CreatorMessageScreen(
  groupThreads: List<ChatThread>,
  memberThreads: List<ChatThread>,
  selectedSegment: CreatorMessageSegment = CreatorMessageSegment.GRUP,
  onSegmentSelected: (CreatorMessageSegment) -> Unit = {},
  onGroupThreadClick: (ChatThread) -> Unit = {},
  onMemberThreadClick: (ChatThread) -> Unit = {},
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
          .testTag("creator_message_thread_list"),
        contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
      ) {
        item(key = "creator_message_segment_row") {
          CreatorMessageSegmentRow(
            selectedSegment = selectedSegment,
            onSelectSegment = onSegmentSelected,
            modifier = Modifier
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
              .padding(top = DiajakTheme.spacing.xxs, bottom = DiajakTheme.spacing.sm),
          )
        }

        when (selectedSegment) {
          CreatorMessageSegment.GRUP -> {
            items(
              items = groupThreads,
              key = { it.id },
            ) { thread ->
              CreatorFlatThreadRow(
                title = thread.title,
                subtitle = thread.lastMessagePreview,
                gradientColors = thread.gradientColors,
                emoji = thread.emoji,
                initial = thread.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "G",
                isGroup = true,
                onClick = { onGroupThreadClick(thread) },
                testTag = "creator_message_group_row_${thread.id}",
              )
            }
          }

          CreatorMessageSegment.ANGGOTA -> {
            items(
              items = memberThreads,
              key = { it.id },
            ) { thread ->
              CreatorFlatThreadRow(
                title = thread.title,
                subtitle = thread.lastMessagePreview,
                gradientColors = thread.gradientColors,
                emoji = "",
                initial = thread.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                isGroup = false,
                onClick = { onMemberThreadClick(thread) },
                testTag = "creator_message_member_row_${thread.id}",
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CreatorMessageSegmentRow(
  selectedSegment: CreatorMessageSegment,
  onSelectSegment: (CreatorMessageSegment) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenChips),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CreatorMessageSegment.entries.forEach { segment ->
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
            if (isSelected) DiajakTheme.colors.darkPrimary else DiajakTheme.colors.background,
          )
          .then(
            if (isSelected) {
              Modifier
            } else {
              Modifier.border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape)
            },
          )
          .semantics { this.selected = isSelected }
          .padding(horizontal = 18.dp)
          .testTag("creator_message_segment_${segment.id}"),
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
private fun CreatorFlatThreadRow(
  title: String,
  subtitle: String,
  gradientColors: List<Color>,
  emoji: String,
  initial: String,
  isGroup: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val safeColors = if (gradientColors.size >= 2) {
    gradientColors
  } else {
    val single = gradientColors.firstOrNull() ?: Color(0xFF4A90E2)
    listOf(single, single)
  }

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
      Box(
        modifier = Modifier
          .size(DiajakTheme.sizes.avatarMedium)
          .clip(CircleShape)
          .background(Brush.linearGradient(colors = safeColors)),
        contentAlignment = Alignment.Center,
      ) {
        if (isGroup && emoji.isNotEmpty()) {
          Text(
            text = emoji,
            style = DiajakTheme.typography.sectionTitle.copy(
              fontSize = 20.sp,
              lineHeight = 24.sp,
            ),
          )
        } else {
          Text(
            text = initial,
            style = DiajakTheme.typography.eventTitle.copy(fontSize = 16.sp),
            color = Color.White,
            maxLines = 1,
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
          color = DiajakTheme.colors.textPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

        Text(
          text = subtitle,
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

    HorizontalDivider(
      modifier = Modifier.padding(horizontal = DiajakTheme.spacing.screenHorizontal),
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )
  }
}
