package com.newsmxtv.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val email: String,
    val role: String,
    val isActive: Boolean = true,
    val profile: ProfileDto? = null,
)

@Serializable
data class ProfileDto(
    val id: String,
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val bio: String? = null,
)

@Serializable
data class AuthResponseDto(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
    val deviceInfo: String? = null,
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val displayName: String? = null,
    val deviceInfo: String? = null,
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String,
)
