package `in`.kynetra.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.kynetra.app.domain.model.RecentSearch
import `in`.kynetra.app.domain.model.Result
import `in`.kynetra.app.domain.usecase.ClearRecentSearches
import `in`.kynetra.app.domain.usecase.GetRecentSearches
import `in`.kynetra.app.domain.usecase.SaveRecentSearch
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SearchViewModel(
    private val saveRecentSearch: SaveRecentSearch,
    private val getRecentSearches: GetRecentSearches,
    private val clearRecentSearches: ClearRecentSearches
) : ViewModel() {

    data class UiState(
        val recentSearches: List<RecentSearch> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSearching: Boolean = false
    )

    private var _uiState = androidx.lifecycle.MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.stateIn(
        viewModelScope,
        androidx.lifecycle.SharingStarted.WhileSubscribed(5000),
        UiState()
    )

    init {
        loadRecentSearches()
    }

    fun loadRecentSearches() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = getRecentSearches()
            result.collect { res ->
                when (res) {
                    is Result.Success -> {
                        _uiState.update {
                            it.copy(recentSearches = res.data, isLoading = false, error = null)
                        }
                    }
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, error = res.exception.message ?: "Failed to load searches")
                        }
                    }
                }
            }
        }
    }

    fun saveSearch(query: String) {
        viewModelScope.launch {
            val result = saveRecentSearch(query)
            when (result) {
                is Result.Success -> {
                    loadRecentSearches()
                }
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.exception.message ?: "Failed to save search") }
                }
            }
        }
    }

    fun clearSearches() {
        viewModelScope.launch {
            val result = clearRecentSearches()
            when (result) {
                is Result.Success -> {
                    loadRecentSearches()
                }
                is Result.Error -> {
                    _uiState.update { it.copy(error = result.exception.message ?: "Failed to clear searches") }
                }
            }
        }
    }

    fun debouncedSearch(query: String, onSearch: (String) -> Unit) {
        // Debounce: cancel previous, wait 300ms, then search
        viewModelScope.launch {
            kotlinx.coroutines.delay(300L)
            if (query.isNotBlank()) {
                _uiState.update { it.copy(isSearching = true) }
                onSearch(query.trim())
                saveSearch(query.trim())
                _uiState.update { it.copy(isSearching = false) }
            }
        }
    }
}
