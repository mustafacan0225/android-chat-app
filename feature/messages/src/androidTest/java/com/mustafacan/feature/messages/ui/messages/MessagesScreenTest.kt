package com.mustafacan.feature.messages.ui.messages

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mustafacan.core.model.chat.UserRef
import com.mustafacan.core.model.room.LastMessage
import com.mustafacan.feature.messages.R
import com.mustafacan.feature.messages.ui.messages.model.DirectMessageRoomUiModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MessagesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val messagesTitle get() = targetContext.getString(R.string.messages_title)
    private val messagesEmptyTitle get() = targetContext.getString(R.string.messages_empty_title)
    private val messagesEmptyDescription get() = targetContext.getString(R.string.messages_empty_description)

    @Test
    fun messagesScreen_loadingState_showsHeaderTitle() {
        println("-> Test: MessagesScreen yukleme durumu (loading = true) kontrol ediliyor...")
        composeTestRule.setContent {
            MessagesScreen(
                uiState = MessagesUiState(loading = true),
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText(messagesTitle).assertIsDisplayed()
        println("-> BASARILI: Yukleme durumunda mesajlar basligi goruntulendi.")
    }

    @Test
    fun messagesScreen_errorState_showsErrorViewAndRetryButton() {
        println("-> Test: MessagesScreen hata durumu (hasError = true) ve Retry event'i kontrol ediliyor...")
        var retryTriggered = false

        composeTestRule.setContent {
            MessagesScreen(
                uiState = MessagesUiState(loading = false, hasError = true),
                onEvent = { event ->
                    if (event is MessagesUiEvent.Retry) {
                        retryTriggered = true
                    }
                },
            )
        }

        composeTestRule.onNodeWithText(messagesTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText("Tekrar Deneyin", substring = true).performClick()
        assertTrue(retryTriggered)
        println("-> BASARILI: Hata gorunumu ve Tekrar Deneyin eylemi dogrulandi.")
    }

    @Test
    fun messagesScreen_emptyState_showsEmptyMessageScreen() {
        println("-> Test: MessagesScreen mesaj odasi olmadiginda (messageRooms = empty) bos ekran kontrol ediliyor...")
        composeTestRule.setContent {
            MessagesScreen(
                uiState = MessagesUiState(loading = false, hasError = false, messageRooms = emptyList()),
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText(messagesEmptyTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText(messagesEmptyDescription).assertIsDisplayed()
        println("-> BASARILI: Bos mesajlar ekrani başlığı ve açıklaması doğrulandı.")
    }

    @Test
    fun messagesScreen_withMessageRooms_rendersRoomItemsAndClickEvent() {
        println("-> Test: MessagesScreen mesaj odalari listesi ve tiklama event'i kontrol ediliyor...")
        val user1 = UserRef(_id = "user1", username = "Mustafa")
        val user2 = UserRef(_id = "user2", username = "Zeynep")

        val room = DirectMessageRoomUiModel(
            id = "room1",
            type = "direct",
            users = listOf(user1, user2),
            lastMessage = LastMessage(
                sender = user2,
                message = "Nasılsın?",
                seenBy = emptyList(),
                createdAt = "2025-01-01T12:00:00Z",
            ),
            createdAt = "2025-01-01T12:00:00Z",
            updatedAt = "2025-01-01T12:00:00Z",
        )

        val events = mutableListOf<MessagesUiEvent>()

        composeTestRule.setContent {
            MessagesScreen(
                uiState = MessagesUiState(
                    loading = false,
                    hasError = false,
                    userId = "user1",
                    messageRooms = listOf(room),
                ),
                onEvent = { events.add(it) },
            )
        }

        composeTestRule.onNodeWithText("Zeynep").assertIsDisplayed()
        composeTestRule.onNodeWithText("(Zeynep): Nasılsın?", substring = true).assertIsDisplayed()

        composeTestRule.onNodeWithText("Zeynep").performClick()
        assertTrue(events.any { it is MessagesUiEvent.NavigateToDirectMessage })
        println("-> BASARILI: Mesaj odasi ögesi listede çizildi ve tıklandığında yönlendirme event'i tetiklendi.")
    }
}
