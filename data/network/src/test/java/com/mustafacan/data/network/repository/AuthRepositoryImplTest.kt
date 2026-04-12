package com.mustafacan.data.network.repository

import com.mustafacan.core.model.auth.AuthUser
import com.mustafacan.core.model.auth.LoginRequest
import com.mustafacan.core.model.auth.RegisterRequest
import com.mustafacan.core.model.error.BackendError
import com.mustafacan.core.model.error.CustomNetworkError
import com.mustafacan.data.network.datasource.AuthRemoteDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@RunWith(MockitoJUnitRunner::class)
class AuthRepositoryImplTest {

    @Mock
    private lateinit var mockRemoteDataSource: AuthRemoteDataSource

    private lateinit var authRepository: AuthRepositoryImpl

    @Before
    fun setUp() {
        authRepository = AuthRepositoryImpl(mockRemoteDataSource)
    }

    @Test
    fun `login should call remote data source and return its result`() = runTest {
        val request = LoginRequest("test@test.com", "password")
        val expectedResult = Result.success(AuthUser("1", "username", "test@test.com"))
        whenever(mockRemoteDataSource.login(request)).thenReturn(expectedResult)

        val result = authRepository.login(request)

        verify(mockRemoteDataSource).login(request)
        assertEquals(expectedResult, result)
    }

    @Test
    fun `login with invalid credentials should return backend error`() = runTest {
        val request = LoginRequest("test@test.com", "invalidpassword")
        val exception = BackendError.Error("invalid username/password", 400)
        val expectedResult = Result.failure<AuthUser>(exception)
        whenever(mockRemoteDataSource.login(request)).thenReturn(expectedResult)

        val result = authRepository.login(request)

        verify(mockRemoteDataSource).login(request)
        assertEquals(expectedResult, result)
    }

    @Test
    fun `login with network error should return custom network error`() = runTest {        val request = LoginRequest("test@test.com", "password")
        val exception = CustomNetworkError.Network("Network Error")
        val expectedResult = Result.failure<AuthUser>(exception)
        whenever(mockRemoteDataSource.login(request)).thenReturn(expectedResult)

        val result = authRepository.login(request)

        verify(mockRemoteDataSource).login(request)
        assertEquals(expectedResult, result)
    }

    @Test
    fun `register should call remote data source and return its result`() = runTest {
        val request = RegisterRequest("username", "test@test.com", "password")
        val expectedResult = Result.success(AuthUser("1", "username", "test@test.com"))
        whenever(mockRemoteDataSource.register(request)).thenReturn(expectedResult)

        val result = authRepository.register(request)

        verify(mockRemoteDataSource).register(request)
        assertEquals(expectedResult, result)
    }

    @Test
    fun `register with invalid data should return backend error`() = runTest {        val request = RegisterRequest("username", "test@test.com", "password")
        val exception = BackendError.Error("invalid username/email", 400)
        val expectedResult = Result.failure<AuthUser>(exception)
        whenever(mockRemoteDataSource.register(request)).thenReturn(expectedResult)

        val result = authRepository.register(request)

        verify(mockRemoteDataSource).register(request)
        assertEquals(expectedResult, result)
    }

    @Test
    fun `register with network error should return custom network error`() = runTest {        val request = RegisterRequest("username", "test@test.com", "password")
        val exception = CustomNetworkError.Network("Network Error")
        val expectedResult = Result.failure<AuthUser>(exception)
        whenever(mockRemoteDataSource.register(request)).thenReturn(expectedResult)

        val result = authRepository.register(request)

        verify(mockRemoteDataSource).register(request)
        assertEquals(expectedResult, result)
    }
}