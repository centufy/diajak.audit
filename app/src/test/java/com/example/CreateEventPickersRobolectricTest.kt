package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.ui.creator.CreateEventScreen
import com.example.ui.theme.AppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CreateEventPickersRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun photoPreview_addSwitchCoverAndRemove_updatesCountAndCover() {
    composeTestRule.setContent {
      AppTheme(darkTheme = false) {
        CreateEventScreen(
          onBackClick = {},
          onSubmit = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("create_event_photo_subtitle")
      .assertTextContains("0 dipilih", substring = true)

    // Add 3 photos
    composeTestRule.onNodeWithTag("create_event_add_photo_button").performClick()
    composeTestRule.onNodeWithTag("create_event_add_photo_button").performClick()
    composeTestRule.onNodeWithTag("create_event_add_photo_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("create_event_photo_subtitle")
      .assertTextContains("3 dipilih", substring = true)
    composeTestRule.onNodeWithTag("create_event_cover_badge", useUnmergedTree = true)
      .assertIsDisplayed()

    // Tap second photo to switch cover
    composeTestRule.onNodeWithTag("create_event_photo_card_draft_photo_2")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("create_event_cover_badge", useUnmergedTree = true)
      .assertIsDisplayed()

    // Remove second photo
    composeTestRule.onNodeWithTag("create_event_remove_photo_draft_photo_2", useUnmergedTree = true)
      .performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("create_event_photo_subtitle")
      .assertTextContains("2 dipilih", substring = true)
  }

  @Test
  fun categoryAndBenefitPickers_multiSelectAndCustomAdd_updateCreateEventRows() {
    composeTestRule.setContent {
      AppTheme(darkTheme = false) {
        CreateEventScreen(
          onBackClick = {},
          onSubmit = {},
        )
      }
    }

    composeTestRule.waitForIdle()

    // Open SelectCategoryScreen
    composeTestRule.onNodeWithTag("create_event_row_category").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("select_category_chip_kebugaran").performClick()
    composeTestRule.onNodeWithTag("select_category_chip_hiking").performClick()
    composeTestRule.onNodeWithTag("select_category_chip_fotografi").performClick()
    composeTestRule.onNodeWithTag("select_category_chip_kebugaran").assertIsSelected()
    composeTestRule.onNodeWithTag("select_category_save_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("create_event_row_category")
      .assertTextContains("Kebugaran, Hiking, Fotografi", substring = true)

    // Open SelectBenefitScreen
    composeTestRule.onNodeWithTag("create_event_row_benefit").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("select_benefit_chip_air_mineral_gratis").performClick()
    composeTestRule.onNodeWithTag("select_benefit_custom_input").performTextInput("Parkir gratis")
    composeTestRule.onNodeWithTag("select_benefit_add_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("select_benefit_chip_parkir_gratis").assertIsSelected()
    composeTestRule.onNodeWithTag("select_benefit_save_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("create_event_row_benefit")
      .assertTextContains("Air mineral gratis, Parkir gratis", substring = true)
  }

  @Test
  fun scheduleAndLocationPickers_multiMonthCalendarAndCoordHint_updateCreateEventRows() {
    var submittedSchedule = ""
    var submittedLocation = ""

    composeTestRule.setContent {
      AppTheme(darkTheme = false) {
        CreateEventScreen(
          onBackClick = {},
          onSubmit = { result ->
            submittedSchedule = result.schedule
            submittedLocation = result.location
          },
        )
      }
    }

    composeTestRule.waitForIdle()

    // Enter title and category so submit succeeds later
    composeTestRule.onNodeWithTag("create_event_title_input").performScrollTo().performTextInput("Hiking Pagi")
    composeTestRule.onNodeWithTag("create_event_row_category").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("select_category_chip_hiking").performClick()
    composeTestRule.onNodeWithTag("select_category_save_button").performClick()
    composeTestRule.waitForIdle()

    // Open SelectScheduleScreen
    composeTestRule.onNodeWithTag("create_event_row_schedule").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Past date (1 Des 2026) should not be selectable
    composeTestRule.onNodeWithTag("schedule_day_2026_12_1").performClick()
    composeTestRule.onNodeWithTag("select_schedule_count_label")
      .assertTextContains("0 tanggal terpilih", substring = true)

    // Select 10 Des 2026 and navigate to Jan 2027 to select 5 Jan 2027
    composeTestRule.onNodeWithTag("schedule_day_2026_12_10").performClick()
    composeTestRule.onNodeWithTag("select_schedule_next_month").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("select_schedule_month_label")
      .assertTextContains("Januari 2027", substring = true)
    composeTestRule.onNodeWithTag("schedule_day_2027_1_5").performClick()
    composeTestRule.onNodeWithTag("select_schedule_count_label")
      .assertTextContains("2 tanggal terpilih", substring = true)

    composeTestRule.onNodeWithTag("select_schedule_save_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("create_event_row_schedule")
      .assertTextContains("2 tanggal · 13.00–17.00 WIB", substring = true)

    // Open SelectLocationScreen
    composeTestRule.onNodeWithTag("create_event_row_location").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("select_location_coord_label")
      .assertTextContains("-6.20686, 106.84546", substring = true)
    composeTestRule.onNodeWithTag("select_location_name_input").performTextInput("Taman Kota")
    composeTestRule.onNodeWithTag("select_location_save_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("create_event_row_location")
      .assertTextContains("Taman Kota", substring = true)

    // Submit form
    composeTestRule.onNodeWithTag("create_event_submit_button").performClick()
    composeTestRule.waitForIdle()

    assertTrue(submittedSchedule.contains("2 tanggal"))
    assertTrue(submittedLocation == "Taman Kota")
  }
}
