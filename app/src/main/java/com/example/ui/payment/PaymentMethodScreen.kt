package com.example.ui.payment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.FlatModalBottomSheet
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme

@Immutable
data class PaymentMethodOption(
  val id: String,
  val badge: String,
  val title: String,
  val description: String,
)

object PaymentMethodOptions {
  val items: List<PaymentMethodOption> = listOf(
    PaymentMethodOption(
      id = "qris",
      badge = "QRIS",
      title = "QRIS",
      description = "Scan dengan aplikasi apa pun",
    ),
    PaymentMethodOption(
      id = "ewallet",
      badge = "E-W",
      title = "E-wallet",
      description = "GoPay, OVO, DANA",
    ),
    PaymentMethodOption(
      id = "va",
      badge = "VA",
      title = "Transfer bank",
      description = "Virtual account",
    ),
  )
}

@Composable
fun PaymentMethodScreen(
  onCloseClick: () -> Unit,
  modifier: Modifier = Modifier,
  onBackClick: () -> Unit = onCloseClick,
  initialSelectedMethodId: String = "qris",
  onMethodSelected: (PaymentMethodOption) -> Unit = {},
  onNextClick: (PaymentMethodOption) -> Unit = {},
) {
  var selectedMethodId by rememberSaveable(initialSelectedMethodId) {
    mutableStateOf(initialSelectedMethodId)
  }
  var showConfirmDialog by remember { mutableStateOf(false) }

  val selectedOption = remember(selectedMethodId) {
    PaymentMethodOptions.items.firstOrNull { it.id == selectedMethodId }
      ?: PaymentMethodOptions.items.first()
  }

  BackHandler(onBack = onBackClick)

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      topBar = {
        AppPageHeader(
          title = stringResource(R.string.payment_method_title),
          modifier = Modifier.statusBarsPadding(),
          trailingContent = {
            CircleIconButton(
              contentDescription = stringResource(R.string.cd_close_payment_method),
              onClick = onCloseClick,
              backgroundColor = DiajakTheme.colors.surfaceSoft,
              modifier = Modifier.testTag("payment_method_close_button"),
            ) {
              CloseXIcon(
                tint = DiajakTheme.colors.textPrimary,
                size = DiajakTheme.sizes.searchAndChipIconSize,
              )
            }
          },
        )
      },
      bottomBar = {
        PaymentMethodBottomActionBar(
          onNextClick = {
            onMethodSelected(selectedOption)
            onNextClick(selectedOption)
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
        Column(
          modifier = Modifier
            .widthIn(max = DiajakTheme.sizes.maxContentWidth)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
            .testTag("payment_method_scroll_content"),
        ) {
          // Single flat white container (0.dp shadow, 24.dp corner radius, hairline border)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(DiajakTheme.radius.largeCardShape)
              .background(DiajakTheme.colors.background)
              .border(
                width = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
                shape = DiajakTheme.radius.largeCardShape,
              )
              .padding(horizontal = DiajakTheme.spacing.md)
              .testTag("payment_method_card"),
          ) {
            PaymentMethodOptions.items.forEachIndexed { index, option ->
              val isSelected = option.id == selectedMethodId
              PaymentMethodRow(
                option = option,
                selected = isSelected,
                onClick = {
                  selectedMethodId = option.id
                  onMethodSelected(option)
                },
              )
              if (index < PaymentMethodOptions.items.lastIndex) {
                HorizontalDivider(
                  thickness = DiajakTheme.sizes.hairline,
                  color = DiajakTheme.colors.border,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(DiajakTheme.spacing.screenBottom))
        }
      }
    }

    FlatModalBottomSheet(
      visible = showConfirmDialog,
      title = "Metode dipilih: ${selectedOption.title}",
      onDismiss = { showConfirmDialog = false },
      sheetTestTag = "payment_method_confirm_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
      ) {
        Text(
          text = selectedOption.description,
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textPrimary,
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = { showConfirmDialog = false },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Oke",
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun PaymentMethodRow(
  option: PaymentMethodOption,
  selected: Boolean,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .semantics { this.selected = selected }
      .softRowClickable(
        role = Role.RadioButton,
        onClick = onClick,
      )
      .padding(vertical = 14.dp)
      .testTag("payment_method_row_${option.id}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // 44dp x 44dp rounded badge box
    Box(
      modifier = Modifier
        .size(44.dp)
        .clip(DiajakTheme.radius.badgeAndTileShape)
        .background(DiajakTheme.colors.surfaceSoft),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = option.badge,
        style = DiajakTheme.typography.photoBadge.copy(lineHeight = 16.sp),
        color = DiajakTheme.colors.textPrimary,
        maxLines = 1,
      )
    }

    // Method title & description (12dp gap from left badge)
    Column(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = DiajakTheme.spacing.sm),
    ) {
      Text(
        text = option.title,
        style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = option.description,
        style = DiajakTheme.typography.caption,
      )
    }

    // Custom 24dp Radio Indicator (selected = #222222 2dp border + 12dp center dot; unselected = #8E8E93 1.5dp border)
    CustomPaymentRadio(selected = selected)
  }
}

@Composable
private fun CustomPaymentRadio(
  selected: Boolean,
) {
  val unselectedBorderColor = Color(0xFF8E8E93)
  Box(
    modifier = Modifier
      .size(24.dp)
      .clip(CircleShape)
      .background(DiajakTheme.colors.background)
      .border(
        width = if (selected) 2.dp else 1.5.dp,
        color = if (selected) DiajakTheme.colors.darkPrimary else unselectedBorderColor,
        shape = CircleShape,
      ),
    contentAlignment = Alignment.Center,
  ) {
    if (selected) {
      Box(
        modifier = Modifier
          .size(12.dp)
          .clip(CircleShape)
          .background(DiajakTheme.colors.darkPrimary),
      )
    }
  }
}

@Composable
private fun PaymentMethodBottomActionBar(
  onNextClick: () -> Unit,
) {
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
      Box(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .height(DiajakTheme.sizes.primaryButtonHeight)
          .softClickable(
            role = Role.Button,
            onClick = onNextClick,
          )
          .clip(DiajakTheme.radius.buttonAndFieldShape)
          .background(DiajakTheme.colors.darkPrimary)
          .testTag("payment_method_next_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.payment_method_next_button),
          style = DiajakTheme.typography.primaryButtonLabel,
          color = DiajakTheme.colors.onDarkPrimary,
          maxLines = 1,
        )
      }
    }
  }
}
