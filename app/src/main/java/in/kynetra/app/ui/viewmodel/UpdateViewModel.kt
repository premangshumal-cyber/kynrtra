package `in`.kynetra.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.kynetra.app.BuildConfig
import `in`.kynetra.app.domain.model.UpdateInfo
import `in`.kynetra.app.domain.model.Result
import `in`.kynetra.app.domain.usecase.CheckForUpdates
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UpdateViewModel(
    private val checkForUpdates: CheckForUpdates
) : ViewModel() {

    data class UiState(
        val updateInfo: UpdateInfo? = null,
        val isChecking: Boolean = false,
        val error: String? = null,
        val isUpToDate: Boolean = false
    )

    private var _uiState = androidx.lifecycle.MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.stateIn(
        viewModelScope,
        androidx.lifecycle.SharingStarted.WhileSubscribed(5000),
        UiState()
    )

    fun check(manual: Boolean = false) {
        _uiState.update { it.copy(isChecking = true, error = null) }
        viewModelScope.launch {
            val result = checkForUpdates(manual)
            when (result) {
                is Result.Success -> {
                    val info = result.data
                    if (info == null || info.latestVersionCode <= BuildConfig.VERSION_CODE) {
                        _uiState.update { it.copy(isChecking = false, isUpToDate = true, error = null) }
                    } else {
                        _uiState.update { it.copy(isChecking = false, updateInfo = info, error = null) }
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isChecking = false, error = result.exception.message ?: "Failed to check updates") }
                }
            }
        }
    }
}
