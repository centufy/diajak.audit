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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlinx.coroutines.launch

@Immutable
private data class CreatorIncomeEntry(
  val id: String,
  val title: String,
  val memberCount: Int,
  val netAmount: Long,
)

private val WithdrawDestinations = listOf("BCA", "Mandiri", "GoPay", "OVO")

fun calculateCreatorNetIncome(memberCount: Int, priceAmount: Int): Long {
  if (memberCount <= 0 || priceAmount <= 0) return 0L
  return (memberCount.toLong() * priceAmount.toLong()) * 90L / 100L
}

fun formatRupiahAmount(amount: Long): String {
  val symbols = DecimalFormatSymbols(Locale("in", "ID")).apply {
    groupingSeparator = '.'
  }
  val formatter = DecimalFormat("#,###", symbols)
  return "Rp ${formatter.format(amount.coerceAtLeast(0L))}"
}

@Composable
fun CreatorBalanceScreen(
  events: List<CreatorEventItem>,
  withdrawnAmount: Long = 0L,
  onWithdrawConfirmed: (amount: Long, destination: String, accountNumber: String) -> Unit = { _, _, _ -> },
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  val incomeEntries = remember(events) {
    events
      .filter { !it.isFree && it.priceAmount > 0 }
      .map { event ->
        CreatorIncomeEntry(
          id = event.id,
          title = event.title,
          memberCount = event.memberCount,
          netAmount = calculateCreatorNetIncome(event.memberCount, event.priceAmount),
        )
      }
  }
  val totalNetIncome = remember(incomeEntries) {
    incomeEntries.sumOf { it.netAmount }
  }
  val availableBalance = (totalNetIncome - withdrawnAmount).coerceAtLeast(0L)

  var showWithdrawSheet by rememberSaveable { mutableStateOf(false) }
  var selectedDestination by rememberSaveable { mutableStateOf(WithdrawDestinations.first()) }
  var accountNumberInput by rememberSaveable { mutableStateOf("") }
  var showAccountError by rememberSaveable { mutableStateOf(false) }

  val insufficientMessage = stringResource(R.string.creator_balance_withdraw_insufficient)

  BackHandler(enabled = showWithdrawSheet) {
    focusManager.clearFocus()
    keyboardController?.hide()
    showWithdrawSheet = false
  }

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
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
          title = stringResource(R.string.creator_balance_title),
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
            .testTag("creator_balance_list"),
          contentPadding = PaddingValues(bottom = DiajakTheme.spacing.screenBottom),
        ) {
          item(key = "creator_balance_summary_card") {
            CreatorBalanceSummaryCard(
              availableBalance = availableBalance,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            )
          }

          item(key = "creator_balance_withdraw_cta") {
            Spacer(modifier = Modifier.height(DiajakTheme.spacing.md))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
                .height(DiajakTheme.sizes.primaryButtonHeight)
                .softClickable(
                  role = Role.Button,
                  onClick = {
                    if (availableBalance > 0L) {
                      showAccountError = false
                      showWithdrawSheet = true
                    } else {
                      coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(insufficientMessage)
                      }
                    }
                  },
                )
                .clip(DiajakTheme.radius.buttonAndFieldShape)
                .background(DiajakTheme.colors.darkPrimary)
                .testTag("creator_balance_withdraw_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.creator_balance_withdraw_button),
                style = DiajakTheme.typography.primaryButtonLabel,
                color = DiajakTheme.colors.onDarkPrimary,
                maxLines = 1,
              )
            }
          }

          item(key = "creator_balance_income_history_header") {
            Spacer(modifier = Modifier.height(28.dp))
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
            ) {
              Text(
                text = stringResource(R.string.creator_balance_income_history_title),
                style = DiajakTheme.typography.profileNameSuccessTitle.copy(
                  letterSpacing = (-0.3).sp,
                ),
                color = DiajakTheme.colors.textPrimary,
                modifier = Modifier.testTag("creator_balance_history_header"),
              )
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.sm))
              HorizontalDivider(
                thickness = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
              )
            }
          }

          if (incomeEntries.isEmpty()) {
            item(key = "creator_balance_income_empty") {
              Text(
                text = stringResource(R.string.creator_balance_income_empty),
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
                  .testTag("creator_balance_income_empty"),
              )
            }
          } else {
            itemsIndexed(
              items = incomeEntries,
              key = { _, entry -> entry.id },
            ) { index, entry ->
              CreatorIncomeHistoryRow(
                entry = entry,
                showBottomDivider = index < incomeEntries.lastIndex,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
              )
            }
          }
        }
      }
    }

    AnimatedVisibility(
      visible = showWithdrawSheet,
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
            onClick = {
              focusManager.clearFocus()
              keyboardController?.hide()
              showWithdrawSheet = false
            },
          ),
      )
    }

    AnimatedVisibility(
      visible = showWithdrawSheet,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      val withdrawAmountText = formatRupiahAmount(availableBalance)
      val successTemplate = stringResource(
        R.string.creator_balance_withdraw_success,
        withdrawAmountText,
        selectedDestination,
      )
      WithdrawBalanceBottomSheetContent(
        withdrawAmountText = withdrawAmountText,
        selectedDestination = selectedDestination,
        accountNumber = accountNumberInput,
        showAccountError = showAccountError,
        onSelectDestination = { selectedDestination = it },
        onAccountNumberChange = { updated ->
          accountNumberInput = updated
          if (showAccountError && updated.isNotBlank()) {
            showAccountError = false
          }
        },
        onDismiss = {
          focusManager.clearFocus()
          keyboardController?.hide()
          showWithdrawSheet = false
        },
        onConfirmWithdraw = {
          val cleanedAccount = accountNumberInput.trim()
          if (cleanedAccount.isEmpty()) {
            showAccountError = true
          } else if (availableBalance > 0L) {
            focusManager.clearFocus()
            keyboardController?.hide()
            onWithdrawConfirmed(availableBalance, selectedDestination, cleanedAccount)
            showWithdrawSheet = false
            accountNumberInput = ""
            showAccountError = false
            coroutineScope.launch {
              snackbarHostState.currentSnackbarData?.dismiss()
              snackbarHostState.showSnackbar(successTemplate)
            }
          }
        },
      )
    }
  }
}

@Composable
private fun CreatorBalanceSummaryCard(
  availableBalance: Long,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(DiajakTheme.radius.largeCardShape)
      .background(DiajakTheme.colors.background)
      .border(
        width = DiajakTheme.sizes.hairline,
        color = DiajakTheme.colors.border,
        shape = DiajakTheme.radius.largeCardShape,
      )
      .padding(vertical = 20.dp, horizontal = 20.dp)
      .testTag("creator_balance_summary_card"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = stringResource(R.string.creator_balance_available_label),
      style = DiajakTheme.typography.body.copy(
        fontSize = 14.sp,
        lineHeight = 18.sp,
      ),
      color = DiajakTheme.colors.textSecondary,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = formatRupiahAmount(availableBalance),
      style = DiajakTheme.typography.pageTitle.copy(
        fontSize = 28.sp,
        letterSpacing = (-0.5).sp,
        lineHeight = 34.sp,
      ),
      color = DiajakTheme.colors.textPrimary,
      textAlign = TextAlign.Center,
      maxLines = 1,
      modifier = Modifier.testTag("creator_balance_available_amount"),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.creator_balance_fee_note),
      style = DiajakTheme.typography.body.copy(
        fontSize = 14.sp,
        lineHeight = 18.sp,
      ),
      color = DiajakTheme.colors.textSecondary,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun CreatorIncomeHistoryRow(
  entry: CreatorIncomeEntry,
  showBottomDivider: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.testTag("creator_balance_income_row_${entry.id}")) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = entry.title,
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
          text = stringResource(R.string.creator_balance_member_count, entry.memberCount),
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 18.sp,
          ),
          color = DiajakTheme.colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(16.dp))

      Text(
        text = "+${formatRupiahAmount(entry.netAmount)}",
        style = DiajakTheme.typography.eventTitle.copy(
          fontSize = 16.sp,
          lineHeight = 20.sp,
        ),
        color = DiajakTheme.colors.textPrimary,
        textAlign = TextAlign.End,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.testTag("creator_balance_income_amount_${entry.id}"),
      )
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
private fun WithdrawBalanceBottomSheetContent(
  withdrawAmountText: String,
  selectedDestination: String,
  accountNumber: String,
  showAccountError: Boolean,
  onSelectDestination: (String) -> Unit,
  onAccountNumberChange: (String) -> Unit,
  onDismiss: () -> Unit,
  onConfirmWithdraw: () -> Unit,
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
      .testTag("withdraw_balance_bottom_sheet"),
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
          text = stringResource(R.string.creator_balance_withdraw_sheet_title),
          style = DiajakTheme.typography.sectionTitle.copy(
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 26.sp,
          ),
          color = DiajakTheme.colors.textPrimary,
          modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

        CircleIconButton(
          contentDescription = stringResource(R.string.cd_close_withdraw_sheet),
          onClick = onDismiss,
          backgroundColor = DiajakTheme.colors.surfaceSoft,
          modifier = Modifier.testTag("withdraw_sheet_close_button"),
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
        Text(
          text = stringResource(R.string.creator_balance_withdraw_amount_label, withdrawAmountText),
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
          ),
          color = DiajakTheme.colors.textSecondary,
        )

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))

        Text(
          text = stringResource(R.string.creator_balance_withdraw_destination_label),
          style = DiajakTheme.typography.changeButtonLabel.copy(
            fontSize = 14.sp,
            lineHeight = 18.sp,
          ),
          color = DiajakTheme.colors.textPrimary,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          WithdrawDestinations.forEach { destination ->
            val isSelected = destination == selectedDestination

            Box(
              modifier = Modifier
                .weight(1f)
                .height(DiajakTheme.sizes.chipHeight)
                .softClickable(
                  role = Role.RadioButton,
                  onClick = { onSelectDestination(destination) },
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
                .testTag("withdraw_destination_${destination.lowercase(Locale.ROOT)}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = destination,
                style = DiajakTheme.typography.chipLabel.copy(fontSize = 14.sp),
                color = if (isSelected) DiajakTheme.colors.onDarkPrimary else DiajakTheme.colors.textPrimary,
                maxLines = 1,
                softWrap = false,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))

        Text(
          text = stringResource(R.string.creator_balance_withdraw_account_label),
          style = DiajakTheme.typography.changeButtonLabel.copy(
            fontSize = 14.sp,
            lineHeight = 18.sp,
          ),
          color = DiajakTheme.colors.textPrimary,
        )

        Spacer(modifier = Modifier.height(10.dp))

        val fieldBorderColor = if (showAccountError) {
          DiajakTheme.colors.accent
        } else {
          DiajakTheme.colors.border
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.background)
            .border(DiajakTheme.sizes.hairline, fieldBorderColor, DiajakTheme.radius.buttonAndFieldShape)
            .padding(horizontal = 16.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          BasicTextField(
            value = accountNumber,
            onValueChange = onAccountNumberChange,
            singleLine = true,
            textStyle = DiajakTheme.typography.body,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("withdraw_account_input"),
            decorationBox = { innerTextField ->
              Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart,
              ) {
                if (accountNumber.isEmpty()) {
                  Text(
                    text = stringResource(R.string.creator_balance_withdraw_account_placeholder),
                    style = DiajakTheme.typography.body,
                    color = DiajakTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                innerTextField()
              }
            },
          )
        }

        if (showAccountError) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.creator_balance_withdraw_account_error),
            style = DiajakTheme.typography.caption.copy(fontWeight = FontWeight.SemiBold),
            color = DiajakTheme.colors.accent,
            modifier = Modifier.testTag("withdraw_account_error"),
          )
        }

        Spacer(modifier = Modifier.height(DiajakTheme.spacing.xl))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = onConfirmWithdraw,
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.accent)
            .testTag("withdraw_confirm_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.creator_balance_withdraw_confirm_button),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onAccent,
            maxLines = 1,
          )
        }
      }
    }
  }
}
