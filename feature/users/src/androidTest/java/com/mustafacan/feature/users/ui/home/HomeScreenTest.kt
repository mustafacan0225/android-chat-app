package com.mustafacan.feature.users.ui.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mustafacan.core.model.socket.SocketConnectionState
import com.mustafacan.core.model.users.User
import com.mustafacan.core.ui.R
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val allUsersTitle get() = targetContext.getString(R.string.all_users)

    @Test
    fun homeScreen_onlineUsersConnected_rendersOnlineUserItems() {
        println("-> Test: HomeScreen cevrimici kullanicilarin (OnlineUsers) cizimi kontrol ediliyor...")
        val onlineUser = User(id = "user2", username = "Ahmet")

        composeTestRule.setContent {
            val allUsers = flowOf(PagingData.from(emptyList<User>())).collectAsLazyPagingItems()

            HomeScreen(
                uiState = HomeUiState(
                    titleOnlineUsers = "Çevrimiçi Kullanıcılar",
                    socketConnectionState = SocketConnectionState.CONNECTED,
                    onlineUsers = listOf(onlineUser),
                    userId = "user1",
                ),
                onEvent = {},
                allUsers = allUsers,
            )
        }

        composeTestRule.onNodeWithText("Çevrimiçi Kullanıcılar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ahmet").assertIsDisplayed()
        println("-> BASARILI: Cevrimici kullanici ismi ve baslik ekranda görüntülendi.")
    }

    @Test
    fun homeScreen_allUsersLoaded_rendersUsersListAndClickEvent() {
        println("-> Test: HomeScreen tum kullanicilar (AllUsers) listesi ve tiklama event'i kontrol ediliyor...")
        val user1 = User(id = "user1", username = "Mustafa")
        val user2 = User(id = "user2", username = "Merve")

        val events = mutableListOf<HomeUiEvent>()

        composeTestRule.setContent {
            val allUsers = flowOf(PagingData.from(listOf(user1, user2))).collectAsLazyPagingItems()

            HomeScreen(
                uiState = HomeUiState(
                    titleOnlineUsers = "Çevrimiçi Kullanıcılar",
                    socketConnectionState = SocketConnectionState.CONNECTED,
                    isLoadingAllUsers = false,
                    userId = "user1",
                ),
                onEvent = { events.add(it) },
                allUsers = allUsers,
            )
        }

        composeTestRule.onNodeWithText(allUsersTitle).assertIsDisplayed()
        composeTestRule.onNodeWithText("Merve").assertIsDisplayed()

        composeTestRule.onNodeWithText("Merve").performClick()
        assertTrue(events.any { it is HomeUiEvent.NavigateToDirectMessage })
        println("-> BASARILI: Tüm kullanicilar listesi cizildi ve Merve ögesine tıklandığında sohbet başlatma event'i tetiklendi.")
    }
}
