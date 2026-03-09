package com.newsmxtv.app.ui.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newsmxtv.app.data.model.ArticleDto
import com.newsmxtv.app.data.repository.BookmarksRepository
import com.newsmxtv.app.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookmarksUiState(
    val isLoading: Boolean = false,
    val bookmarks: List<ArticleDto> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val bookmarksRepository: BookmarksRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookmarksUiState())
    val uiState: StateFlow<BookmarksUiState> = _uiState.asStateFlow()

    init {
        loadBookmarks()
    }

    fun loadBookmarks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = bookmarksRepository.getBookmarks()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        bookmarks = result.data.items,
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun removeBookmark(articleId: String) {
        viewModelScope.launch {
            when (bookmarksRepository.toggleBookmark(articleId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        bookmarks = _uiState.value.bookmarks.filter { it.id != articleId },
                    )
                }
                is Result.Error -> { /* silenciar */ }
            }
        }
    }
}
