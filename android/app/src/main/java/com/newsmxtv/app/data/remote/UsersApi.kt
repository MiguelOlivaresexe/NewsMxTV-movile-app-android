package com.newsmxtv.app.data.remote

import com.newsmxtv.app.data.model.*
import retrofit2.http.*

interface UsersApi {

    @GET("users/profile")
    suspend fun getProfile(): ApiResponse<UserDto>

    @PATCH("users/profile")
    suspend fun updateProfile(@Body data: Map<String, String>): ApiResponse<ProfileDto>
}
