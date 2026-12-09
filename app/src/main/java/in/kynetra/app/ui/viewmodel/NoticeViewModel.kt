package `in`.kynetra.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.kynetra.app.domain.model.Bookmark
import `in`.kynetra.app.domain.model.Notice
import `in`.kynetra.app.domain.model.Result
import `in`.kynetra.app.domain.usecase.*
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NoticeViewModel(
    private val getNotices: GetNotices,
    private val getNoticeDetail: GetNoticeDetail,
    private val searchNotices: SearchNotices,
    private val toggleBookmark: ToggleBookmark
) : ViewModel() {

    data class UiState(
        val notices: List<Notice> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val isRefreshing: Boolean = false,
        val hasMore: Boolean = true,
        val currentPage: Int = 1,
        val kind: String = "phd",
        val query: String = "",
        val region: String = "",
        val subject: String = "",
        val archive: Boolean = false,
        val isSaved: Boolean = false,
        val selectedNotice: Notice? = null
    )

    private var _uiState = androidx.lifecycle.MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.stateIn(
        viewModelScope,
        androidx.lifecycle.SharingStarted.WhileSubscribed(5000),
        UiState()
    )

    private var currentKind = "phd"
    private var currentQuery = ""
    private var currentRegion = ""
    private var currentSubject = ""
    private var currentArchive = false
    private var currentPage = 1

    init {
        loadNotices()
    }

    fun loadNotices(refresh: Boolean = false) {
        if (refresh) {
            currentPage = 1
            _uiState.update { it.copy(isRefreshing = true, notices = emptyList(), hasMore = true) }
        } else {
            _uiState.update { it.copy(isLoading = true) }
        }
        viewModelScope.launch {
            val result = getNotices(
                kind = currentKind,
                query = currentQuery.takeIf { it.isNotEmpty() } ?: null,
                region = currentRegion.takeIf { it.isNotEmpty() } ?: null,
                subject = currentSubject.takeIf { it.isNotEmpty() } ?: null,
                page = currentPage,
                archive = currentArchive
            )
            when (result) {
                is Result.Success -> {
                    val newNotices = if (refresh) result.data else _uiState.value.notices + result.data
                    _uiState.update {
                        it.copy(
                            notices = newNotices,
                            isLoading = false,
                            isRefreshing = false,
                            error = null,
                            hasMore = result.data.size >= 24,
                            currentPage = currentPage
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = result.exception.message ?: "Failed to load notices"
                        )
                    }
                }
            }
        }
    }

    fun loadDetail(noticeId: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = getNoticeDetail(noticeId)
            when (result) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            selectedNotice = result.data,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.exception.message ?: "Failed to load notice"
                        )
                    }
                }
            }
        }
    }

    fun setFilter(kind: String, query: String, region: String, subject: String, archive: Boolean) {
        currentKind = kind
        currentQuery = query
        currentRegion = region
        currentSubject = subject
        currentArchive = archive
        currentPage = 1
        loadNotices(refresh = true)
    }

    fun nextPage() {
        if (!_uiState.value.isLoading && _uiState.value.hasMore) {
            currentPage++
            loadNotices(refresh = false)
        }
    }

    fun toggleBookmark(notice: Notice) {
        viewModelScope.launch {
            val result = toggleBookmark(notice)
            when (result) {
                is Result.Success -> { /* bookmark added */ }
                is Result.Error -> { /* bookmark removed */ }
            }
            loadNotices(refresh = false)
        }
    }

    fun refresh() {
        loadNotices(refresh = true)
    }

    fun setSavedMode(saved: Boolean) {
        _uiState.update { it.copy(isSaved = saved) }
    }

    fun selectNotice(notice: Notice) {
        _uiState.update { it.copy(selectedNotice = notice) }
    }
}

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
