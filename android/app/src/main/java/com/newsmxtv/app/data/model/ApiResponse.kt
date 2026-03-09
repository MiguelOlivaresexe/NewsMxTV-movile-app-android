package com.newsmxtv.app.data.model

import kotlinx.serialization.Serializable

/**
 * Wrapper generico para todas las respuestas de la API.
 * El backend envuelve todo en: { success, data, timestamp }
 */
@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T,
    val timestamp: String? = null,
)

@Serializable
data class ApiError(
    val success: Boolean = false,
    val statusCode: Int = 0,
    val message: String = "Error desconocido",
    val path: String? = null,
)

@Serializable
data class PaginationMeta(
    val total: Int,
    val page: Int,
    val limit: Int,
    val totalPages: Int,
)

@Serializable
data class PaginatedResponse<T>(
    val items: List<T>,
    val meta: PaginationMeta,
)
