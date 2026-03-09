package com.newsmxtv.app.data.remote

import com.newsmxtv.app.data.local.TokenStorage
import com.newsmxtv.app.data.model.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Interceptor que agrega el token JWT a cada request y
 * maneja el refresco automatico cuando el token expira (401).
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenStorage: TokenStorage,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Agregar token si existe
        val token = tokenStorage.getAccessToken()
        val request = if (token != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(request)

        // Si 401, intentar refrescar el token
        if (response.code == 401 && token != null) {
            response.close()

            val newToken = runBlocking { tryRefreshToken() }
            if (newToken != null) {
                val retryRequest = originalRequest.newBuilder()
                    .header("Authorization", "Bearer $newToken")
                    .build()
                return chain.proceed(retryRequest)
            } else {
                tokenStorage.clearTokens()
            }
        }

        return response
    }

    private suspend fun tryRefreshToken(): String? {
        val refreshToken = tokenStorage.getRefreshToken() ?: return null

        return try {
            // Usamos OkHttp directo para evitar dependencia circular con Retrofit
            val client = okhttp3.OkHttpClient()
            val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
            val body = json.encodeToString(
                RefreshTokenRequest.serializer(),
                RefreshTokenRequest(refreshToken),
            )
            val mediaType = "application/json".toMediaType()
            val requestBody = body.toRequestBody(mediaType)

            val request = okhttp3.Request.Builder()
                .url("${com.newsmxtv.app.BuildConfig.API_BASE_URL}/auth/refresh")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: return null
                val parsed = json.decodeFromString<com.newsmxtv.app.data.model.ApiResponse<com.newsmxtv.app.data.model.AuthResponseDto>>(responseBody)
                tokenStorage.saveTokens(parsed.data.accessToken, parsed.data.refreshToken)
                parsed.data.accessToken
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun String.toMediaType() = okhttp3.MediaType.parse(this)!!
    private fun String.toRequestBody(mediaType: okhttp3.MediaType) =
        okhttp3.RequestBody.create(mediaType, this)
}
