package com.mustafacan.auth.login

import android.content.Context
import app.cash.turbine.test
import com.mustafacan.core.domain.usecase.api.LoginUseCase
import com.mustafacan.core.model.auth.AuthUser
import com.mustafacan.core.model.auth.LoginRequest
import com.mustafacan.core.model.error.BackendError
import com.mustafacan.core.model.error.CustomNetworkError
import com.mustafacan.feature.auth.R
import com.mustafacan.auth.util.MainCoroutineRule
import com.mustafacan.feature.auth.ui.login.LoginUiEffect
import com.mustafacan.feature.auth.ui.login.LoginUiEvent
import com.mustafacan.feature.auth.ui.login.LoginViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
@RunWith(MockitoJUnitRunner::class)
class LoginViewModelTest {

    @get:Rule
    val mainCoroutineRule = MainCoroutineRule()
    @Mock
    private lateinit var loginUseCase: LoginUseCase

    @Mock
    private lateinit var context: Context

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        viewModel = LoginViewModel(context, loginUseCase)
    }

    @Test
    fun `EmailChanged event should update email in state and button enabled status`() = runTest {
        val newEmail = "test@test.com"
        viewModel.sendEvent(LoginUiEvent.EmailChanged(newEmail))

        val currentState = viewModel.uiState.value
        assertEquals(newEmail, currentState.email)
        assertFalse(currentState.isLoginButtonEnabled)

        viewModel.sendEvent(LoginUiEvent.PasswordChanged("password"))
        assertTrue(viewModel.uiState.value.isLoginButtonEnabled)
    }

    @Test
    fun `PasswordChanged event should update password in state and button enabled status`() = runTest {
        val newPassword = "password123"
        viewModel.sendEvent(LoginUiEvent.PasswordChanged(newPassword))

        val currentState = viewModel.uiState.value
        assertEquals(newPassword, currentState.password)
        assertFalse(currentState.isLoginButtonEnabled)

        viewModel.sendEvent(LoginUiEvent.EmailChanged("test@test.com"))
        assertTrue(viewModel.uiState.value.isLoginButtonEnabled)
    }

    @Test
    fun `TogglePasswordVisibility event should toggle isPasswordVisible`() = runTest {
        val initialState = viewModel.uiState.value.isPasswordVisible
        viewModel.sendEvent(LoginUiEvent.TogglePasswordVisibility)
        assertEquals(!initialState, viewModel.uiState.value.isPasswordVisible)
    }

    @Test
    fun `RegisterClicked event should send NavigateToRegister effect`() = runTest {
        viewModel.uiEffect.test {
            viewModel.sendEvent(LoginUiEvent.RegisterClicked)
            assertEquals(LoginUiEffect.NavigateToRegister, awaitItem())
        }
    }

    @Test
    fun `LoginClicked with successful login should navigate to home`() = runTest {
        val request = LoginRequest("test@test.com", "password")
        val authUser = AuthUser("1", "test", "test@test.com")
        whenever(loginUseCase.invoke(request)).thenReturn(Result.success(authUser))

        viewModel.sendEvent(LoginUiEvent.EmailChanged(request.email))
        viewModel.sendEvent(LoginUiEvent.PasswordChanged(request.password))

        viewModel.uiEffect.test {
            viewModel.sendEvent(LoginUiEvent.LoginClicked)

            assertTrue(viewModel.uiState.value.isLoading)
            mainCoroutineRule.dispatcher.scheduler.advanceUntilIdle() // Process coroutine and advance past delay
            assertFalse(viewModel.uiState.value.isLoading)

            assertEquals(LoginUiEffect.NavigateToHome, awaitItem())
        }
    }

    @Test
    fun `LoginClicked with incorrect credentials should show 400 error dialog`() = runTest {
        val request = LoginRequest("test@test.com", "wrongpassword")
        val error = BackendError.Error("invalid credentials", 400)
        val errorMessage = "Incorrect email or password."
        whenever(loginUseCase.invoke(request)).thenReturn(Result.failure(error))
        whenever(context.getString(R.string.incorrect_auth)).thenReturn(errorMessage)

        viewModel.sendEvent(LoginUiEvent.EmailChanged(request.email))
        viewModel.sendEvent(LoginUiEvent.PasswordChanged(request.password))

        viewModel.sendEvent(LoginUiEvent.LoginClicked)

        mainCoroutineRule.dispatcher.scheduler.advanceUntilIdle()

        val dialog = viewModel.uiState.value.dialogModel
        assertEquals(errorMessage, dialog?.message)

        // Dismiss dialog
        viewModel.sendEvent(LoginUiEvent.DismissDialog)
        assertNull(viewModel.uiState.value.dialogModel)
    }

    @Test
    fun `LoginClicked with network error should show generic error dialog`() = runTest {
        val request = LoginRequest("test@test.com", "password")
        val error = CustomNetworkError.Network("No connection")
        val genericErrorMessage = "A network error occurred."

        // Use Case'in hata dönmesini sağlıyoruz
        whenever(loginUseCase.invoke(any())).thenReturn(Result.failure(error))

        // ErrorHandler'ı mock'lamak yerine, context'in getString çağrısına cevap vermesini sağlıyoruz
        whenever(context.getString(any())).thenReturn(genericErrorMessage)

        viewModel.sendEvent(LoginUiEvent.EmailChanged(request.email))
        viewModel.sendEvent(LoginUiEvent.PasswordChanged(request.password))

        viewModel.sendEvent(LoginUiEvent.LoginClicked)

        mainCoroutineRule.dispatcher.scheduler.advanceUntilIdle()

        assertEquals(genericErrorMessage, viewModel.uiState.value.dialogModel?.message)
    }
}