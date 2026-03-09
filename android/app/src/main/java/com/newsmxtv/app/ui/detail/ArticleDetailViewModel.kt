package com.newsmxtv.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsmxtv.app.data.model.ArticleDto
import com.newsmxtv.app.data.repository.BookmarksRepository
import com.newsmxtv.app.data.repository.NewsRepository
import com.newsmxtv.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ArticleDetailUiState(
    val isLoading: Boolean = false,
    val article: ArticleDto? = null,
    val error: String? = null,
)

@HiltViewModel
class ArticleDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val newsRepository: NewsRepository,
    private val bookmarksRepository: BookmarksRepository,
) : ViewModel() {

    private val slug: String = savedStateHandle["slug"] ?: ""

    private val _uiState = MutableStateFlow(ArticleDetailUiState())
    val uiState: StateFlow<ArticleDetailUiState> = _uiState.asStateFlow()

    init {
        loadArticle()
    }

    private fun loadArticle() {
        viewModelScope.launch {
            _uiState.value = ArticleDetailUiState(isLoading = true)

            when (val result = newsRepository.getArticle(slug)) {
                is Result.Success -> {
                    _uiState.value = ArticleDetailUiState(article = result.data)
                }
                is Result.Error -> {
                    _uiState.value = ArticleDetailUiState(error = result.message)
                }
            }
        }
    }

    fun toggleBookmark() {
        val articleId = _uiState.value.article?.id ?: return
        viewModelScope.launch {
            bookmarksRepository.toggleBookmark(articleId)
        }
    }
}
