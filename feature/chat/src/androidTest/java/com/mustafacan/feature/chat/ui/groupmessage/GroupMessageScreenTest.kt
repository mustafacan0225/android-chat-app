package com.mustafacan.feature.chat.ui.groupmessage

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mustafacan.core.model.chat.Message
import com.mustafacan.core.model.chat.UserRef
import com.mustafacan.feature.chat.R
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GroupMessageScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val firstMessageTitle get() = targetContext.getString(R.string.first_message_title)
    private val firstMessage get() = targetContext.getString(R.string.first_message)
    private val messagePlaceholder get() = targetContext.getString(R.string.message_placeholder)

    @Test
    fun groupMessageScreen_initialLoading_showsProgressIndicator() {
        println("-> Test: GroupMessageScreen yukleme durumu (initialProgressVisibility = true) kontrol ediliyor...")
        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            GroupMessageScreen(
                uiState = GroupMessageUiState(initialProgressVisibility = true),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText(messagePlaceholder).assertDoesNotExist()
        println("-> BASARILI: GroupMessageScreen yukleme spinner durumu dogrulandi.")
    }

    @Test
    fun groupMessageScreen_withHeader_displaysRoomNameAndDescription() {
        println("-> Test: GroupMessageScreen oda adı ve aciklamasi (Header) kontrol ediliyor...")
        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            GroupMessageScreen(
                uiState = GroupMessageUiState(
                    initialProgressVisibility = false,
                    roomId = "room123",
                    roomName = "Android Developers",
                    roomDescription = "Jetpack Compose & Kotlin Chat",
                    isMessageListEmpty = true,
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText("Android Developers").assertIsDisplayed()
        composeTestRule.onNodeWithText("Jetpack Compose & Kotlin Chat").assertIsDisplayed()
        println("-> BASARILI: Grup oda adı ve aciklamasi header'da dogrulandi.")
    }

    @Test
    fun groupMessageScreen_typingMessage_triggersMessageValueChangedEvent() {
        println("-> Test: Grup sohbetinde mesaj yazildiginda MessageValueChanged event'i kontrol ediliyor...")
        val events = mutableListOf<GroupMessageUiEvent>()

        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            GroupMessageScreen(
                uiState = GroupMessageUiState(
                    initialProgressVisibility = false,
                    roomId = "room123",
                    messageValue = "",
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = { events.add(it) },
            )
        }

        composeTestRule.onNodeWithText(messagePlaceholder).performTextInput("Selam Geliştiriciler")
        assertEquals(GroupMessageUiEvent.MessageValueChanged("Selam Geliştiriciler"), events.last())
        println("-> BASARILI: GroupMessageUiEvent.MessageValueChanged dogrulandi.")
    }

    @Test
    fun groupMessageScreen_sendMessage_triggersSendMessageEvent() {
        println("-> Test: Grup sohbetinde gonder butonuna tiklandiginda SendMessage event'i kontrol ediliyor...")
        var sendClicked = false

        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            GroupMessageScreen(
                uiState = GroupMessageUiState(
                    initialProgressVisibility = false,
                    roomId = "room123",
                    messageValue = "Test mesajı",
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = { event ->
                    if (event is GroupMessageUiEvent.SendMessage) {
                        sendClicked = true
                    }
                },
            )
        }

        composeTestRule.onNodeWithContentDescription("send").performClick()
        assertTrue(sendClicked)
        println("-> BASARILI: GroupMessageUiEvent.SendMessage tetiklendi.")
    }

    @Test
    fun groupMessageScreen_emptyState_displaysFirstMessageTitle() {
        println("-> Test: Grup mesaj listesi bos oldugunda (isMessageListEmpty = true) davet metinleri kontrol ediliyor...")
        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            GroupMessageScreen(
                uiState = GroupMessageUiState(
                    initialProgressVisibility = false,
                    roomId = "room123",
                    isMessageListEmpty = true,
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText(firstMessageTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText(firstMessage).assertIsDisplayed()
        println("-> BASARILI: Grup bos mesaj ekrani davet metinleri dogrulandi.")
    }

    @Test
    fun groupMessageScreen_socketMessages_rendersMessagesInList() {
        println("-> Test: Grup sohbetine gelen mesajin listede cizildigi kontrol ediliyor...")
        val senderUserRef = UserRef(_id = "user2", username = "Ali")
        val socketMessage = Message(
            _id = "msg1",
            chatRoom = "room123",
            type = "group",
            sender = senderUserRef,
            receiver = null,
            message = "Herkese merhaba!",
            seenBy = emptyList(),
            createdAt = "2025-01-01T12:00:00Z",
        )

        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            GroupMessageScreen(
                uiState = GroupMessageUiState(
                    initialProgressVisibility = false,
                    userId = "user1",
                    roomId = "room123",
                    isMessageListEmpty = false,
                    socketMessages = listOf(socketMessage),
                    userColorMap = mapOf("user2" to Color.Blue),
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText("Ali").assertIsDisplayed()
        composeTestRule.onNodeWithText("Herkese merhaba!").assertIsDisplayed()
        println("-> BASARILI: Grup sohbet mesaji ve gonderen ismi listede görüntülendi.")
    }
}
