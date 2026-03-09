package com.newsmxtv.app.data.remote

import com.newsmxtv.app.data.model.*
import retrofit2.http.*

interface NewsApi {

    @GET("news")
    suspend fun getArticles(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("featured") featured: Boolean? = null,
        @Query("breaking") breaking: Boolean? = null,
    ): ApiResponse<PaginatedResponse<ArticleDto>>

    @GET("news/{slug}")
    suspend fun getArticle(@Path("slug") slug: String): ApiResponse<ArticleDto>
}
