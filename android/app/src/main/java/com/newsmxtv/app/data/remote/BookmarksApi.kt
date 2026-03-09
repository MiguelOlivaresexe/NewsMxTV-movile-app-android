package com.newsmxtv.app.data.remote

import com.newsmxtv.app.data.model.*
import retrofit2.http.*

interface BookmarksApi {

    @GET("bookmarks")
    suspend fun getBookmarks(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): ApiResponse<PaginatedResponse<ArticleDto>>

    @POST("bookmarks/{articleId}")
    suspend fun toggleBookmark(@Path("articleId") articleId: String): ApiResponse<Map<String, String>>

    @DELETE("bookmarks/{articleId}")
    suspend fun removeBookmark(@Path("articleId") articleId: String): ApiResponse<Map<String, String>>
}
