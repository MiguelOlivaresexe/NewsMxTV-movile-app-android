package com.newsmxtv.app.data.repository

import com.newsmxtv.app.data.model.*
import com.newsmxtv.app.data.remote.NewsApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsRepository @Inject constructor(
    private val newsApi: NewsApi,
) {
    suspend fun getArticles(
        page: Int = 1,
        limit: Int = 20,
        category: String? = null,
        search: String? = null,
        featured: Boolean? = null,
        breaking: Boolean? = null,
    ): Result<PaginatedResponse<ArticleDto>> = safeApiCall {
        newsApi.getArticles(page, limit, category, search, featured, breaking).data
    }

    suspend fun getArticle(slug: String): Result<ArticleDto> = safeApiCall {
        newsApi.getArticle(slug).data
    }
}
