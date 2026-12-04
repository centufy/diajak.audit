package com.example.ui.profile

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.FlatModalBottomSheet
import com.example.ui.components.softClickable
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.favorite.EventCardGrid
import com.example.ui.favorite.FavoriteEventItem
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme
import kotlinx.coroutines.launch

@Composable
fun UserProfileScreen(
  profile: UserProfileData,
  favoriteIds: Set<String>,
  ownPhotoUri: String? = null,
  onBackClick: () -> Unit,
  onEditProfileClick: () -> Unit = {},
  onMessageClick: (UserProfileData) -> Unit = {},
  onToggleFavorite: (String) -> Unit = {},
  onEventClick: (FavoriteEventItem) -> Unit = {},
  onRequireAuth: (pendingAction: () -> Unit) -> Unit = { it() },
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  var selectedSegment by rememberSaveable(profile.id) {
    mutableStateOf(
      if (profile.isCreator && profile.ajakanEvents.isNotEmpty()) {
        UserProfileSegment.AJAKAN
      } else {
        UserProfileSegment.JEJAK
      }
    )
  }
  var showInviteDialog by remember { mutableStateOf(false) }

  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val context = LocalContext.current
  val ownPhotoBitmap by rememberDecodedProfileBitmap(
    context = context,
    uriString = if (profile.isOwnProfile) ownPhotoUri else null,
  )

  val displayedEvents = remember(profile, selectedSegment, favoriteIds) {
    val rawList = when (selectedSegment) {
      UserProfileSegment.JEJAK -> profile.jejakEvents
      UserProfileSegment.AJAKAN -> profile.ajakanEvents
    }
    rawList.map { item ->
      val resolvedId = DetailSampleRepository.resolveEventId(item.id)
      item.copy(isFavorite = resolvedId in favoriteIds)
    }
  }
  val gridRows = remember(displayedEvents) { displayedEvents.chunked(2) }

  val shareFeedback = stringResource(R.string.user_profile_share_feedback, profile.name)
  val inviteSentFeedback = stringResource(R.string.user_profile_invite_sent, profile.name)

  BackHandler(onBack = onBackClick)

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      snackbarHost = {
        SnackbarHost(hostState = snackbarHostState) { data ->
          Snackbar(
            snackbarData = data,
            containerColor = DiajakTheme.colors.darkPrimary,
            contentColor = DiajakTheme.colors.onDarkPrimary,
            shape = DiajakTheme.radius.buttonAndFieldShape,
          )
        }
      },
      topBar = {
        AppPageHeader(
          title = "",
          modifier = Modifier.statusBarsPadding(),
          bottomPadding = 12.dp,
          leadingContent = {
            CircleIconButton(
              contentDescription = stringResource(R.string.cd_back),
              onClick = onBackClick,
              modifier = Modifier.testTag("user_profile_back_button"),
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
            .testTag("user_profile_scroll"),
          contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
        ) {
          item(key = "user_profile_identity") {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
                .padding(top = DiajakTheme.spacing.xxs),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(DiajakTheme.sizes.avatarLarge)
                  .clip(CircleShape)
                  .background(profile.avatarColor),
                contentAlignment = Alignment.Center,
              ) {
                if (ownPhotoBitmap != null) {
                  Image(
                    bitmap = ownPhotoBitmap!!,
                    contentDescription = profile.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                } else {
                  Text(
                    text = profile.initial,
                    style = DiajakTheme.typography.pageTitle.copy(
                      fontSize = 40.sp,
                      lineHeight = 44.sp,
                    ),
                    color = DiajakTheme.colors.onMedia,
                  )
                }
              }

              Spacer(modifier = Modifier.width(DiajakTheme.spacing.md))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = profile.name,
                  style = DiajakTheme.typography.profileNameSuccessTitle.copy(fontSize = 21.sp),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.testTag("user_profile_name"),
                )

                Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))

                val metaText = if (profile.isCreator) {
                  "Kreator · ${profile.city} · Bergabung sejak ${profile.joinedSince}"
                } else {
                  "${profile.city} · Bergabung sejak ${profile.joinedSince}"
                }
                Text(
                  text = metaText,
                  style = DiajakTheme.typography.caption.copy(
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                  ),
                  modifier = Modifier.testTag("user_profile_meta"),
                )
              }
            }
          }

        item(key = "user_profile_actions") {
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (profile.isOwnProfile) {
              UserProfileActionButton(
                label = stringResource(R.string.user_profile_edit),
                onClick = onEditProfileClick,
                testTag = "user_profile_edit_button",
                modifier = Modifier.weight(1f),
              )
              UserProfileActionButton(
                label = stringResource(R.string.user_profile_share),
                onClick = {
                  coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(shareFeedback)
                  }
                },
                testTag = "user_profile_share_button",
                modifier = Modifier.weight(1f),
              )
            } else {
              UserProfileActionButton(
                label = stringResource(R.string.user_profile_message),
                onClick = { onMessageClick(profile) },
                testTag = "user_profile_message_button",
                modifier = Modifier.weight(1f),
              )
              UserProfileActionButton(
                label = stringResource(R.string.user_profile_invite_together),
                onClick = { onRequireAuth { showInviteDialog = true } },
                testTag = "user_profile_invite_button",
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        item(key = "user_profile_segments") {
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.betweenChips, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            UserProfileSegmentPill(
              label = stringResource(R.string.user_profile_segment_jejak, profile.jejakEvents.size),
              selected = selectedSegment == UserProfileSegment.JEJAK,
              onClick = { selectedSegment = UserProfileSegment.JEJAK },
              testTag = "user_profile_segment_jejak",
              icon = { tint ->
                FootprintsOutlineIcon(
                  tint = tint,
                  size = 19.dp,
                )
              },
            )
            UserProfileSegmentPill(
              label = stringResource(R.string.user_profile_segment_ajakan, profile.ajakanEvents.size),
              selected = selectedSegment == UserProfileSegment.AJAKAN,
              onClick = { selectedSegment = UserProfileSegment.AJAKAN },
              testTag = "user_profile_segment_ajakan",
              icon = { tint ->
                PersonAddOutlineIcon(
                  tint = tint,
                  size = 19.dp,
                )
              },
            )
          }
          Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))
        }

        if (gridRows.isEmpty()) {
          item(key = "user_profile_empty") {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal, vertical = 32.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(
                  if (selectedSegment == UserProfileSegment.JEJAK) {
                    R.string.user_profile_empty_jejak
                  } else {
                    R.string.user_profile_empty_ajakan
                  }
                ),
                style = DiajakTheme.typography.body,
                color = DiajakTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          items(
            items = gridRows,
            key = { row -> "${selectedSegment.name}_${row.joinToString("_") { it.id }}" },
          ) { rowItems ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
                .padding(bottom = DiajakTheme.spacing.betweenLargeCards),
              horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
            ) {
              EventCardGrid(
                event = rowItems[0],
                onToggleFavorite = {
                  onToggleFavorite(DetailSampleRepository.resolveEventId(rowItems[0].id))
                },
                onClick = { onEventClick(rowItems[0]) },
                modifier = Modifier.weight(1f),
              )
              if (rowItems.size > 1) {
                EventCardGrid(
                  event = rowItems[1],
                  onToggleFavorite = {
                    onToggleFavorite(DetailSampleRepository.resolveEventId(rowItems[1].id))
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

    FlatModalBottomSheet(
      visible = showInviteDialog,
      title = stringResource(R.string.user_profile_invite_title, profile.name),
      onDismiss = { showInviteDialog = false },
      sheetTestTag = "user_profile_invite_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
      ) {
        Text(
          text = stringResource(R.string.user_profile_invite_body, profile.name, profile.city),
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textPrimary,
        )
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
                onClick = { showInviteDialog = false },
              )
              .clip(DiajakTheme.radius.buttonAndFieldShape)
              .background(DiajakTheme.colors.surfaceSoft),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.profile_dialog_cancel),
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
                  showInviteDialog = false
                  coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(inviteSentFeedback)
                  }
                },
              )
              .clip(DiajakTheme.radius.buttonAndFieldShape)
              .background(DiajakTheme.colors.darkPrimary),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.user_profile_invite_confirm),
              style = DiajakTheme.typography.changeButtonLabel,
              color = DiajakTheme.colors.onDarkPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun UserProfileActionButton(
  label: String,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(44.dp)
      .softClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .clip(DiajakTheme.radius.buttonAndFieldShape)
      .background(DiajakTheme.colors.surfaceSoft)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = DiajakTheme.typography.changeButtonLabel,
      color = DiajakTheme.colors.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun UserProfileSegmentPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  icon: @Composable (tint: Color) -> Unit,
) {
  val contentColor = if (selected) DiajakTheme.colors.onDarkPrimary else DiajakTheme.colors.textPrimary
  Row(
    modifier = Modifier
      .height(DiajakTheme.sizes.chipHeight)
      .softClickable(
        role = Role.Tab,
        onClick = onClick,
      )
      .clip(CircleShape)
      .background(
        if (selected) DiajakTheme.colors.darkPrimary else DiajakTheme.colors.background
      )
      .then(
        if (selected) {
          Modifier
        } else {
          Modifier.border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape)
        }
      )
      .semantics { this.selected = selected }
      .padding(horizontal = 16.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    icon(contentColor)
    Text(
      text = label,
      style = DiajakTheme.typography.chipLabel,
      color = contentColor,
      maxLines = 1,
    )
  }
}
