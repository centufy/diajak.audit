package com.example.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.BellOutlineIcon
import com.example.ui.components.CircleIconButton
import com.example.ui.components.FlatModalBottomSheet
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme

private sealed interface ProfileDialogState {
  data class MenuInfo(val title: String, val message: String) : ProfileDialogState
  data object LogoutConfirm : ProfileDialogState
}

@Composable
fun ProfileScreen(
  userName: String = stringResource(R.string.profile_user_name),
  userLocation: String = stringResource(R.string.profile_user_location),
  userAbout: String = "",
  userPhotoUri: String? = null,
  joinedEventsCount: Int = 4,
  tracesCount: Int = 0,
  onEditProfileClick: () -> Unit = {},
  onViewOwnProfileClick: () -> Unit = {},
  onNotificationClick: () -> Unit = {},
  onSwitchToCreatorMode: () -> Unit = {},
  onLogoutClick: () -> Unit = {},
  switchModeLabel: String = stringResource(R.string.profile_switch_creator_mode),
  onBackClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  if (onBackClick != null) {
    BackHandler(onBack = onBackClick)
  }
  var activeDialog by remember { mutableStateOf<ProfileDialogState?>(null) }

  val context = LocalContext.current
  val photoBitmap by rememberDecodedProfileBitmap(context = context, uriString = userPhotoUri)

  val initialChar = remember(userName) {
    userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"
  }
  val cameraBadgeCd = stringResource(R.string.cd_change_profile_photo)

  val accountSettingsTitle = stringResource(R.string.profile_menu_account_settings)
  val helpCenterTitle = stringResource(R.string.profile_menu_help_center)
  val viewProfileTitle = stringResource(R.string.profile_menu_view_profile)
  val identityDocTitle = stringResource(R.string.profile_menu_identity_doc)
  val privacyTitle = stringResource(R.string.profile_menu_privacy)
  val inviteFriendsTitle = stringResource(R.string.profile_menu_invite_friends)
  val recommendCreatorTitle = stringResource(R.string.profile_menu_recommend_creator)
  val legalTitle = stringResource(R.string.profile_menu_legal)
  val logoutTitle = stringResource(R.string.profile_menu_logout)

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      topBar = {
        AppPageHeader(
          title = stringResource(R.string.profile_title),
          modifier = Modifier.statusBarsPadding(),
          leadingContent = onBackClick?.let { backClick ->
            {
              CircleIconButton(
                onClick = backClick,
                contentDescription = stringResource(R.string.cd_back),
                modifier = Modifier.testTag("profile_back_button"),
              ) {
                BackChevronIcon(
                  tint = DiajakTheme.colors.textPrimary,
                  size = 20.dp,
                )
              }
            }
          },
          trailingContent = {
            CircleIconButton(
              onClick = onNotificationClick,
              contentDescription = stringResource(R.string.cd_notifications),
              modifier = Modifier.testTag("profile_notification_button"),
            ) {
              BellOutlineIcon(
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
            .testTag("profile_list"),
          contentPadding = PaddingValues(bottom = 96.dp),
        ) {
          item(key = "profile_identity_header") {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier = Modifier
                  .size(DiajakTheme.sizes.avatarLarge)
                  .softClickable(
                    role = Role.Button,
                    onClick = onEditProfileClick,
                  )
                  .testTag("profile_avatar_button"),
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(DiajakTheme.colors.accent),
                  contentAlignment = Alignment.Center,
                ) {
                  if (photoBitmap != null) {
                    Image(
                      bitmap = photoBitmap!!,
                      contentDescription = userName,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  } else {
                    Text(
                      text = initialChar,
                      style = DiajakTheme.typography.pageTitle.copy(
                        fontSize = 40.sp,
                        lineHeight = 44.sp,
                      ),
                      color = DiajakTheme.colors.onAccent,
                    )
                  }
                }

              Box(
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .offset(x = 2.dp, y = 0.dp)
                  .size(34.dp)
                  .softClickable(
                    role = Role.Button,
                    onClick = onEditProfileClick,
                  )
                  .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x18000000),
                    spotColor = Color(0x1F000000),
                  )
                  .clip(CircleShape)
                  .background(DiajakTheme.colors.background)
                  .semantics { contentDescription = cameraBadgeCd }
                  .testTag("profile_camera_button"),
                contentAlignment = Alignment.Center,
              ) {
                CameraOutlineIcon(
                  tint = DiajakTheme.colors.textPrimary,
                  size = 18.dp,
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = userName,
              style = DiajakTheme.typography.profileNameSuccessTitle,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("profile_user_name"),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = userLocation,
              style = DiajakTheme.typography.body.copy(
                color = DiajakTheme.colors.textSecondary,
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("profile_user_location"),
            )
          }
        }

        item(key = "profile_group1_top_divider") {
          ProfileRowDivider()
        }

        item(key = "menu_account_settings") {
          ProfileMenuRow(
            title = accountSettingsTitle,
            icon = { GearOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = true,
            testTag = "profile_menu_account_settings",
            onClick = {
              activeDialog = ProfileDialogState.MenuInfo(
                title = accountSettingsTitle,
                message = "Akun terhubung atas nama $userName ($userLocation).",
              )
            },
          )
        }

        item(key = "menu_help_center") {
          ProfileMenuRow(
            title = helpCenterTitle,
            icon = { HelpCircleOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = true,
            testTag = "profile_menu_help_center",
            onClick = {
              activeDialog = ProfileDialogState.MenuInfo(
                title = helpCenterTitle,
                message = "Butuh bantuan soal ajakan atau pembayaran? Tim Diajak siap membantu setiap hari pukul 08.00–22.00 WIB.",
              )
            },
          )
        }

        item(key = "menu_view_profile") {
          ProfileMenuRow(
            title = viewProfileTitle,
            icon = { PersonOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = true,
            testTag = "profile_menu_view_profile",
            onClick = onViewOwnProfileClick,
          )
        }

        item(key = "menu_identity_doc") {
          ProfileMenuRow(
            title = identityDocTitle,
            icon = { IdCardOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = true,
            testTag = "profile_menu_identity_doc",
            onClick = {
              activeDialog = ProfileDialogState.MenuInfo(
                title = identityDocTitle,
                message = "Identitas dasar sudah terverifikasi untuk bergabung ke aktivitas komunitas dan obrolan grup.",
              )
            },
          )
        }

        item(key = "menu_privacy") {
          ProfileMenuRow(
            title = privacyTitle,
            icon = { LockOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = true,
            testTag = "profile_menu_privacy",
            onClick = {
              activeDialog = ProfileDialogState.MenuInfo(
                title = privacyTitle,
                message = "Nomor WhatsApp hanya dibagikan kepada kreator acara yang kamu ikuti untuk keperluan koordinasi hari H.",
              )
            },
          )
        }

        item(key = "profile_group_gap") {
          Spacer(modifier = Modifier.height(20.dp))
          ProfileRowDivider()
        }

        item(key = "menu_invite_friends") {
          ProfileMenuRow(
            title = inviteFriendsTitle,
            icon = { PersonAddOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = true,
            testTag = "profile_menu_invite_friends",
            onClick = {
              activeDialog = ProfileDialogState.MenuInfo(
                title = inviteFriendsTitle,
                message = "Bagikan ajakan favoritmu dari halaman detail acara agar teman bisa ikut bergabung di grup yang sama.",
              )
            },
          )
        }

        item(key = "menu_recommend_creator") {
          ProfileMenuRow(
            title = recommendCreatorTitle,
            icon = { MegaphoneOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = true,
            testTag = "profile_menu_recommend_creator",
            onClick = {
              activeDialog = ProfileDialogState.MenuInfo(
                title = recommendCreatorTitle,
                message = "Punya komunitas lari, olahraga, atau ngopi seru di $userLocation? Ajak mereka menjadi kreator di Diajak.",
              )
            },
          )
        }

        item(key = "menu_legal") {
          ProfileMenuRow(
            title = legalTitle,
            icon = { DocumentOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = true,
            testTag = "profile_menu_legal",
            onClick = {
              activeDialog = ProfileDialogState.MenuInfo(
                title = legalTitle,
                message = "Ketentuan layanan, kebijakan privasi, dan pedoman keamanan komunitas Diajak berlaku untuk semua ajakan.",
              )
            },
          )
        }

        item(key = "menu_logout") {
          ProfileMenuRow(
            title = logoutTitle,
            icon = { DoorExitOutlineIcon(tint = DiajakTheme.colors.textPrimary) },
            showBottomDivider = false,
            testTag = "profile_menu_logout",
            onClick = { activeDialog = ProfileDialogState.LogoutConfirm },
          )
        }
      }

      Box(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 16.dp),
      ) {
        Row(
          modifier = Modifier
            .height(56.dp)
            .softClickable(
              role = Role.Button,
              onClick = onSwitchToCreatorMode,
            )
            .shadow(
              elevation = 6.dp,
              shape = CircleShape,
              ambientColor = Color(0x18000000),
              spotColor = Color(0x1F000000),
            )
            .clip(CircleShape)
            .background(DiajakTheme.colors.darkPrimary)
            .padding(horizontal = 24.dp)
            .testTag("profile_switch_creator_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SwapModeArrowsIcon(
            tint = DiajakTheme.colors.onDarkPrimary,
            size = 22.dp,
          )
          Text(
            text = switchModeLabel,
            style = DiajakTheme.typography.primaryButtonLabel.copy(fontSize = 16.sp),
            color = DiajakTheme.colors.onDarkPrimary,
            maxLines = 1,
          )
        }
      }
    }
  }

    val menuDialog = activeDialog as? ProfileDialogState.MenuInfo
    FlatModalBottomSheet(
      visible = menuDialog != null,
      title = menuDialog?.title.orEmpty(),
      onDismiss = { activeDialog = null },
      sheetTestTag = "profile_menu_info_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
      ) {
        Text(
          text = menuDialog?.message.orEmpty(),
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textPrimary,
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = { activeDialog = null },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.profile_dialog_close),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
          )
        }
      }
    }

    FlatModalBottomSheet(
      visible = activeDialog is ProfileDialogState.LogoutConfirm,
      title = stringResource(R.string.profile_dialog_logout_title),
      onDismiss = { activeDialog = null },
      sheetTestTag = "profile_logout_confirm_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
      ) {
        Text(
          text = stringResource(R.string.profile_dialog_logout_body),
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
                onClick = { activeDialog = null },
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
                  activeDialog = null
                  onLogoutClick()
                },
              )
              .clip(DiajakTheme.radius.buttonAndFieldShape)
              .background(DiajakTheme.colors.accent),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.profile_dialog_logout_confirm),
              style = DiajakTheme.typography.changeButtonLabel,
              color = DiajakTheme.colors.onAccent,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileRowDivider() {
  HorizontalDivider(
    modifier = Modifier.padding(horizontal = DiajakTheme.spacing.screenHorizontal),
    thickness = DiajakTheme.sizes.hairline,
    color = DiajakTheme.colors.border,
  )
}

@Composable
private fun ProfileMenuRow(
  title: String,
  icon: @Composable () -> Unit,
  showBottomDivider: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .softRowClickable(
          role = Role.Button,
          onClick = onClick,
        )
        .padding(
          horizontal = DiajakTheme.spacing.screenHorizontal,
          vertical = 14.dp,
        )
        .testTag(testTag),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.size(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        icon()
      }
      Spacer(modifier = Modifier.width(16.dp))
      Text(
        text = title,
        style = DiajakTheme.typography.body.copy(
          fontSize = 16.sp,
          lineHeight = 22.sp,
        ),
        color = DiajakTheme.colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(12.dp))
      ChevronRightIcon(
        tint = DiajakTheme.colors.textSecondary,
        size = 20.dp,
      )
    }
    if (showBottomDivider) {
      ProfileRowDivider()
    }
  }
}
