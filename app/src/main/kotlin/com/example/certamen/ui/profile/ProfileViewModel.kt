package com.example.certamen.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.certamen.AppContainer
import com.example.certamen.data.WidgetRefreshOutcome
import com.example.certamen.data.WidgetStyle
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.model.UserInfo
import com.example.certamen.ui.toMessage
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val container: AppContainer,
    val profile: UserInfo,
) : ViewModel() {

    private val localStore = container.localStore

    private val _uiState = MutableStateFlow(ProfileUiState(profile))
    val uiState = _uiState.asStateFlow()

    init {
        loadToday()

        // widget snapshot
        viewModelScope.launch {
            localStore.widgetSnapshot.collect { snapshot ->
                _uiState.update {
                    if (snapshot != null) {
                        it.copy(
                            widgets =
                                it.widgets.copy(
                                    updatedAt = Instant.ofEpochMilli(snapshot.updatedAtEpochMillis),
                                    dayCount = snapshot.days.size,
                                    rank = snapshot.rank,
                                    knownProjects = snapshot.knownProjects,
                                ),
                        )
                    } else {
                        it.copy(
                            widgets =
                                it.widgets.copy(
                                    updatedAt = null,
                                    dayCount = 0,
                                    rank = null,
                                    knownProjects = emptyList(),
                                ),
                        )
                    }
                }
            }
        }

        // selected projects
        viewModelScope.launch {
            localStore.selectedProjects.collect { selected ->
                _uiState.update { it.copy(widgets = it.widgets.copy(selectedProjects = selected)) }
            }
        }

        // widget style
        viewModelScope.launch {
            localStore.widgetStyle.collect { style ->
                _uiState.update { it.copy(widgets = it.widgets.copy(style = style)) }
            }
        }
    }

    private fun loadToday() {
        _uiState.update { it.copy(isTodayLoading = true, todayError = null) }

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

    fun retryToday() = loadToday()

    fun refreshWidgets() {
        if (_uiState.value.widgets.isRefreshing) return

        _uiState.update { it.copy(widgets = it.widgets.copy(isRefreshing = true, message = null)) }

        viewModelScope.launch {
            try {
                val outcome = container.widgetRefresher.refreshNow()
                val m =
                    when (outcome) {
                        is WidgetRefreshOutcome.Refreshed -> "Widgets updated"
                        is WidgetRefreshOutcome.NoKey -> "Sign in again to refresh widgets."
                        is WidgetRefreshOutcome.Failure -> outcome.message
                    }
                _uiState.update { it.copy(widgets = it.widgets.copy(message = m)) }
            } finally {
                _uiState.update { it.copy(widgets = it.widgets.copy(isRefreshing = false)) }
            }
        }
    }

    fun toggleProject(name: String) {
        viewModelScope.launch {
            val latest = localStore.selectedProjects.first()
            val next = if (name in latest) latest - name else latest + name

            localStore.setSelectedProjects(next)
            container.widgetRefresher.refreshWidgets()
        }
    }

    fun setWidgetStyle(style: WidgetStyle) {
        viewModelScope.launch {
            localStore.setWidgetStyle(style)
            container.widgetRefresher.refreshWidgets()
        }
    }
}
