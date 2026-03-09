package com.newsmxtv.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ArticleDto(
    val id: String,
    val title: String,
    val slug: String,
    val summary: String? = null,
    val content: String = "",
    val imageUrl: String? = null,
    val videoUrl: String? = null,
    val source: String? = null,
    val sourceUrl: String? = null,
    val isBreaking: Boolean = false,
    val isFeatured: Boolean = false,
    val viewCount: Int = 0,
    val publishedAt: String? = null,
    val category: CategoryBriefDto? = null,
    val author: AuthorBriefDto? = null,
)

@Serializable
data class CategoryBriefDto(
    val id: String? = null,
    val name: String,
    val slug: String,
)

@Serializable
data class AuthorBriefDto(
    val id: String,
    val email: String? = null,
    val profile: ProfileBriefDto? = null,
)

@Serializable
data class ProfileBriefDto(
    val displayName: String? = null,
    val avatarUrl: String? = null,
)

@Serializable
data class CategoryDto(
    val id: String,
    val name: String,
    val slug: String,
    val description: String? = null,
    val iconUrl: String? = null,
    val isActive: Boolean = true,
    val sortOrder: Int = 0,
)
