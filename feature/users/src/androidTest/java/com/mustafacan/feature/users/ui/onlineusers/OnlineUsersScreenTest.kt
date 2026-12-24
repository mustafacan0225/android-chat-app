package com.mustafacan.feature.users.ui.onlineusers

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mustafacan.core.model.socket.SocketConnectionState
import com.mustafacan.core.model.users.User
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OnlineUsersScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun onlineUsersScreen_connectedState_rendersHeaderAndUserList() {
        println("-> Test: OnlineUsersScreen baglantisi var iken kullanici listesi cizimi kontrol ediliyor...")
        val user1 = User(id = "user2", username = "Deniz")
        val user2 = User(id = "user3", username = "Ece")

        composeTestRule.setContent {
            OnlineUsersScreen(
                uiState = OnlineUsersUiState(
                    titleOnlineUsers = "Çevrimiçi Kullanıcılar",
                    socketConnectionState = SocketConnectionState.CONNECTED,
                    onlineUsers = listOf(user1, user2),
                    userId = "user1",
                ),
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText("Çevrimiçi Kullanıcılar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Deniz").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ece").assertIsDisplayed()
        println("-> BASARILI: Cevrimici kullanicilar ekranda cizildi.")
    }

    @Test
    fun onlineUsersScreen_searchQuery_triggersSearchEvent() {
        println("-> Test: OnlineUsersScreen arama çubuğunda arama yapildiginda Search event'i kontrol ediliyor...")
        val user1 = User(id = "user2", username = "Deniz")
        val events = mutableListOf<OnlineUsersUiEvent>()

        composeTestRule.setContent {
            OnlineUsersScreen(
                uiState = OnlineUsersUiState(
                    titleOnlineUsers = "Çevrimiçi Kullanıcılar",
                    socketConnectionState = SocketConnectionState.CONNECTED,
                    onlineUsers = listOf(user1),
                    searchedText = "",
                    userId = "user1",
                ),
                onEvent = { events.add(it) },
            )
        }

        composeTestRule.onNodeWithText("Arama Yapın", substring = true).performTextInput("Deniz")
        assertTrue(events.any { it is OnlineUsersUiEvent.Search })
        println("-> BASARILI: Arama cubuguna yazildiginda Search event'i tetiklendi.")
    }

    @Test
    fun onlineUsersScreen_clickUserItem_triggersNavigateToDirectMessage() {
        println("-> Test: OnlineUsersScreen kullanici ögesine tiklandiginda NavigateToDirectMessage event'i kontrol ediliyor...")
        val user1 = User(id = "user2", username = "Deniz")
        val events = mutableListOf<OnlineUsersUiEvent>()

        composeTestRule.setContent {
            OnlineUsersScreen(
                uiState = OnlineUsersUiState(
                    titleOnlineUsers = "Çevrimiçi Kullanıcılar",
                    socketConnectionState = SocketConnectionState.CONNECTED,
                    onlineUsers = listOf(user1),
                    userId = "user1",
                ),
                onEvent = { events.add(it) },
            )
        }

        composeTestRule.onNodeWithText("Deniz").performClick()
        assertTrue(events.any { it is OnlineUsersUiEvent.NavigateToDirectMessage })
        println("-> BASARILI: Kullanici ögesine tiklandiginda NavigateToDirectMessage event'i tetiklendi.")
    }
}
