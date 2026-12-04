package com.example.ui.messages

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CircleIconButton
import com.example.ui.components.SendOutlineIcon
import com.example.ui.components.softClickable
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme

@Composable
fun ChatRoomScreen(
  thread: ChatThread,
  onBackClick: () -> Unit,
  onSendMessage: (String) -> Unit,
  onHeaderAvatarClick: (ChatThread) -> Unit = {},
  onSenderAvatarClick: (ChatMessage) -> Unit = {},
  preferEmojiAvatar: Boolean = false,
  modifier: Modifier = Modifier,
) {
  var messageInput by remember(thread.id) { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(thread.messages.size) {
    if (thread.messages.isNotEmpty()) {
      listState.animateScrollToItem(thread.messages.lastIndex)
    }
  }

  BackHandler(onBack = onBackClick)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      ChatRoomTopBar(
        thread = thread,
        preferEmojiAvatar = preferEmojiAvatar,
        onBackClick = onBackClick,
        onAvatarClick = { onHeaderAvatarClick(thread) },
      )
    },
    bottomBar = {
      ChatRoomInputBar(
        value = messageInput,
        onValueChange = { messageInput = it },
        onSendClick = {
          val trimmed = messageInput.trim()
          if (trimmed.isNotEmpty()) {
            onSendMessage(trimmed)
            messageInput = ""
          }
        },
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
      BoxWithConstraints(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxSize(),
      ) {
        val maxBubbleWidth = maxWidth * 0.78f

        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .testTag("chat_room_message_list"),
          contentPadding = PaddingValues(
            horizontal = DiajakTheme.spacing.screenHorizontal,
            vertical = DiajakTheme.spacing.sm,
          ),
        ) {
          itemsIndexed(
            items = thread.messages,
            key = { _, msg -> msg.id },
          ) { index, msg ->
            val prev = thread.messages.getOrNull(index - 1)
            val next = thread.messages.getOrNull(index + 1)
            val isSameSenderAsPrev = prev != null && prev.senderId == msg.senderId && prev.isSelf == msg.isSelf
            val isSameSenderAsNext = next != null && next.senderId == msg.senderId && next.isSelf == msg.isSelf

            val topSpacing = when {
              index == 0 -> 0.dp
              isSameSenderAsPrev -> DiajakTheme.spacing.xs
              else -> DiajakTheme.spacing.md
            }

            if (topSpacing > 0.dp) {
              Spacer(modifier = Modifier.height(topSpacing))
            }

            if (msg.isSelf) {
              SelfMessageBubbleRow(
                text = msg.text,
                maxBubbleWidth = maxBubbleWidth,
              )
            } else {
              OtherMessageBubbleRow(
                message = msg,
                showSenderLabel = thread.showSenderLabels && !isSameSenderAsPrev,
                showAvatar = !isSameSenderAsNext,
                maxBubbleWidth = maxBubbleWidth,
                onAvatarClick = { onSenderAvatarClick(msg) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ChatRoomTopBar(
  thread: ChatThread,
  preferEmojiAvatar: Boolean,
  onBackClick: () -> Unit,
  onAvatarClick: () -> Unit,
) {
  val subtitleText = when {
    thread.subtitleType.isNotBlank() && thread.subtitleType != "Grup" && thread.subtitleType != "Kreator" -> {
      thread.subtitleType
    }
    thread.segment == MessageSegment.KREATOR -> stringResource(R.string.chat_subtitle_creator)
    else -> stringResource(R.string.chat_subtitle_group)
  }

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .statusBarsPadding(),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier
        .widthIn(max = DiajakTheme.sizes.maxContentWidth)
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(
          top = DiajakTheme.spacing.screenTop,
          bottom = DiajakTheme.spacing.sm,
        ),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CircleIconButton(
        contentDescription = stringResource(R.string.cd_back),
        onClick = onBackClick,
        modifier = Modifier.testTag("chat_room_back_button"),
      ) {
        BackChevronIcon(
          tint = DiajakTheme.colors.textPrimary,
          size = DiajakTheme.sizes.searchAndChipIconSize,
        )
      }

      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

      // 40dp Group / User Avatar
      val isOneOnOne = thread.subtitleType != "Grup"
      Box(
        modifier = Modifier
          .size(DiajakTheme.sizes.avatarMedium)
          .clip(CircleShape)
          .background(Brush.linearGradient(colors = thread.gradientColors))
          .then(
            if (isOneOnOne) {
              Modifier
                .softClickable(
                  role = Role.Button,
                  onClick = onAvatarClick,
                )
                .testTag("chat_room_header_avatar")
            } else {
              Modifier
            }
          ),
        contentAlignment = Alignment.Center,
      ) {
        if (thread.photoRes != null && !(preferEmojiAvatar && thread.emoji.isNotEmpty())) {
          Image(
            painter = painterResource(id = thread.photoRes),
            contentDescription = thread.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else if (thread.emoji.isNotEmpty()) {
          Text(
            text = thread.emoji,
            fontSize = 20.sp,
          )
        } else {
          Text(
            text = thread.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "D",
            style = DiajakTheme.typography.eventTitle.copy(fontSize = 16.sp),
            color = DiajakTheme.colors.onMedia,
          )
        }
      }

      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = thread.title,
          style = DiajakTheme.typography.eventTitle,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitleText,
          style = DiajakTheme.typography.caption.copy(
            lineHeight = if (thread.subtitleMaxLines > 1) 17.sp else DiajakTheme.typography.caption.lineHeight,
          ),
          maxLines = thread.subtitleMaxLines,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun OtherMessageBubbleRow(
  message: ChatMessage,
  showSenderLabel: Boolean,
  showAvatar: Boolean,
  maxBubbleWidth: Dp,
  onAvatarClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    if (showSenderLabel) {
      Row(
        modifier = Modifier.padding(start = 32.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = message.senderName,
          style = DiajakTheme.typography.caption,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (message.isCreator) {
          Text(
            text = " ${stringResource(R.string.chat_creator_badge)}",
            style = DiajakTheme.typography.caption.copy(fontWeight = FontWeight.SemiBold),
            color = DiajakTheme.colors.accent,
            maxLines = 1,
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Bottom,
    ) {
      Box(
        modifier = Modifier.width(DiajakTheme.sizes.avatarSmall),
        contentAlignment = Alignment.Center,
      ) {
        if (showAvatar) {
          Box(
            modifier = Modifier
              .size(DiajakTheme.sizes.avatarSmall)
              .clip(CircleShape)
              .background(message.avatarColor)
              .softClickable(
                role = Role.Button,
                onClick = onAvatarClick,
              )
              .testTag("chat_sender_avatar_${message.senderId}"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = message.senderInitial,
              style = DiajakTheme.typography.stackedAvatarCount.copy(
                fontSize = 12.sp,
                letterSpacing = 0.sp,
              ),
              color = DiajakTheme.colors.onMedia,
              maxLines = 1,
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(DiajakTheme.spacing.xs))

      Box(
        modifier = Modifier
          .widthIn(max = maxBubbleWidth)
          .clip(DiajakTheme.radius.largeCardShape)
          .background(DiajakTheme.colors.surfaceSoft)
          .padding(
            horizontal = DiajakTheme.spacing.md,
            vertical = DiajakTheme.spacing.sm,
          ),
      ) {
        Text(
          text = message.text,
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textPrimary,
        )
      }
    }
  }
}

@Composable
private fun SelfMessageBubbleRow(
  text: String,
  maxBubbleWidth: Dp,
) {
  Box(
    modifier = Modifier.fillMaxWidth(),
    contentAlignment = Alignment.CenterEnd,
  ) {
    Box(
      modifier = Modifier
        .widthIn(max = maxBubbleWidth)
        .clip(DiajakTheme.radius.largeCardShape)
        .background(DiajakTheme.colors.accent)
        .padding(
          horizontal = DiajakTheme.spacing.md,
          vertical = DiajakTheme.spacing.sm,
        ),
    ) {
      Text(
        text = text,
        style = DiajakTheme.typography.body,
        color = DiajakTheme.colors.onAccent,
      )
    }
  }
}

@Composable
private fun ChatRoomInputBar(
  value: String,
  onValueChange: (String) -> Unit,
  onSendClick: () -> Unit,
) {
  val sendDescription = stringResource(R.string.cd_send_message)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .navigationBarsPadding()
      .imePadding(),
  ) {
    HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .padding(
            horizontal = DiajakTheme.spacing.screenHorizontal,
            vertical = DiajakTheme.spacing.sm,
          ),
        horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = DiajakTheme.sizes.searchBarHeight)
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.background)
            .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, DiajakTheme.radius.buttonAndFieldShape)
            .padding(horizontal = DiajakTheme.spacing.md, vertical = 12.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = DiajakTheme.typography.body,
            cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
            maxLines = 4,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("chat_room_input_field"),
            decorationBox = { innerTextField ->
              Box(modifier = Modifier.fillMaxWidth()) {
                if (value.isEmpty()) {
                  Text(
                    text = stringResource(R.string.chat_input_placeholder),
                    style = DiajakTheme.typography.body,
                    color = DiajakTheme.colors.textSecondary,
                  )
                }
                innerTextField()
              }
            },
          )
        }

        Box(
          modifier = Modifier
            .size(DiajakTheme.sizes.searchBarHeight)
            .softClickable(
              role = Role.Button,
              onClick = onSendClick,
            )
            .clip(CircleShape)
            .background(DiajakTheme.colors.accent)
            .semantics { contentDescription = sendDescription }
            .testTag("chat_room_send_button"),
          contentAlignment = Alignment.Center,
        ) {
          SendOutlineIcon(
            tint = DiajakTheme.colors.onAccent,
            size = 22.dp,
          )
        }
      }
    }
  }
}
