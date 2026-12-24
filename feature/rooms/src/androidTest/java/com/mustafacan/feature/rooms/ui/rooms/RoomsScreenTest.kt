package com.mustafacan.feature.rooms.ui.rooms

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mustafacan.core.model.chat.UserRef
import com.mustafacan.core.model.room.LastMessage
import com.mustafacan.core.ui.model.UserUiModel
import com.mustafacan.feature.rooms.R
import com.mustafacan.feature.rooms.ui.rooms.model.GroupMessageRoomUiModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val roomsTitle get() = targetContext.getString(R.string.rooms_title)

    @Test
    fun roomsScreen_loadingState_showsHeaderTitle() {
        println("-> Test: RoomsScreen yukleme durumu (loading = true) kontrol ediliyor...")
        composeTestRule.setContent {
            val listState = rememberLazyListState()

            RoomsScreen(
                uiState = RoomsUiState(loading = true),
                onEvent = {},
                listState = listState,
            )
        }

        composeTestRule.onNodeWithText(roomsTitle).assertIsDisplayed()
        println("-> BASARILI: RoomsScreen yukleme durumunda baslik görüntülendi.")
    }

    @Test
    fun roomsScreen_errorState_showsErrorViewAndRetryButton() {
        println("-> Test: RoomsScreen hata durumu (hasError = true) ve Retry event'i kontrol ediliyor...")
        var retryTriggered = false

        composeTestRule.setContent {
            val listState = rememberLazyListState()

            RoomsScreen(
                uiState = RoomsUiState(loading = false, hasError = true),
                onEvent = { event ->
                    if (event is RoomsUiEvent.Retry) {
                        retryTriggered = true
                    }
                },
                listState = listState,
            )
        }

        composeTestRule.onNodeWithText(roomsTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText("Tekrar Deneyin", substring = true).performClick()
        assertTrue(retryTriggered)
        println("-> BASARILI: Hata gorunumu ve Tekrar Deneyin eylemi dogrulandi.")
    }

    @Test
    fun roomsScreen_withGroupMessageRooms_rendersRoomItemsAndClickEvent() {
        println("-> Test: RoomsScreen grup odalari listesi ve tiklama event'i kontrol ediliyor...")
        val ownUser = UserUiModel(id = "user1", username = "Mustafa")
        val sender = UserRef(_id = "user2", username = "Ali")

        val room = GroupMessageRoomUiModel(
            id = "room1",
            type = "group",
            name = "Android Türkiye",
            description = "Kotlin ve Compose geliştirmeleri",
            roomImage = null,
            users = listOf(sender),
            lastMessage = LastMessage(
                sender = sender,
                message = "Toplantı saat kaçta?",
                seenBy = emptyList(),
                createdAt = "2025-01-01T12:00:00Z",
            ),
            createdAt = "2025-01-01T12:00:00Z",
            updatedAt = "2025-01-01T12:00:00Z",
        )

        val events = mutableListOf<RoomsUiEvent>()

        composeTestRule.setContent {
            val listState = rememberLazyListState()

            RoomsScreen(
                uiState = RoomsUiState(
                    loading = false,
                    hasError = false,
                    ownUser = ownUser,
                    messageRooms = listOf(room),
                ),
                onEvent = { events.add(it) },
                listState = listState,
            )
        }

        composeTestRule.onNodeWithText("Android Türkiye").assertIsDisplayed()
        composeTestRule.onNodeWithText("Kotlin ve Compose geliştirmeleri").assertIsDisplayed()

        composeTestRule.onNodeWithText("Android Türkiye").performClick()
        assertTrue(events.any { it is RoomsUiEvent.NavigateToGroupMessage })
        println("-> BASARILI: Grup odasi ogesi çizildi ve tiklandiginda NavigateToGroupMessage event'i tetiklendi.")
    }
}
