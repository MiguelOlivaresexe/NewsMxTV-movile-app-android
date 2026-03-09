package com.newsmxtv.app.data.remote

import com.newsmxtv.app.data.model.ApiResponse
import retrofit2.http.*

interface NotificationsApi {

    @POST("notifications/device")
    suspend fun registerDevice(@Body body: Map<String, String>): ApiResponse<Any>

    @DELETE("notifications/device/{token}")
    suspend fun unregisterDevice(@Path("token") token: String): Unit
}
