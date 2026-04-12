package com.mustafacan.data.network.api.service

import com.mustafacan.core.model.auth.AuthUser
import com.mustafacan.core.model.auth.LoginRequest
import com.mustafacan.core.model.auth.RegisterRequest
import com.mustafacan.data.network.api.model.ApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import java.io.IOException

interface AuthService {

    @POST("login")
    @Throws(IOException::class)
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<AuthUser>>

    @POST("register")
    @Throws(IOException::class)
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<AuthUser>>
}