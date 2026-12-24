package com.mustafacan.auth.register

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
import com.mustafacan.feature.auth.ui.register.RegisterScreen
import com.mustafacan.feature.auth.ui.register.RegisterUiEvent
import com.mustafacan.feature.auth.ui.register.RegisterUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val registerText get() = targetContext.getString(R.string.register)
    private val usernameText get() = targetContext.getString(R.string.username)
    private val emailText get() = targetContext.getString(R.string.email)
    private val passwordText get() = targetContext.getString(R.string.password)
    private val navigateToLoginText get() = targetContext.getString(R.string.navigate_to_login_text)
    private val showPasswordText get() = targetContext.getString(R.string.show_password)

    private val registerButtonMatcher get() = hasText(registerText) and hasClickAction()
    private val registerTitleMatcher get() = hasText(registerText) and !hasClickAction()

    @Test
    fun registerScreen_fullUserJourney_visualDemo() {
        var uiState by mutableStateOf(RegisterUiState())

        composeTestRule.setContent {
            RegisterScreen(
                uiState = uiState,
                onEvent = { event ->
                    when (event) {
                        is RegisterUiEvent.UserNameChanged -> {
                            uiState = uiState.copy(
                                username = event.username,
                                isRegisterButtonEnabled = event.username.isNotBlank() && uiState.email.isNotBlank() && uiState.password.isNotBlank(),
                            )
                        }
                        is RegisterUiEvent.EmailChanged -> {
                            uiState = uiState.copy(
                                email = event.email,
                                isRegisterButtonEnabled = uiState.username.isNotBlank() && event.email.isNotBlank() && uiState.password.isNotBlank(),
                            )
                        }
                        is RegisterUiEvent.PasswordChanged -> {
                            uiState = uiState.copy(
                                password = event.password,
                                isRegisterButtonEnabled = uiState.username.isNotBlank() && uiState.email.isNotBlank() && event.password.isNotBlank(),
                            )
                        }
                        is RegisterUiEvent.TogglePasswordVisibility -> {
                            uiState = uiState.copy(isPasswordVisible = !uiState.isPasswordVisible)
                        }
                        is RegisterUiEvent.RegisterClicked -> {
                            uiState = uiState.copy(isLoading = true)
                        }
                        else -> {}
                    }
                },
            )
        }

        // Adım 1: Boş ekranı göster
        Thread.sleep(1500)

        // Adım 2: Kullanıcı adı yaz
        composeTestRule.onNodeWithText(usernameText).performTextInput("john_doe")
        Thread.sleep(1500)

        // Adım 3: E-posta yaz
        composeTestRule.onNodeWithText(emailText).performTextInput("john@example.com")
        Thread.sleep(1500)

        // Adım 4: Şifre yaz
        composeTestRule.onNodeWithText(passwordText).performTextInput("password123")
        Thread.sleep(1500)

        // Adım 5: Şifreyi göster/gizle ikonu
        composeTestRule.onNodeWithContentDescription(showPasswordText).performClick()
        Thread.sleep(1500)

        // Adım 6: Kayıt Ol butonuna tıkla (Loading durumunu göster)
        composeTestRule.onNode(registerButtonMatcher).performClick()
        Thread.sleep(2000)

        // Adım 7: Hata Diyaloğu çıkar
        uiState = uiState.copy(
            isLoading = false,
            dialogModel = DialogModel(message = "Kullanıcı zaten mevcut!"),
        )
        Thread.sleep(2500)
    }

    @Test
    fun registerScreen_initialState_displaysFieldsAndDisabledButton() {
        composeTestRule.setContent {
            RegisterScreen(
                uiState = RegisterUiState(
                    username = "",
                    email = "",
                    password = "",
                    isRegisterButtonEnabled = false,
                ),
                onEvent = {},
            )
        }

        composeTestRule.onNode(registerTitleMatcher).assertIsDisplayed()
        composeTestRule.onNodeWithText(usernameText).assertIsDisplayed()
        composeTestRule.onNodeWithText(emailText).assertIsDisplayed()
        composeTestRule.onNodeWithText(passwordText).assertIsDisplayed()
        composeTestRule.onNodeWithText(navigateToLoginText).assertIsDisplayed()
        composeTestRule.onNode(registerButtonMatcher).assertIsNotEnabled()
    }

    @Test
    fun registerScreen_enteringInput_triggersEvents() {
        val events = mutableListOf<RegisterUiEvent>()

        composeTestRule.setContent {
            RegisterScreen(
                uiState = RegisterUiState(),
            ) { events.add(it) }
        }

        composeTestRule.onNodeWithText(usernameText).performTextInput("john_doe")
        assertEquals(RegisterUiEvent.UserNameChanged("john_doe"), events.last())

        composeTestRule.onNodeWithText(emailText).performTextInput("john@example.com")
        assertEquals(RegisterUiEvent.EmailChanged("john@example.com"), events.last())

        composeTestRule.onNodeWithText(passwordText).performTextInput("password123")
        assertEquals(RegisterUiEvent.PasswordChanged("password123"), events.last())
    }

    @Test
    fun registerScreen_enabledRegisterButton_clickTriggersRegisterEvent() {
        var registerClicked = false

        composeTestRule.setContent {
            RegisterScreen(
                uiState = RegisterUiState(
                    username = "john_doe",
                    email = "john@example.com",
                    password = "password123",
                    isRegisterButtonEnabled = true,
                ),
                onEvent = { event ->
                    if (event is RegisterUiEvent.RegisterClicked) {
                        registerClicked = true
                    }
                },
            )
        }

        composeTestRule.onNode(registerButtonMatcher)
            .assertIsEnabled()
            .performClick()

        assertTrue(registerClicked)
    }

    @Test
    fun registerScreen_clickLoginText_triggersLoginEvent() {
        var loginClicked = false

        composeTestRule.setContent {
            RegisterScreen(
                uiState = RegisterUiState(),
                onEvent = { event ->
                    if (event is RegisterUiEvent.LoginClicked) {
                        loginClicked = true
                    }
                },
            )
        }

        composeTestRule.onNodeWithText(navigateToLoginText).performClick()

        assertTrue(loginClicked)
    }

    @Test
    fun registerScreen_togglePasswordVisibility_triggersToggleEvent() {
        var toggleClicked = false

        composeTestRule.setContent {
            RegisterScreen(
                uiState = RegisterUiState(isPasswordVisible = false),
                onEvent = { event ->
                    if (event is RegisterUiEvent.TogglePasswordVisibility) {
                        toggleClicked = true
                    }
                },
            )
        }

        composeTestRule.onNodeWithContentDescription(showPasswordText).performClick()

        assertTrue(toggleClicked)
    }

    @Test
    fun registerScreen_withDialogModel_displaysDialog() {
        val dialogMessage = "User already exists."

        composeTestRule.setContent {
            RegisterScreen(
                uiState = RegisterUiState(
                    dialogModel = DialogModel(message = dialogMessage),
                ),
                onEvent = {},
            )
        }

        composeTestRule.onNodeWithText(dialogMessage).assertIsDisplayed()
    }
}
