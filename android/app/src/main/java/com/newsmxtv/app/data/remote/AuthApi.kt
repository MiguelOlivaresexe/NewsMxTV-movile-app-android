package com.newsmxtv.app.data.remote

import com.newsmxtv.app.data.model.*
import retrofit2.http.*

interface AuthApi {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthResponseDto>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthResponseDto>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): ApiResponse<AuthResponseDto>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): ApiResponse<Map<String, String>>

    @POST("auth/logout-all")
    suspend fun logoutAll(): ApiResponse<Map<String, String>>
}
