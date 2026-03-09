package com.newsmxtv.app.data.remote

import com.newsmxtv.app.data.model.*
import retrofit2.http.*

interface CategoriesApi {

    @GET("categories")
    suspend fun getCategories(): ApiResponse<List<CategoryDto>>

    @GET("categories/{slug}")
    suspend fun getCategory(@Path("slug") slug: String): ApiResponse<CategoryDto>
}
