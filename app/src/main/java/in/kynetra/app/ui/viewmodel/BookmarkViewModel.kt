package `in`.kynetra.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.kynetra.app.domain.model.Bookmark
import `in`.kynetra.app.domain.usecase.GetBookmarks
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookmarkViewModel(
    private val getBookmarks: GetBookmarks
) : ViewModel() {

    data class UiState(
        val bookmarks: List<Bookmark> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )

    private var _uiState = androidx.lifecycle.MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.stateIn(
        viewModelScope,
        androidx.lifecycle.SharingStarted.WhileSubscribed(5000),
        UiState()
    )

    init {
        loadBookmarks()
    }

    fun loadBookmarks() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = getBookmarks()
            when (result) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(bookmarks = result.data, isLoading = false, error = null)
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.exception.message ?: "Failed to load bookmarks")
                    }
                }
            }
        }
    }
}
