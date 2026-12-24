package com.example.certamen.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.model.UserInfo
import com.example.certamen.ui.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val container: AppContainer,
    val profile: UserInfo,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(profile))
    val uiState = _uiState.asStateFlow()

    init {
        loadToday()
    }

    private fun loadToday() {
        _uiState.update { it.copy(isTodayLoading = true, todayError = null) }

        // start a coroutine scope (because todayTotal is a suspend function)
        viewModelScope.launch {
            when (val result = container.repository.todayTotal()) {
                is HackatimeResult.Success ->
                    _uiState.update {
                        it.copy(todaySeconds = result.value, isTodayLoading = false)
                    }
                is HackatimeResult.Failure ->
                    _uiState.update {
                        it.copy(todayError = result.error.toMessage(), isTodayLoading = false)
                    }
            }
        }
    }

    // this is just for visibility
    fun retryToday() = loadToday()
}
