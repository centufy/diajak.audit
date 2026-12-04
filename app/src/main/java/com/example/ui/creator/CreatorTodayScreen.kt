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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.theme.DiajakTheme
import kotlinx.coroutines.launch

@Immutable
data class CreatorPendingRequest(
  val id: String,
  val userId: String,
  val name: String,
  val initial: String,
  val avatarColor: Color,
  val eventId: String,
  val eventTitle: String,
)

object CreatorSampleData {
  val initialPendingRequests: List<CreatorPendingRequest> = listOf(
    CreatorPendingRequest(
      id = "req_rina",
      userId = "member_rina",
      name = "Rina",
      initial = "R",
      avatarColor = Color(0xFF4A90E2),
      eventId = "esport_sparring",
      eventTitle = "Community E-Sport Sparring Night & Watch Party",
    ),
    CreatorPendingRequest(
      id = "req_dimas",
      userId = "member_dimas",
      name = "Dimas",
      initial = "D",
      avatarColor = Color(0xFF5CA974),
      eventId = "esport_sparring",
      eventTitle = "Community E-Sport Sparring Night & Watch Party",
    ),
  )
}

@Composable
fun CreatorTodayScreen(
  pendingRequests: List<CreatorPendingRequest>,
  memberCount: Int = 24,
  activeEventCount: Int = 1,
  upcomingEvents: List<CreatorEventItem> = CreatorEventSampleData.initialEvents,
  onApproveRequest: (CreatorPendingRequest) -> Unit = {},
  onRejectRequest: (CreatorPendingRequest) -> Unit = {},
  onApplicantClick: (CreatorPendingRequest) -> Unit = {},
  onEventClick: (String) -> Unit = {},
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { data ->
        Snackbar(
          containerColor = DiajakTheme.colors.darkPrimary,
          contentColor = DiajakTheme.colors.onDarkPrimary,
          shape = DiajakTheme.radius.buttonAndFieldShape,
        ) {
          Text(
            text = data.visuals.message,
            style = DiajakTheme.typography.body.copy(
              color = DiajakTheme.colors.onDarkPrimary,
            ),
          )
        }
      }
    },
    topBar = {
      AppPageHeader(
        title = stringResource(R.string.creator_today_title),
        modifier = Modifier.statusBarsPadding(),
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
          .testTag("creator_today_list"),
        contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
      ) {
        item(key = "creator_today_stats_card") {
          CreatorStatsSummaryCard(
            pendingCount = pendingRequests.size,
            memberCount = memberCount,
            activeEventCount = activeEventCount,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          )
        }

        item(key = "creator_today_action_required_header") {
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.xl))
          CreatorSectionHeader(
            title = stringResource(R.string.creator_today_action_required),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          )
        }

        if (pendingRequests.isEmpty()) {
          item(key = "creator_today_empty_requests") {
            Text(
              text = stringResource(R.string.creator_today_all_reviewed),
              style = DiajakTheme.typography.body.copy(
                fontSize = 14.sp,
                lineHeight = 20.sp,
              ),
              color = DiajakTheme.colors.textSecondary,
              modifier = Modifier
                .fillMaxWidth()
                .padding(
                  horizontal = DiajakTheme.spacing.screenHorizontal,
                  vertical = 14.dp,
                )
                .testTag("creator_today_empty_requests"),
            )
          }
        } else {
          itemsIndexed(
            items = pendingRequests,
            key = { _, request -> request.id },
          ) { index, request ->
            val approvedMessage = stringResource(R.string.creator_today_approved_feedback, request.name)
            val rejectedMessage = stringResource(R.string.creator_today_rejected_feedback, request.name)

            CreatorPendingRequestRow(
              request = request,
              showBottomDivider = index < pendingRequests.lastIndex,
              onApplicantClick = { onApplicantClick(request) },
              onApproveClick = {
                onApproveRequest(request)
                coroutineScope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  snackbarHostState.showSnackbar(approvedMessage)
                }
              },
              onRejectClick = {
                onRejectRequest(request)
                coroutineScope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  snackbarHostState.showSnackbar(rejectedMessage)
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            )
          }
        }

        item(key = "creator_today_upcoming_header") {
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.xl))
          CreatorSectionHeader(
            title = stringResource(R.string.creator_today_upcoming_title),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          )
        }

        itemsIndexed(
          items = upcomingEvents,
          key = { _, event -> "creator_today_upcoming_${event.id}" },
        ) { index, event ->
          val displayMemberCount = if (event.id == "creator_event_esport_sparring") {
            memberCount
          } else {
            event.memberCount
          }
          CreatorUpcomingEventRow(
            title = event.title,
            scheduleQuotaLabel = stringResource(
              R.string.creator_activity_event_schedule_quota,
              event.dateLabel,
              displayMemberCount,
              event.maxMembers,
            ),
            gradientColors = event.gradientColors,
            emoji = event.emoji,
            showBottomDivider = upcomingEvents.size > 1 && index < upcomingEvents.lastIndex,
            onClick = { onEventClick(event.eventId) },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          )
        }
      }
    }
  }
}

@Composable
private fun CreatorStatsSummaryCard(
  pendingCount: Int,
  memberCount: Int,
  activeEventCount: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .clip(DiajakTheme.radius.largeCardShape)
      .background(DiajakTheme.colors.background)
      .border(
        width = DiajakTheme.sizes.hairline,
        color = DiajakTheme.colors.border,
        shape = DiajakTheme.radius.largeCardShape,
      )
      .padding(vertical = 16.dp)
      .testTag("creator_today_stats_card"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CreatorStatColumn(
      value = pendingCount.toString(),
      label = stringResource(R.string.creator_stat_pending_label),
      testTag = "creator_stat_pending",
      modifier = Modifier.weight(1f),
    )

    Box(
      modifier = Modifier
        .width(DiajakTheme.sizes.hairline)
        .height(36.dp)
        .background(DiajakTheme.colors.border),
    )

    CreatorStatColumn(
      value = memberCount.toString(),
      label = stringResource(R.string.creator_stat_members_label),
      testTag = "creator_stat_members",
      modifier = Modifier.weight(1f),
    )

    Box(
      modifier = Modifier
        .width(DiajakTheme.sizes.hairline)
        .height(36.dp)
        .background(DiajakTheme.colors.border),
    )

    CreatorStatColumn(
      value = activeEventCount.toString(),
      label = stringResource(R.string.creator_stat_events_label),
      testTag = "creator_stat_events",
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun CreatorStatColumn(
  value: String,
  label: String,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Text(
      text = value,
      style = DiajakTheme.typography.profileNameSuccessTitle.copy(
        letterSpacing = 0.sp,
        lineHeight = 24.sp,
      ),
      color = DiajakTheme.colors.textPrimary,
      textAlign = TextAlign.Center,
      maxLines = 1,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = DiajakTheme.typography.caption,
      color = DiajakTheme.colors.textSecondary,
      textAlign = TextAlign.Center,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun CreatorSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Text(
      text = title,
      style = DiajakTheme.typography.profileNameSuccessTitle.copy(
        letterSpacing = (-0.3).sp,
      ),
      color = DiajakTheme.colors.textPrimary,
    )
    Spacer(modifier = Modifier.height(DiajakTheme.spacing.sm))
    HorizontalDivider(
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )
  }
}

@Composable
private fun CreatorPendingRequestRow(
  request: CreatorPendingRequest,
  showBottomDivider: Boolean,
  onApplicantClick: () -> Unit,
  onApproveClick: () -> Unit,
  onRejectClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier
          .weight(1f)
          .softRowClickable(
            role = Role.Button,
            onClick = onApplicantClick,
          )
          .testTag("creator_today_applicant_${request.id}"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(request.avatarColor)
            .testTag("creator_today_avatar_${request.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = request.initial,
            style = DiajakTheme.typography.eventTitle,
            color = Color.White,
          )
        }

        Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = request.name,
            style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
            color = DiajakTheme.colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = request.eventTitle,
            style = DiajakTheme.typography.caption.copy(lineHeight = 18.sp),
            color = DiajakTheme.colors.textSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

      Row(
        horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CreatorActionPillButton(
          label = stringResource(R.string.creator_today_approve),
          onClick = onApproveClick,
          testTag = "creator_today_approve_${request.id}",
        )
        CreatorActionPillButton(
          label = stringResource(R.string.creator_today_reject),
          onClick = onRejectClick,
          testTag = "creator_today_reject_${request.id}",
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
private fun CreatorActionPillButton(
  label: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier = Modifier
      .height(40.dp)
      .softClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .clip(DiajakTheme.radius.buttonAndFieldShape)
      .background(DiajakTheme.colors.surfaceSoft)
      .padding(horizontal = 16.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = DiajakTheme.typography.changeButtonLabel.copy(fontSize = 14.sp),
      color = DiajakTheme.colors.textPrimary,
      maxLines = 1,
      softWrap = false,
    )
  }
}

@Composable
private fun CreatorUpcomingEventRow(
  title: String,
  scheduleQuotaLabel: String,
  gradientColors: List<Color> = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
  emoji: String = "\uD83C\uDFAE",
  showBottomDivider: Boolean = false,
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
        .testTag("creator_today_upcoming_event"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(DiajakTheme.radius.badgeAndTileShape)
          .background(
            Brush.linearGradient(colors = gradientColors),
          ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = emoji,
          style = DiajakTheme.typography.sectionTitle.copy(
            fontSize = 24.sp,
            lineHeight = 28.sp,
          ),
        )
      }

      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = DiajakTheme.typography.eventTitle.copy(
            fontSize = 16.sp,
            lineHeight = 20.sp,
          ),
          color = DiajakTheme.colors.textPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = scheduleQuotaLabel,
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
