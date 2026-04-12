package com.mustafacan.core.domain.usecase.api

import com.mustafacan.core.domain.repository.api.AuthRepository
import com.mustafacan.core.domain.usecase.datastore.SaveLocalUserUseCase
import com.mustafacan.core.model.auth.AuthUser
import com.mustafacan.core.model.auth.LoginRequest
import com.mustafacan.core.model.error.BackendError
import com.mustafacan.core.model.error.BusinessLogicError
import com.mustafacan.core.model.error.CustomNetworkError
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

@RunWith(MockitoJUnitRunner::class)
class LoginUseCaseTest {

    @Mock
    private lateinit var mockAuthRepository: AuthRepository

    @Mock
    private lateinit var mockSaveLocalUserUseCase: SaveLocalUserUseCase

    private lateinit var loginUseCase: LoginUseCase

    @Before
    fun setUp() {
        loginUseCase = LoginUseCase(
            repository = mockAuthRepository,
            saveLocalUserUseCase = mockSaveLocalUserUseCase
        )
    }

    @Test
    fun `invoke with invalid email should return InvalidEmail error and not call repository`() = runTest {
        val request = LoginRequest(email = "invalid-email", password = "password123")

        val result = loginUseCase(request)

        assertTrue(result.isFailure)
        assertEquals(BusinessLogicError.InvalidEmail, result.exceptionOrNull())
        verify(mockAuthRepository, never()).login(any())
        verify(mockSaveLocalUserUseCase, never()).invoke(any())
    }

    @Test
    fun `invoke with short password should return InvalidPassword error and not call repository`() = runTest {

        val request = LoginRequest(email = "test@test.com", password = "123") // min length is >= 6

        val result = loginUseCase(request)

        assertTrue(result.isFailure)
        assertEquals(BusinessLogicError.InvalidPassword, result.exceptionOrNull())
        verify(mockAuthRepository, never()).login(any())
        verify(mockSaveLocalUserUseCase, never()).invoke(any())

    }


    @Test
    fun `login with invalid credentials should return backend error`() = runTest {

        val request = LoginRequest(email = "test@test.com", password = "invalidpassword")
        val exception = BackendError.Error("invalid email/password", 400)
        val failureResult = Result.failure<AuthUser>(exception)

        whenever(mockAuthRepository.login(request)).thenReturn(failureResult)

        val result = loginUseCase(request)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        verify(mockAuthRepository).login(request)
        verify(mockSaveLocalUserUseCase, never()).invoke(any())
    }

    @Test
    fun `invoke with valid credentials and successful login should save user and return success`() = runTest {
        val request = LoginRequest(email = "test@test.com", password = "password123")
        val authUser = AuthUser(id = "id", username = "test", email = "test@test.com")
        val successResult = Result.success(authUser)

        whenever(mockAuthRepository.login(request)).thenReturn(successResult)

        val result = loginUseCase(request)

        assertTrue(result.isSuccess)
        assertEquals(authUser, result.getOrNull())
        verify(mockAuthRepository).login(request)
        verify(mockSaveLocalUserUseCase).invoke(authUser)
    }



    @Test
    fun `invoke with valid credentials but failed login should not save user and return failure`() = runTest {

        val request = LoginRequest(email = "test@test.com", password = "password123")
        val exception = CustomNetworkError.Network("Network Error")
        val failureResult = Result.failure<AuthUser>(exception)

        whenever(mockAuthRepository.login(request)).thenReturn(failureResult)

        val result = loginUseCase(request)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        verify(mockAuthRepository).login(request)
        verify(mockSaveLocalUserUseCase, never()).invoke(any())
    }

    @Test
    fun `invoke with successful login but failing save should still return success from repository`() = runTest {

        val request = LoginRequest(email = "test@test.com", password = "password123")
        val authUser = AuthUser(id = "id", username = "test", email = "test@test.com")
        val successResult = Result.success(authUser)

        whenever(mockAuthRepository.login(request)).thenReturn(successResult)
        whenever(mockSaveLocalUserUseCase.invoke(authUser)).thenThrow(RuntimeException("Disk is full"))

        val result = loginUseCase(request)

        assertTrue(result.isSuccess)
        assertEquals(authUser, result.getOrNull())
        verify(mockAuthRepository).login(request)
        verify(mockSaveLocalUserUseCase).invoke(authUser)
    }
}