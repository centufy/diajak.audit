package com.example.ui.creator

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.detail.RatingStarIcon
import com.example.ui.map.CloseXIcon
import com.example.ui.profile.GearOutlineIcon
import com.example.ui.theme.DiajakTheme

@Immutable
data class CreatorTraceReviewItem(
  val id: String,
  val authorName: String,
  val authorInitial: String,
  val avatarColor: Color,
  val city: String,
  val rating: Int,
  val dateLabel: String,
  val previewComment: String,
  val fullComment: String,
  val isExpandable: Boolean = false,
)

object CreatorTraceSampleData {
  val initialReviews: List<CreatorTraceReviewItem> = listOf(
    CreatorTraceReviewItem(
      id = "rev_bagas",
      authorName = "Bagas",
      authorInitial = "B",
      avatarColor = Color(0xFF4A90E2),
      city = "Surabaya",
      rating = 4,
      dateLabel = "September 2026",
      previewComment = "Overall bagus. Sedikit antre di awal, tapi setelah itu lancar. Kualitas ajakan sepadan dengan harganya dan dokumentasinya juga rapi.",
      fullComment = "Overall bagus. Sedikit antre di awal, tapi setelah itu lancar. Kualitas ajakan sepadan dengan harganya dan dokumentasinya juga rapi. Panitia sangat membantu dan suasana komunitasnya ramah untuk peserta baru.",
      isExpandable = true,
    ),
    CreatorTraceReviewItem(
      id = "rev_nadia",
      authorName = "Nadia",
      authorInitial = "N",
      avatarColor = Color(0xFFE07A5F),
      city = "Semarang",
      rating = 5,
      dateLabel = "Agustus 2026",
      previewComment = "Suasananya hangat, banyak orang baru yang seru diajak ngobrol. Fasilitasnya lengkap dan kreator selalu mengecek kondisi diajak. Recommended untuk yang mau cari komunitas baru dan kegiatan akhir pekan yang positif.",
      fullComment = "Suasananya hangat, banyak orang baru yang seru diajak ngobrol. Fasilitasnya lengkap dan kreator selalu mengecek kondisi diajak. Recommended untuk yang mau cari komunitas baru dan kegiatan akhir pekan yang positif.",
      isExpandable = true,
    ),
    CreatorTraceReviewItem(
      id = "rev_fajar",
      authorName = "Fajar",
      authorInitial = "F",
      avatarColor = Color(0xFF4A90E2),
      city = "Malang",
      rating = 5,
      dateLabel = "Agustus 2026",
      previewComment = "Informasinya jelas dan e-tiket QR-nya praktis.",
      fullComment = "Informasinya jelas dan e-tiket QR-nya praktis.",
      isExpandable = false,
    ),
  )
}

@Composable
fun CreatorTraceScreen(
  reviews: List<CreatorTraceReviewItem> = CreatorTraceSampleData.initialReviews,
  replies: Map<String, String> = emptyMap(),
  onSendReply: (reviewId: String, replyText: String) -> Unit = { _, _ -> },
  onReviewerClick: (CreatorTraceReviewItem) -> Unit = {},
  onSettingsClick: () -> Unit = {},
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  var expandedReviewIds by rememberSaveable { mutableStateOf(emptySet<String>()) }
  var activeReplyTargetId by rememberSaveable { mutableStateOf<String?>(null) }
  var replyInput by rememberSaveable { mutableStateOf("") }
  var showReplyError by rememberSaveable { mutableStateOf(false) }

  val activeReplyTarget = remember(activeReplyTargetId, reviews) {
    activeReplyTargetId?.let { targetId ->
      reviews.firstOrNull { it.id == targetId }
    }
  }
  var latestReplyTarget by remember { mutableStateOf<CreatorTraceReviewItem?>(null) }
  if (activeReplyTarget != null) {
    latestReplyTarget = activeReplyTarget
  }

  val dismissReplySheet: () -> Unit = {
    focusManager.clearFocus()
    keyboardController?.hide()
    activeReplyTargetId = null
    showReplyError = false
  }

  BackHandler(enabled = activeReplyTarget != null) {
    dismissReplySheet()
  }

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      topBar = {
        AppPageHeader(
          title = stringResource(R.string.creator_nav_traces),
          modifier = Modifier.statusBarsPadding(),
          trailingContent = {
            CircleIconButton(
              onClick = onSettingsClick,
              contentDescription = stringResource(R.string.cd_creator_settings),
              modifier = Modifier.testTag("creator_trace_settings_button"),
            ) {
              GearOutlineIcon(
                tint = DiajakTheme.colors.textPrimary,
                size = 20.dp,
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
      ) {
        LazyColumn(
          modifier = Modifier
            .widthIn(max = DiajakTheme.sizes.maxContentWidth)
            .fillMaxSize()
            .align(Alignment.TopCenter)
            .testTag("creator_trace_list"),
          contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
        ) {
          item(key = "creator_trace_latest_header") {
            Text(
              text = stringResource(R.string.creator_trace_latest_title),
              style = DiajakTheme.typography.profileNameSuccessTitle.copy(
                letterSpacing = (-0.3).sp,
              ),
              color = DiajakTheme.colors.textPrimary,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
                .padding(bottom = DiajakTheme.spacing.md)
                .testTag("creator_trace_latest_header"),
            )
          }

          itemsIndexed(
            items = reviews,
            key = { _, item -> item.id },
          ) { index, review ->
            val isExpanded = review.id in expandedReviewIds
            val creatorReply = replies[review.id]

            CreatorTraceReviewBlock(
              review = review,
              expanded = isExpanded,
              creatorReply = creatorReply,
              onAvatarClick = { onReviewerClick(review) },
              onToggleExpand = {
                expandedReviewIds = if (isExpanded) {
                  expandedReviewIds - review.id
                } else {
                  expandedReviewIds + review.id
                }
              },
              onReplyClick = {
                replyInput = creatorReply.orEmpty()
                showReplyError = false
                activeReplyTargetId = review.id
              },
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            )

            if (index < reviews.lastIndex) {
              Spacer(modifier = Modifier.height(20.dp))
              HorizontalDivider(
                modifier = Modifier.padding(horizontal = DiajakTheme.spacing.screenHorizontal),
                thickness = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
              )
              Spacer(modifier = Modifier.height(20.dp))
            }
          }
        }
      }
    }

    AnimatedVisibility(
      visible = activeReplyTarget != null,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(DiajakTheme.colors.scrim)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = dismissReplySheet,
          ),
      )
    }

    AnimatedVisibility(
      visible = activeReplyTarget != null,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      val sheetTarget = latestReplyTarget
      if (sheetTarget != null) {
        CreatorTraceReplyBottomSheetContent(
          reviewerName = sheetTarget.authorName,
          replyText = replyInput,
          showValidationError = showReplyError,
          onReplyTextChange = { updated ->
            replyInput = updated
            if (showReplyError && updated.isNotBlank()) {
              showReplyError = false
            }
          },
          onDismiss = dismissReplySheet,
          onSendReply = {
            val cleaned = replyInput.trim()
            if (cleaned.isEmpty()) {
              showReplyError = true
            } else {
              onSendReply(sheetTarget.id, cleaned)
              dismissReplySheet()
            }
          },
        )
      }
    }
  }
}

@Composable
private fun CreatorTraceReviewBlock(
  review: CreatorTraceReviewItem,
  expanded: Boolean,
  creatorReply: String?,
  onAvatarClick: () -> Unit,
  onToggleExpand: () -> Unit,
  onReplyClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val emptyStarTint = if (DiajakTheme.colors.isLight) {
    Color(0xFFD0D0D0)
  } else {
    Color(0xFF4A4A4A)
  }

  Column(
    modifier = modifier.testTag("creator_trace_item_${review.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .softRowClickable(
          role = Role.Button,
          onClick = onAvatarClick,
        )
        .testTag("creator_trace_reviewer_${review.id}"),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(review.avatarColor)
          .testTag("creator_trace_avatar_${review.id}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = review.authorInitial,
          style = DiajakTheme.typography.eventTitle,
          color = Color.White,
        )
      }

      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

      Column {
        Text(
          text = review.authorName,
          style = DiajakTheme.typography.eventTitleSmall,
          color = DiajakTheme.colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = review.city,
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 18.sp,
          ),
          color = DiajakTheme.colors.textSecondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
      Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (star in 1..5) {
          RatingStarIcon(
            tint = if (star <= review.rating) DiajakTheme.colors.textPrimary else emptyStarTint,
            size = 15.dp,
          )
        }
      }
      Text(
        text = " · ${review.dateLabel}",
        style = DiajakTheme.typography.body.copy(
          fontSize = 14.sp,
          lineHeight = 18.sp,
        ),
        color = DiajakTheme.colors.textSecondary,
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = if (expanded) review.fullComment else review.previewComment,
      style = DiajakTheme.typography.body.copy(lineHeight = 22.sp),
      color = DiajakTheme.colors.textPrimary,
      maxLines = if (expanded) Int.MAX_VALUE else 4,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.testTag("creator_trace_comment_${review.id}"),
    )

    if (review.isExpandable) {
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = stringResource(
          if (expanded) R.string.detail_show_less else R.string.detail_show_more,
        ),
        style = DiajakTheme.typography.body.copy(
          fontWeight = FontWeight.SemiBold,
          textDecoration = TextDecoration.Underline,
        ),
        color = DiajakTheme.colors.textPrimary,
        modifier = Modifier
          .softClickable(
            role = Role.Button,
            onClick = onToggleExpand,
          )
          .testTag("creator_trace_toggle_expand_${review.id}"),
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    if (!creatorReply.isNullOrBlank()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(DiajakTheme.radius.buttonAndFieldShape)
          .background(DiajakTheme.colors.surfaceSoft)
          .padding(14.dp)
          .testTag("creator_trace_reply_box_${review.id}"),
      ) {
        Text(
          text = stringResource(R.string.creator_trace_creator_reply_label),
          style = DiajakTheme.typography.caption.copy(fontWeight = FontWeight.Bold),
          color = DiajakTheme.colors.textSecondary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = creatorReply,
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
          ),
          color = DiajakTheme.colors.textPrimary,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .softClickable(
          role = Role.Button,
          onClick = onReplyClick,
        )
        .clip(DiajakTheme.radius.buttonAndFieldShape)
        .background(DiajakTheme.colors.surfaceSoft)
        .testTag("creator_trace_reply_button_${review.id}"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = stringResource(
          if (creatorReply.isNullOrBlank()) {
            R.string.creator_trace_reply_button
          } else {
            R.string.creator_trace_edit_reply_button
          },
        ),
        style = DiajakTheme.typography.changeButtonLabel,
        color = DiajakTheme.colors.textPrimary,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun CreatorTraceReplyBottomSheetContent(
  reviewerName: String,
  replyText: String,
  showValidationError: Boolean,
  onReplyTextChange: (String) -> Unit,
  onDismiss: () -> Unit,
  onSendReply: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = DiajakTheme.radius.bottomSheetShape,
    color = DiajakTheme.colors.background,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    modifier = modifier
      .widthIn(max = DiajakTheme.sizes.maxContentWidth)
      .fillMaxWidth()
      .pointerInput(Unit) { detectTapGestures { } }
      .testTag("creator_trace_reply_bottom_sheet"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .imePadding()
        .padding(bottom = DiajakTheme.spacing.screenBottom),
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
          text = stringResource(R.string.creator_trace_reply_sheet_title, reviewerName),
          style = DiajakTheme.typography.sectionTitle.copy(
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 26.sp,
          ),
          color = DiajakTheme.colors.textPrimary,
          modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

        CircleIconButton(
          contentDescription = stringResource(R.string.cd_close_reply_sheet),
          onClick = onDismiss,
          backgroundColor = DiajakTheme.colors.surfaceSoft,
          modifier = Modifier.testTag("creator_trace_reply_close_button"),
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

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
      ) {
        val borderColor = if (showValidationError) {
          DiajakTheme.colors.accent
        } else {
          DiajakTheme.colors.border
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 110.dp)
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.background)
            .border(DiajakTheme.sizes.hairline, borderColor, DiajakTheme.radius.buttonAndFieldShape)
            .padding(14.dp)
            .testTag("creator_trace_reply_input_box"),
        ) {
          BasicTextField(
            value = replyText,
            onValueChange = onReplyTextChange,
            textStyle = DiajakTheme.typography.body,
            cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 82.dp)
              .testTag("creator_trace_reply_text_field"),
            decorationBox = { innerTextField ->
              Box(modifier = Modifier.fillMaxWidth()) {
                if (replyText.isEmpty()) {
                  Text(
                    text = stringResource(R.string.creator_trace_reply_placeholder),
                    style = DiajakTheme.typography.body,
                    color = DiajakTheme.colors.textSecondary,
                  )
                }
                innerTextField()
              }
            },
          )
        }

        if (showValidationError) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.creator_trace_reply_empty_error),
            style = DiajakTheme.typography.caption.copy(fontWeight = FontWeight.SemiBold),
            color = DiajakTheme.colors.accent,
            modifier = Modifier.testTag("creator_trace_reply_error_text"),
          )
        }

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = onSendReply,
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.accent)
            .testTag("creator_trace_send_reply_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.creator_trace_send_reply_button),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onAccent,
            maxLines = 1,
          )
        }
      }
    }
  }
}
