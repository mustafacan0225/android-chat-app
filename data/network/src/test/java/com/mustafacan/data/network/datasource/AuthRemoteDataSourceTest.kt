package com.mustafacan.data.network.datasource

import com.google.gson.Gson
import com.mustafacan.core.model.auth.AuthUser
import com.mustafacan.core.model.auth.LoginRequest
import com.mustafacan.core.model.auth.RegisterRequest
import com.mustafacan.core.model.error.BackendError
import com.mustafacan.core.model.error.CustomNetworkError
import com.mustafacan.data.network.api.model.ApiError
import com.mustafacan.data.network.api.model.ApiResponse
import com.mustafacan.data.network.api.service.AuthService
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.whenever
import retrofit2.Response
import java.net.ConnectException

@RunWith(MockitoJUnitRunner::class)
class AuthRemoteDataSourceTest {

    @Mock
    private lateinit var mockAuthService: AuthService

    private lateinit var remoteDataSource: AuthRemoteDataSource

    @Before
    fun setUp() {
        remoteDataSource = AuthRemoteDataSource(mockAuthService)
    }

    @Test
    fun `login with valid credentials should return success`() = runTest {
        val request = LoginRequest("test@test.com", "password")
        val authUser = AuthUser("1", "username", "test@test.com")
        val apiResponse = ApiResponse(data = authUser)
        val response = Response.success(apiResponse)
        whenever(mockAuthService.login(request)).thenReturn(response)

        val result = remoteDataSource.login(request)

        assertTrue(result.isSuccess)
        assertEquals(authUser, result.getOrNull())
    }

    @Test
    fun `login with invalid credentials should return backend error`() = runTest {
        val request = LoginRequest("test@test.com", "invalidpassword")
        val error = ApiError("invalid username/password", 400)
        val apiResponse = ApiResponse<AuthUser>(error = error)
        val errorBody = Gson().toJson(apiResponse).toResponseBody("application/json".toMediaTypeOrNull())
        val response = Response.error<ApiResponse<AuthUser>>(400, errorBody)
        whenever(mockAuthService.login(request)).thenReturn(response)
        val result = remoteDataSource.login(request)

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertTrue(exception is BackendError.Error)
        assertEquals("invalid username/password", (exception as BackendError.Error).message)
        assertEquals(400, exception.code)
    }

    @Test
    fun `login with network error should return custom network error`() = runTest {
        val request = LoginRequest("test@test.com", "password")
        val exception = ConnectException("Network error")
        whenever(mockAuthService.login(request)).thenThrow(exception)

        val result = remoteDataSource.login(request)

        assertTrue(result.isFailure)
        val resultException = result.exceptionOrNull()
        assertTrue(resultException is CustomNetworkError.Network)
        assertEquals("Ağ bağlantısı sağlanamadı", (resultException as CustomNetworkError.Network).message)
    }

    @Test
    fun `login with generic api error should return default network error`() = runTest {
        val request = LoginRequest("test@test.com", "password")
        val errorBody = "Internal Server Error".toResponseBody("text/plain".toMediaTypeOrNull())
        val response = Response.error<ApiResponse<AuthUser>>(500, errorBody)
        whenever(mockAuthService.login(request)).thenReturn(response)

        val result = remoteDataSource.login(request)

        assertTrue(result.isFailure)
        assertEquals(CustomNetworkError.Default, result.exceptionOrNull())
    }

    @Test
    fun `register with valid data should return success`() = runTest {
        val request = RegisterRequest("username", "test@test.com", "password")
        val authUser = AuthUser("1", "username", "test@test.com")
        val apiResponse = ApiResponse(data = authUser)
        val response = Response.success(apiResponse)
        whenever(mockAuthService.register(request)).thenReturn(response)

        val result = remoteDataSource.register(request)

        assertTrue(result.isSuccess)
        assertEquals(authUser, result.getOrNull())
    }

    @Test
    fun `register with invalid data should return backend error`() = runTest {
        val request = RegisterRequest("username", "test@test.com", "password")
        val error = ApiError("invalid username/email", 400)
        val apiResponse = ApiResponse<AuthUser>(error = error)
        val errorBody = Gson().toJson(apiResponse).toResponseBody("application/json".toMediaTypeOrNull())
        val response = Response.error<ApiResponse<AuthUser>>(400, errorBody)
        whenever(mockAuthService.register(request)).thenReturn(response)

        val result = remoteDataSource.register(request)

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull()
        assertTrue(exception is BackendError.Error)
        assertEquals("invalid username/email", (exception as BackendError.Error).message)
        assertEquals(400, exception.code)
    }

    @Test
    fun `register with network error should return custom network error`() = runTest {
        val request = RegisterRequest("username", "test@test.com", "password")
        val exception = ConnectException("Network error")
        whenever(mockAuthService.register(request)).thenThrow(exception)

        val result = remoteDataSource.register(request)

        assertTrue(result.isFailure)
        val resultException = result.exceptionOrNull()
        assertTrue(resultException is CustomNetworkError.Network)
        assertEquals("Ağ bağlantısı sağlanamadı", (resultException as CustomNetworkError.Network).message)
    }

    @Test
    fun `register with generic api error should return default network error`() = runTest {
        val request = RegisterRequest("username", "test@test.com", "password")
        val errorBody = "Internal Server Error".toResponseBody("text/plain".toMediaTypeOrNull())
        val response = Response.error<ApiResponse<AuthUser>>(500, errorBody)
        whenever(mockAuthService.register(request)).thenReturn(response)

        val result = remoteDataSource.register(request)

        assertTrue(result.isFailure)
        assertEquals(CustomNetworkError.Default, result.exceptionOrNull())
    }
}