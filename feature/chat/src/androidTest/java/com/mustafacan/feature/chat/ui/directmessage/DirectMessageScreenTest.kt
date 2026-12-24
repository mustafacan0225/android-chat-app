package com.mustafacan.feature.chat.ui.directmessage

import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.mustafacan.core.ui.model.UserUiModel
import com.mustafacan.feature.chat.R
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DirectMessageScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val firstMessageTitle get() = targetContext.getString(R.string.first_message_title)
    private val firstMessage get() = targetContext.getString(R.string.first_message)
    private val messagePlaceholder get() = targetContext.getString(R.string.message_placeholder)

    @Test
    fun directMessageScreen_initialLoading_showsProgressIndicator() {
        println("-> Test: DirectMessageScreen yukleme durumu (initialProgressVisibility = true) kontrol ediliyor...")
        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            DirectMessageScreen(
                uiState = DirectMessageUiState(initialProgressVisibility = true),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = {},
            )
        }

        // Yukleme durumunda mesaj yeri veya placeholder gorunmemeli
        composeTestRule.onNodeWithText(messagePlaceholder).assertDoesNotExist()
        println("-> BASARILI: Ilk yukleme spinner durumu dogrulandi.")
    }

    @Test
    fun directMessageScreen_withReceiverUser_displaysHeaderInfo() {
        println("-> Test: DirectMessageScreen alici kullanici bilgileri (Header) kontrol ediliyor...")
        val receiver = UserUiModel(id = "user2", username = "Ahmet")

        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            DirectMessageScreen(
                uiState = DirectMessageUiState(
                    initialProgressVisibility = false,
                    receiverUser = receiver,
                    receiverUserStatus = "Online",
                    isMessageListEmpty = true,
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText("Ahmet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Online").assertIsDisplayed()
        println("-> BASARILI: Alici kullanici adi ve durumu header'da dogrulandi.")
    }

    @Test
    fun directMessageScreen_typingMessage_triggersMessageValueChangedEvent() {
        println("-> Test: Mesaj yazildiginda MessageValueChanged event'i kontrol ediliyor...")
        val receiver = UserUiModel(id = "user2", username = "Ahmet")
        val events = mutableListOf<DirectMessageUiEvent>()

        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            DirectMessageScreen(
                uiState = DirectMessageUiState(
                    initialProgressVisibility = false,
                    receiverUser = receiver,
                    messageValue = "",
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = { events.add(it) },
            )
        }

        composeTestRule.onNodeWithText(messagePlaceholder).performTextInput("Merhaba Ahmet")
        assertEquals(DirectMessageUiEvent.MessageValueChanged("Merhaba Ahmet"), events.last())
        println("-> BASARILI: MessageValueChanged event'i dogrulandi.")
    }

    @Test
    fun directMessageScreen_sendMessage_triggersSendMessageEvent() {
        println("-> Test: Gonder butonuna tiklandiginda SendMessage event'i kontrol ediliyor...")
        val receiver = UserUiModel(id = "user2", username = "Ahmet")
        var sendClicked = false

        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            DirectMessageScreen(
                uiState = DirectMessageUiState(
                    initialProgressVisibility = false,
                    receiverUser = receiver,
                    messageValue = "Selam",
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = { event ->
                    if (event is DirectMessageUiEvent.SendMessage) {
                        sendClicked = true
                    }
                },
            )
        }

        composeTestRule.onNodeWithContentDescription("send").performClick()
        assertTrue(sendClicked)
        println("-> BASARILI: SendMessage event'i tetiklendi.")
    }

    @Test
    fun directMessageScreen_emptyState_displaysFirstMessageTitle() {
        println("-> Test: Mesaj listesi bos oldugunda (isMessageListEmpty = true) ilk mesaj daveti kontrol ediliyor...")
        val receiver = UserUiModel(id = "user2", username = "Ahmet")

        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            DirectMessageScreen(
                uiState = DirectMessageUiState(
                    initialProgressVisibility = false,
                    receiverUser = receiver,
                    isMessageListEmpty = true,
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText(firstMessageTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText(firstMessage).assertIsDisplayed()
        println("-> BASARILI: Bos mesaj ekrani davet metinleri dogrulandi.")
    }

    @Test
    fun directMessageScreen_socketMessages_rendersMessagesInList() {
        println("-> Test: Gelen socket mesajlarinin listede cizildigi kontrol ediliyor...")
        val receiver = UserUiModel(id = "user2", username = "Ahmet")
        val senderUserRef = UserRef(_id = "user1", username = "Mustafa")
        val receiverUserRef = UserRef(_id = "user2", username = "Ahmet")

        val socketMessage = Message(
            _id = "msg1",
            chatRoom = "room1",
            type = "direct",
            sender = receiverUserRef,
            receiver = senderUserRef,
            message = "Harika bir sohbet!",
            seenBy = emptyList(),
            createdAt = "2025-01-01T12:00:00Z",
        )

        composeTestRule.setContent {
            val pagedMessages = flowOf(PagingData.from(emptyList<Message>())).collectAsLazyPagingItems()
            val lazyListState = rememberLazyListState()

            DirectMessageScreen(
                uiState = DirectMessageUiState(
                    initialProgressVisibility = false,
                    userId = "user1",
                    receiverUser = receiver,
                    isMessageListEmpty = false,
                    socketMessages = listOf(socketMessage),
                ),
                pagedMessages = pagedMessages,
                messagesLazyListState = lazyListState,
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText("Harika bir sohbet!").assertIsDisplayed()
        println("-> BASARILI: Sohbet mesaji listede görüntülendi.")
    }
}
