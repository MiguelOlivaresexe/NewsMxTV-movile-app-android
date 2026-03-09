package com.newsmxtv.app.data.repository

import com.newsmxtv.app.data.model.*
import com.newsmxtv.app.data.remote.BookmarksApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarksRepository @Inject constructor(
    private val bookmarksApi: BookmarksApi,
) {
    suspend fun getBookmarks(
        page: Int = 1,
        limit: Int = 20,
    ): Result<PaginatedResponse<ArticleDto>> = safeApiCall {
        bookmarksApi.getBookmarks(page, limit).data
    }

    suspend fun toggleBookmark(articleId: String): Result<String> = safeApiCall {
        val response = bookmarksApi.toggleBookmark(articleId)
        response.data["message"] ?: "OK"
    }
}
