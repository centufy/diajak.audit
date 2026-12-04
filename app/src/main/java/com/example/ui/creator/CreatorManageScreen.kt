package com.example.ui.creator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme
import kotlinx.coroutines.launch

enum class RegistrantStatus {
  PENDING,
  APPROVED,
}

@Immutable
data class CreatorRegistrant(
  val id: String,
  val userId: String,
  val eventId: String,
  val creatorEventId: String,
  val name: String,
  val initial: String,
  val avatarColor: Color,
  val status: RegistrantStatus,
)

object CreatorManageSampleData {
  val initialRegistrants: List<CreatorRegistrant> = listOf(
    CreatorRegistrant(
      id = "req_rina",
      userId = "member_rina",
      eventId = "esport_sparring",
      creatorEventId = "creator_event_esport_sparring",
      name = "Rina",
      initial = "R",
      avatarColor = Color(0xFF4A90E2),
      status = RegistrantStatus.PENDING,
    ),
    CreatorRegistrant(
      id = "req_dimas",
      userId = "member_dimas",
      eventId = "esport_sparring",
      creatorEventId = "creator_event_esport_sparring",
      name = "Dimas",
      initial = "D",
      avatarColor = Color(0xFF5CA974),
      status = RegistrantStatus.PENDING,
    ),
    CreatorRegistrant(
      id = "req_salsa",
      userId = "member_salsa",
      eventId = "esport_sparring",
      creatorEventId = "creator_event_esport_sparring",
      name = "Salsa",
      initial = "S",
      avatarColor = Color(0xFF5CA974),
      status = RegistrantStatus.APPROVED,
    ),
    CreatorRegistrant(
      id = "req_bagas",
      userId = "rev_bagas",
      eventId = "esport_sparring",
      creatorEventId = "creator_event_esport_sparring",
      name = "Bagas",
      initial = "B",
      avatarColor = Color(0xFF4A90E2),
      status = RegistrantStatus.APPROVED,
    ),
  )
}

@Composable
fun CreatorManageScreen(
  event: CreatorEventItem,
  registrants: List<CreatorRegistrant>,
  isPaused: Boolean,
  onBackClick: () -> Unit,
  onEditEventClick: () -> Unit = {},
  onTogglePause: () -> Unit = {},
  onViewPageClick: () -> Unit = {},
  onApproveRegistrant: (CreatorRegistrant) -> Unit = {},
  onRejectRegistrant: (CreatorRegistrant) -> Unit = {},
  onApplicantClick: (CreatorRegistrant) -> Unit = {},
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  val pausedFeedback = stringResource(R.string.creator_manage_paused_feedback)
  val resumedFeedback = stringResource(R.string.creator_manage_resumed_feedback)
  val defaultSchedule = stringResource(R.string.creator_manage_default_schedule)
  val scheduleText = remember(event.id, event.dateLabel, defaultSchedule) {
    when {
      event.id == "creator_event_esport_sparring" -> defaultSchedule
      event.dateLabel.contains("·") -> event.dateLabel
      else -> "${event.dateLabel} 2026 · 19.00–21.00 WIB"
    }
  }

  BackHandler(onBack = onBackClick)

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
        title = stringResource(R.string.creator_manage_title),
        centerTitle = true,
        modifier = Modifier.statusBarsPadding(),
        leadingContent = {
          CircleIconButton(
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBackClick,
            modifier = Modifier.testTag("creator_manage_back_button"),
          ) {
            BackChevronIcon(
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
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxSize()
          .testTag("creator_manage_list"),
        contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
      ) {
        item(key = "creator_manage_event_summary") {
          CreatorManageEventSummary(
            event = event,
            scheduleText = scheduleText,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          )
        }

        item(key = "creator_manage_action_buttons") {
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CreatorManageActionButton(
              label = stringResource(R.string.creator_manage_action_edit),
              onClick = onEditEventClick,
              testTag = "creator_manage_edit_button",
            )
            CreatorManageActionButton(
              label = stringResource(
                if (isPaused) {
                  R.string.creator_manage_action_resume
                } else {
                  R.string.creator_manage_action_pause
                },
              ),
              onClick = {
                val nextPaused = !isPaused
                onTogglePause()
                coroutineScope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  snackbarHostState.showSnackbar(
                    if (nextPaused) pausedFeedback else resumedFeedback,
                  )
                }
              },
              testTag = "creator_manage_pause_button",
            )
            CreatorManageActionButton(
              label = stringResource(R.string.creator_manage_action_view_page),
              onClick = onViewPageClick,
              testTag = "creator_manage_view_page_button",
            )
          }
        }

        item(key = "creator_manage_registrations_header") {
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.xl))
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          ) {
            Text(
              text = stringResource(
                R.string.creator_manage_registrations_title,
                event.memberCount,
                event.maxMembers,
              ),
              style = DiajakTheme.typography.profileNameSuccessTitle.copy(
                letterSpacing = (-0.3).sp,
              ),
              color = DiajakTheme.colors.textPrimary,
              modifier = Modifier.testTag("creator_manage_registrations_header"),
            )
            Spacer(modifier = Modifier.height(DiajakTheme.spacing.sm))
            HorizontalDivider(
              thickness = DiajakTheme.sizes.hairline,
              color = DiajakTheme.colors.border,
            )
          }
        }

        if (registrants.isEmpty()) {
          item(key = "creator_manage_empty_registrants") {
            Text(
              text = stringResource(R.string.creator_manage_empty_registrants),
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
                .testTag("creator_manage_empty_registrants"),
            )
          }
        } else {
          itemsIndexed(
            items = registrants,
            key = { _, registrant -> registrant.id },
          ) { index, registrant ->
            val approvedMessage = stringResource(
              R.string.creator_today_approved_feedback,
              registrant.name,
            )
            val rejectedMessage = stringResource(
              R.string.creator_today_rejected_feedback,
              registrant.name,
            )

            CreatorManageRegistrantRow(
              registrant = registrant,
              showBottomDivider = index < registrants.lastIndex,
              onApplicantClick = { onApplicantClick(registrant) },
              onApproveClick = {
                onApproveRegistrant(registrant)
                coroutineScope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  snackbarHostState.showSnackbar(approvedMessage)
                }
              },
              onRejectClick = {
                onRejectRegistrant(registrant)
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
      }
    }
  }
}

@Composable
private fun CreatorManageEventSummary(
  event: CreatorEventItem,
  scheduleText: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.testTag("creator_manage_event_summary"),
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
        text = scheduleText,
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
}

@Composable
private fun CreatorManageActionButton(
  label: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier = Modifier
      .height(44.dp)
      .softClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .clip(DiajakTheme.radius.buttonAndFieldShape)
      .background(DiajakTheme.colors.surfaceSoft)
      .padding(horizontal = 20.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = DiajakTheme.typography.changeButtonLabel,
      color = DiajakTheme.colors.textPrimary,
      maxLines = 1,
      softWrap = false,
    )
  }
}

@Composable
private fun CreatorManageRegistrantRow(
  registrant: CreatorRegistrant,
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
          .testTag("creator_manage_applicant_${registrant.id}"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(registrant.avatarColor)
            .testTag("creator_manage_avatar_${registrant.id}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = registrant.initial,
            style = DiajakTheme.typography.eventTitle,
            color = Color.White,
          )
        }

        Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = registrant.name,
            style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
            color = DiajakTheme.colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(
              if (registrant.status == RegistrantStatus.PENDING) {
                R.string.creator_manage_status_pending
              } else {
                R.string.creator_manage_status_approved
              },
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

      Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

      if (registrant.status == RegistrantStatus.PENDING) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.xs),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CreatorManageRowPillButton(
            label = stringResource(R.string.creator_today_approve),
            onClick = onApproveClick,
            testTag = "creator_manage_approve_${registrant.id}",
          )
          CreatorManageRowPillButton(
            label = stringResource(R.string.creator_today_reject),
            onClick = onRejectClick,
            testTag = "creator_manage_reject_${registrant.id}",
          )
        }
      } else {
        Text(
          text = stringResource(R.string.creator_manage_status_approved),
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 18.sp,
          ),
          color = DiajakTheme.colors.textSecondary,
          maxLines = 1,
          modifier = Modifier.testTag("creator_manage_approved_label_${registrant.id}"),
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
private fun CreatorManageRowPillButton(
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
