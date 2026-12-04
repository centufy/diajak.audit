package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.ui.components.CreatorBottomNav
import com.example.ui.creator.CreatorMessageScreen
import com.example.ui.creator.CreatorMessageSegment
import com.example.ui.messages.ChatMessage
import com.example.ui.messages.ChatRoomScreen
import com.example.ui.messages.ChatThread
import com.example.ui.messages.MessageSampleData
import com.example.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CreatorMessageRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun creatorMessageScreen_groupAndMemberSegments_displayExpectedThreadsAndUpdatePreview() {
    composeTestRule.setContent {
      AppTheme(darkTheme = false) {
        var segment by remember { mutableStateOf(CreatorMessageSegment.GRUP) }
        var groupThreads by remember {
          mutableStateOf(
            MessageSampleData.initialGroupThreads.filter { it.eventId == "esport_sparring" },
          )
        }
        var memberThreads by remember {
          mutableStateOf(MessageSampleData.initialCreatorMemberThreads)
        }
        var activeThreadId by remember { mutableStateOf<String?>(null) }

        val activeThread = (groupThreads + memberThreads).firstOrNull { it.id == activeThreadId }
        if (activeThread != null) {
          ChatRoomScreen(
            thread = activeThread,
            preferEmojiAvatar = activeThread.subtitleType == "Grup",
            onBackClick = { activeThreadId = null },
            onSendMessage = { text ->
              val msg = ChatMessage(
                id = "self_${activeThread.messages.size}",
                senderId = "self",
                senderName = "Anggy Saputra",
                senderInitial = "A",
                avatarColor = androidx.compose.ui.graphics.Color(0xFFE61E4D),
                isCreator = true,
                text = text,
                isSelf = true,
              )
              groupThreads = groupThreads.map {
                if (it.id == activeThread.id) it.copy(messages = it.messages + msg) else it
              }
              memberThreads = memberThreads.map {
                if (it.id == activeThread.id) it.copy(messages = it.messages + msg) else it
              }
            },
          )
        } else {
          CreatorMessageScreen(
            groupThreads = groupThreads,
            memberThreads = memberThreads,
            selectedSegment = segment,
            onSegmentSelected = { segment = it },
            onGroupThreadClick = { activeThreadId = it.id },
            onMemberThreadClick = { activeThreadId = it.id },
            bottomBar = {
              CreatorBottomNav(
                selectedId = "pesan",
                onSelect = {},
              )
            },
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("creator_message_segment_grup").assertIsSelected()
    composeTestRule.onNodeWithText("Grup Community E-Sport Sparring Night & Watch Party").assertIsDisplayed()
    composeTestRule.onNodeWithText("Dimas di sini. Sampai ketemu hari H!").assertIsDisplayed()

    // Open group chat
    composeTestRule.onNodeWithTag("creator_message_group_row_group_esport_sparring").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("chat_room_message_list")
      .performScrollToNode(hasText("Selamat datang di grup! Kenalan dulu yuk."))
    composeTestRule.onNodeWithText("Selamat datang di grup! Kenalan dulu yuk.").assertIsDisplayed()
    composeTestRule.onNodeWithTag("chat_room_message_list")
      .performScrollToNode(hasText("Ada yang dari Bandung juga?"))
    composeTestRule.onNodeWithText("Ada yang dari Bandung juga?").assertIsDisplayed()

    // Send reply in group chat
    composeTestRule.onNodeWithTag("chat_room_input_field").performTextInput("Siap ditunggu ya!")
    composeTestRule.onNodeWithTag("chat_room_send_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Siap ditunggu ya!").assertIsDisplayed()

    // Navigate back and verify last message preview updated
    composeTestRule.onNodeWithTag("chat_room_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Siap ditunggu ya!").assertIsDisplayed()

    // Switch to Anggota segment
    composeTestRule.onNodeWithTag("creator_message_segment_anggota").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("creator_message_segment_anggota").assertIsSelected()
    listOf("Rina", "Dimas", "Salsa", "Bagas").forEach { name ->
      composeTestRule.onNodeWithTag("creator_message_thread_list")
        .performScrollToNode(hasText(name))
      composeTestRule.onNodeWithText(name).assertIsDisplayed()
    }

    // Open 1-on-1 member chat with Rina
    composeTestRule.onNodeWithTag("creator_message_thread_list")
      .performScrollToNode(hasText("Rina"))
    composeTestRule.onNodeWithTag("creator_message_member_row_creator_dm_member_rina").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onAllNodesWithText("Rina").assertCountEquals(1)
    composeTestRule.onNodeWithText("Anggota · Community E-Sport Sparring Night & Watch Party").assertIsDisplayed()
    composeTestRule.onNodeWithText("Halo! Aku mau tanya soal ajakannya, boleh?").assertIsDisplayed()
    composeTestRule.onNodeWithTag("chat_room_header_avatar").assertIsDisplayed()
  }

  @Test
  fun chatThread_defaultsPreserveExistingBehavior() {
    val legacyThread = ChatThread(
      id = "legacy",
      eventId = "ev",
      title = "Legacy",
      subtitleType = "Grup",
      segment = com.example.ui.messages.MessageSegment.GRUP,
      gradientColors = emptyList(),
      messages = emptyList(),
    )
    assertTrue(legacyThread.showSenderLabels)
    assertEquals(1, legacyThread.subtitleMaxLines)
  }
}
