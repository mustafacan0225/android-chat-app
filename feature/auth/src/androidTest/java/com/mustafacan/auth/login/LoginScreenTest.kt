package com.mustafacan.auth.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mustafacan.core.ui.component.dialog.DialogModel
import com.mustafacan.feature.auth.R
import com.mustafacan.feature.auth.ui.login.LoginScreen
import com.mustafacan.feature.auth.ui.login.LoginUiEvent
import com.mustafacan.feature.auth.ui.login.LoginUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val loginText get() = targetContext.getString(R.string.login)
    private val emailText get() = targetContext.getString(R.string.email)
    private val passwordText get() = targetContext.getString(R.string.password)
    private val navigateToRegisterText get() = targetContext.getString(R.string.navigate_to_register_text)
    private val showPasswordText get() = targetContext.getString(R.string.show_password)

    private val loginButtonMatcher get() = hasText(loginText) and hasClickAction()
    private val loginTitleMatcher get() = hasText(loginText) and !hasClickAction()

    /*@Test
    fun loginScreen_fullUserJourney_visualDemo() {
        println("=== [UI TEST DEMO BASLADI] ===")
        var uiState by mutableStateOf(LoginUiState())

        composeTestRule.setContent {
            LoginScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is LoginUiEvent.EmailChanged -> {
                            uiState = uiState.copy(
                                email = event.email,
                                isLoginButtonEnabled = event.email.isNotBlank() && uiState.password.isNotBlank(),
                            )
                        }
                        is LoginUiEvent.PasswordChanged -> {
                            uiState = uiState.copy(
                                password = event.password,
                                isLoginButtonEnabled = uiState.email.isNotBlank() && event.password.isNotBlank(),
                            )
                        }
                        is LoginUiEvent.TogglePasswordVisibility -> {
                            uiState = uiState.copy(isPasswordVisible = !uiState.isPasswordVisible)
                        }
                        is LoginUiEvent.LoginClicked -> {
                            uiState = uiState.copy(isLoading = true)
                        }
                        else -> {}
                    }
                },
            )
        }

        println("-> Adim 1: Bos Login ekrani yuklendi.")
        Thread.sleep(1500)

        println("-> Adim 2: E-posta girildi: test@example.com")
        composeTestRule.onNodeWithText(emailText).performTextInput("test@example.com")
        Thread.sleep(1500)

        println("-> Adim 3: Sifre girildi: password123")
        composeTestRule.onNodeWithText(passwordText).performTextInput("password123")
        Thread.sleep(1500)

        println("-> Adim 4: Sifre goster/gizle ikonu tiklandi.")
        composeTestRule.onNodeWithContentDescription(showPasswordText).performClick()
        Thread.sleep(1500)

        println("-> Adim 5: Giris Yap butonuna tiklandi -> Loading moduna gecti.")
        composeTestRule.onNode(loginButtonMatcher).performClick()
        Thread.sleep(2000)

        println("-> Adim 6: Hata diyalogu goruntulendi.")
        uiState = uiState.copy(
            isLoading = false,
            dialogModel = DialogModel(message = "E-posta veya sifre hatali!"),
        )
        Thread.sleep(2500)
        println("=== [UI TEST DEMO TAMAMLANDI] ===")
    }*/

    @Test
    fun loginScreen_initialState_displaysFieldsAndDisabledButton() {
        println("-> Test: Baslangic durumunda E-posta, Sifre ve pasif Giris Yap butonu kontrol ediliyor...")
        composeTestRule.setContent {
            LoginScreen(
                uiState = LoginUiState(
                    email = "",
                    password = "",
                    isLoginButtonEnabled = false,
                ),
                onEvent = {},
            )
        }

        composeTestRule.onNode(loginTitleMatcher).assertIsDisplayed()
        composeTestRule.onNodeWithText(emailText).assertIsDisplayed()
        composeTestRule.onNodeWithText(passwordText).assertIsDisplayed()
        composeTestRule.onNodeWithText(navigateToRegisterText).assertIsDisplayed()
        composeTestRule.onNode(loginButtonMatcher).assertIsNotEnabled()
        println("-> BASARILI: Baslangic durumu dogrulandi.")
    }

    @Test
    fun loginScreen_enteringEmailAndPassword_triggersEvents() {
        println("-> Test: E-posta ve sifre yazildiginda Event firlatma kontrol ediliyor...")
        val events = mutableListOf<LoginUiEvent>()

        composeTestRule.setContent {
            LoginScreen(
                uiState = LoginUiState(
                    email = "",
                    password = "",
                ),
                onEvent = { events.add(it) },
            )
        }

        composeTestRule.onNodeWithText(emailText).performTextInput("test@example.com")
        assertEquals(LoginUiEvent.EmailChanged("test@example.com"), events.last())

        composeTestRule.onNodeWithText(passwordText).performTextInput("password123")
        assertEquals(LoginUiEvent.PasswordChanged("password123"), events.last())
        println("-> BASARILI: EmailChanged ve PasswordChanged event'leri dogrulandi.")
    }

    @Test
    fun loginScreen_enabledLoginButton_clickTriggersLoginEvent() {
        println("-> Test: Aktif Giris Yap butonuna tiklandiginda LoginClicked event kontrol ediliyor...")
        var loginClicked = false

        composeTestRule.setContent {
            LoginScreen(
                uiState = LoginUiState(
                    email = "test@example.com",
                    password = "password123",
                    isLoginButtonEnabled = true,
                ),
                onEvent = { event ->
                    if (event is LoginUiEvent.LoginClicked) {
                        loginClicked = true
                    }
                },
            )
        }

        composeTestRule.onNode(loginButtonMatcher)
            .assertIsEnabled()
            .performClick()

        assertTrue(loginClicked)
        println("-> BASARILI: LoginClicked event'i tetiklendi.")
    }

    @Test
    fun loginScreen_clickRegisterText_triggersRegisterEvent() {
        println("-> Test: Kayit Ol yazisina tiklandiginda RegisterClicked event kontrol ediliyor...")
        var registerClicked = false

        composeTestRule.setContent {
            LoginScreen(
                uiState = LoginUiState(),
                onEvent = { event ->
                    if (event is LoginUiEvent.RegisterClicked) {
                        registerClicked = true
                    }
                },
            )
        }

        composeTestRule.onNodeWithText(navigateToRegisterText).performClick()

        assertTrue(registerClicked)
        println("-> BASARILI: RegisterClicked event'i tetiklendi.")
    }

    @Test
    fun loginScreen_togglePasswordVisibility_triggersToggleEvent() {
        println("-> Test: Sifre goster ikonuna tiklandiginda TogglePasswordVisibility event kontrol ediliyor...")
        var toggleClicked = false

        composeTestRule.setContent {
            LoginScreen(
                uiState = LoginUiState(isPasswordVisible = false),
                onEvent = { event ->
                    if (event is LoginUiEvent.TogglePasswordVisibility) {
                        toggleClicked = true
                    }
                },
            )
        }

        composeTestRule.onNodeWithContentDescription(showPasswordText).performClick()

        assertTrue(toggleClicked)
        println("-> BASARILI: TogglePasswordVisibility event'i tetiklendi.")
    }

    @Test
    fun loginScreen_withDialogModel_displaysDialog() {
        println("-> Test: Hata mesajli Dialog gosterimi kontrol ediliyor...")
        val dialogMessage = "Incorrect email or password."

        composeTestRule.setContent {
            LoginScreen(
                uiState = LoginUiState(
                    dialogModel = DialogModel(message = dialogMessage),
                ),
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText(dialogMessage).assertIsDisplayed()
        println("-> BASARILI: Diyalog ekranda goruntulendi.")
    }
}
