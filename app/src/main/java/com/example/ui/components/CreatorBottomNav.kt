package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.profile.FootprintsOutlineIcon
import com.example.ui.theme.DiajakTheme

@Composable
fun CreatorBottomNav(
  selectedId: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val todayLabel = stringResource(R.string.creator_nav_today)
  val activityLabel = stringResource(R.string.creator_nav_activity)
  val messagesLabel = stringResource(R.string.creator_nav_messages)
  val balanceLabel = stringResource(R.string.creator_nav_balance)
  val tracesLabel = stringResource(R.string.creator_nav_traces)
  val iconSize = DiajakTheme.sizes.bottomNavIconSize

  val items = remember(
    todayLabel,
    activityLabel,
    messagesLabel,
    balanceLabel,
    tracesLabel,
    iconSize,
  ) {
    listOf(
      BottomNavItem(
        id = "hari_ini",
        label = todayLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavHomeOutlineIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "aktivitas",
        label = activityLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavActivityRouteIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "pesan",
        label = messagesLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavMessageBubbleIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "saldo",
        label = balanceLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavWalletOutlineIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "jejak",
        label = tracesLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          FootprintsOutlineIcon(
            tint = tint,
            size = iconSize,
            strokeWidth = strokeWidth,
          )
        },
      ),
    )
  }

  AppBottomNav(
    items = items,
    selectedId = selectedId,
    onSelect = onSelect,
    modifier = modifier.testTag("creator_bottom_nav"),
  )
}
