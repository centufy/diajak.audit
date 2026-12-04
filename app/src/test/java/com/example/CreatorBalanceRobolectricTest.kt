package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.ui.components.CreatorBottomNav
import com.example.ui.creator.CreatorBalanceScreen
import com.example.ui.creator.CreatorEventSampleData
import com.example.ui.creator.calculateCreatorNetIncome
import com.example.ui.creator.formatRupiahAmount
import com.example.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CreatorBalanceRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun netIncomeFormula_andFormatting_areExact() {
    assertEquals(1_080_000L, calculateCreatorNetIncome(24, 50_000))
    assertEquals(1_125_000L, calculateCreatorNetIncome(25, 50_000))
    assertEquals("Rp 1.080.000", formatRupiahAmount(1_080_000L))
    assertEquals("Rp 0", formatRupiahAmount(0L))
  }

  @Test
  fun creatorBalanceScreen_displaysInitialBalance_syncsMembers_andHandlesWithdrawal() {
    composeTestRule.setContent {
      AppTheme(darkTheme = false) {
        var events by remember { mutableStateOf(CreatorEventSampleData.initialEvents) }
        var withdrawn by remember { mutableLongStateOf(0L) }

        CreatorBalanceScreen(
          events = events,
          withdrawnAmount = withdrawn,
          onWithdrawConfirmed = { amount, _, _ ->
            withdrawn += amount
          },
          bottomBar = {
            CreatorBottomNav(
              selectedId = "saldo",
              onSelect = {},
            )
          },
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Saldo tersedia").assertIsDisplayed()
    composeTestRule.onNodeWithTag("creator_balance_available_amount").assertTextEquals("Rp 1.080.000")
    composeTestRule.onNodeWithText("Setelah biaya layanan 10%").assertIsDisplayed()
    composeTestRule.onNodeWithText("Riwayat pemasukan").assertIsDisplayed()
    composeTestRule.onNodeWithText("Community E-Sport Sparring Night & Watch Party").assertIsDisplayed()
    composeTestRule.onNodeWithTag("creator_balance_list")
      .performScrollToNode(hasText("24 anggota"))
    composeTestRule.onNodeWithText("24 anggota").assertIsDisplayed()
    composeTestRule.onNodeWithText("+Rp 1.080.000").assertIsDisplayed()

    // Scroll back up to withdraw button & summary card
    composeTestRule.onNodeWithTag("creator_balance_list")
      .performScrollToNode(hasTestTag("creator_balance_summary_card"))

    // Open withdrawal sheet
    composeTestRule.onNodeWithTag("creator_balance_withdraw_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("withdraw_balance_bottom_sheet").assertIsDisplayed()

    // Empty validation
    composeTestRule.onNodeWithTag("withdraw_confirm_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("withdraw_account_error").assertIsDisplayed()

    // Select GoPay & enter number
    composeTestRule.onNodeWithTag("withdraw_destination_gopay").performClick()
    composeTestRule.onNodeWithTag("withdraw_account_input").performTextInput("081234567890")
    composeTestRule.onNodeWithTag("withdraw_confirm_button").performClick()
    composeTestRule.waitForIdle()

    // Balance becomes Rp 0 and snackbar is shown
    composeTestRule.onNodeWithTag("creator_balance_available_amount").assertTextEquals("Rp 0")
    composeTestRule.onNodeWithText("Penarikan Rp 1.080.000 ke GoPay berhasil diproses").assertIsDisplayed()
  }

  @Test
  fun creatorBalanceScreen_updatesWhenApprovedMemberCountIncreases() {
    var addMemberTrigger: (() -> Unit)? = null
    composeTestRule.setContent {
      AppTheme(darkTheme = false) {
        var events by remember { mutableStateOf(CreatorEventSampleData.initialEvents) }
        addMemberTrigger = {
          events = events.map { it.copy(memberCount = it.memberCount + 1) }
        }
        CreatorBalanceScreen(
          events = events,
          withdrawnAmount = 0L,
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("creator_balance_available_amount").assertTextEquals("Rp 1.080.000")
    composeTestRule.onNodeWithText("24 anggota").assertIsDisplayed()

    composeTestRule.runOnUiThread {
      addMemberTrigger?.invoke()
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("creator_balance_available_amount").assertTextEquals("Rp 1.125.000")
    composeTestRule.onNodeWithText("25 anggota").assertIsDisplayed()
    composeTestRule.onNodeWithText("+Rp 1.125.000").assertIsDisplayed()
  }
}
