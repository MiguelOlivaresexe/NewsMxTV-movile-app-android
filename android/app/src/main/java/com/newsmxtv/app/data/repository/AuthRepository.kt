package com.newsmxtv.app.data.repository

import com.newsmxtv.app.data.local.TokenStorage
import com.newsmxtv.app.data.model.*
import com.newsmxtv.app.data.remote.AuthApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
) {
    suspend fun login(email: String, password: String): Result<UserDto> = safeApiCall {
        val response = authApi.login(LoginRequest(email, password))
        tokenStorage.saveTokens(response.data.accessToken, response.data.refreshToken)
        response.data.user
    }

    suspend fun register(
        email: String,
        password: String,
        displayName: String? = null,
    ): Result<UserDto> = safeApiCall {
        val response = authApi.register(RegisterRequest(email, password, displayName))
        tokenStorage.saveTokens(response.data.accessToken, response.data.refreshToken)
        response.data.user
    }

    suspend fun logout(): Result<Unit> = safeApiCall {
        val refreshToken = tokenStorage.getRefreshToken()
        if (refreshToken != null) {
            authApi.logout(RefreshTokenRequest(refreshToken))
        }
        tokenStorage.clearTokens()
    }

    fun isLoggedIn(): Boolean = tokenStorage.hasTokens()

    fun clearSession() = tokenStorage.clearTokens()
}
