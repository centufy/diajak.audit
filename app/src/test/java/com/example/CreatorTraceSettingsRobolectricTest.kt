package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ui.components.CreatorBottomNav
import com.example.ui.creator.CreatorTraceScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.theme.AppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CreatorTraceSettingsRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun creatorTrace_settingsButtonOpensProfileMenuWithSwitchToUserModeButton() {
    var switchedToUserMode = false

    composeTestRule.setContent {
      AppTheme(darkTheme = false) {
        var showProfileMenu by remember { mutableStateOf(false) }

        if (showProfileMenu) {
          ProfileScreen(
            switchModeLabel = "Pindah ke mode diajak",
            onBackClick = { showProfileMenu = false },
            onSwitchToCreatorMode = { switchedToUserMode = true },
            bottomBar = {
              CreatorBottomNav(
                selectedId = "jejak",
                onSelect = {},
              )
            },
          )
        } else {
          CreatorTraceScreen(
            onSettingsClick = { showProfileMenu = true },
            bottomBar = {
              CreatorBottomNav(
                selectedId = "jejak",
                onSelect = {},
              )
            },
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("creator_trace_switch_user_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("creator_trace_settings_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("creator_trace_settings_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Profil").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_switch_creator_button").assertIsDisplayed()
    composeTestRule.onNodeWithText("Pindah ke mode diajak").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_back_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("creator_trace_settings_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("creator_trace_settings_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("profile_switch_creator_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(switchedToUserMode)
  }
}
