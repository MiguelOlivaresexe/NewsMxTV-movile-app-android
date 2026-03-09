package com.newsmxtv.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsmxtv.app.data.model.ArticleDto
import com.newsmxtv.app.data.model.CategoryDto
import com.newsmxtv.app.data.repository.CategoriesRepository
import com.newsmxtv.app.data.repository.NewsRepository
import com.newsmxtv.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val articles: List<ArticleDto> = emptyList(),
    val breakingNews: List<ArticleDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val selectedCategory: String? = null,
    val currentPage: Int = 1,
    val hasMorePages: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val newsRepository: NewsRepository,
    private val categoriesRepository: CategoriesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Cargar categorias
            when (val catResult = categoriesRepository.getCategories()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(categories = catResult.data)
                }
                is Result.Error -> { /* silenciar - no es critico */ }
            }

            // Cargar breaking news
            when (val breakingResult = newsRepository.getArticles(limit = 5, breaking = true)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(breakingNews = breakingResult.data.items)
                }
                is Result.Error -> { /* silenciar */ }
            }

            // Cargar articulos
            loadArticles(resetList = true)
        }
    }

    fun selectCategory(categorySlug: String?) {
        if (_uiState.value.selectedCategory == categorySlug) return
        _uiState.value = _uiState.value.copy(
            selectedCategory = categorySlug,
            currentPage = 1,
            hasMorePages = true,
        )
        viewModelScope.launch { loadArticles(resetList = true) }
    }

    fun loadMore() {
        if (_uiState.value.isLoading || !_uiState.value.hasMorePages) return
        viewModelScope.launch { loadArticles(resetList = false) }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(currentPage = 1, hasMorePages = true)
        loadInitialData()
    }

    private suspend fun loadArticles(resetList: Boolean) {
        val state = _uiState.value
        val page = if (resetList) 1 else state.currentPage

        _uiState.value = state.copy(isLoading = true, error = null)

        when (val result = newsRepository.getArticles(
            page = page,
            category = state.selectedCategory,
        )) {
            is Result.Success -> {
                val newItems = if (resetList) result.data.items else state.articles + result.data.items
                _uiState.value = state.copy(
                    isLoading = false,
                    articles = newItems,
                    currentPage = page + 1,
                    hasMorePages = page < result.data.meta.totalPages,
                )
            }
            is Result.Error -> {
                _uiState.value = state.copy(isLoading = false, error = result.message)
            }
        }
    }
}
