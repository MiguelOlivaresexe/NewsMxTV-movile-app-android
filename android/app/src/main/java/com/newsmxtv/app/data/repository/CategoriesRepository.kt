package com.newsmxtv.app.data.repository

import com.newsmxtv.app.data.model.CategoryDto
import com.newsmxtv.app.data.remote.CategoriesApi
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoriesRepository @Inject constructor(
    private val categoriesApi: CategoriesApi,
) {
    suspend fun getCategories(): Result<List<CategoryDto>> = safeApiCall {
        categoriesApi.getCategories().data
    }
}
